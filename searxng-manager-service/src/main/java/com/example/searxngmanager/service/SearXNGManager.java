package com.example.searxngmanager.service;

import com.example.searxngmanager.config.SearXNGProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class SearXNGManager implements SmartLifecycle {

    private static final Logger logger = LoggerFactory.getLogger(SearXNGManager.class);
    private static final String IMAGE = "docker.io/searxng/searxng:latest";
    private static final String SERVICE = "searxng";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SearXNGProperties properties;
    private final DockerCommandExecutor docker;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String dockerExecutable;
    private volatile boolean available;
    private volatile boolean lifecycleRunning;
    private volatile boolean startedByThisApplication;
    private volatile boolean connectedByThisApplication;
    private volatile boolean stopRequested;
    private volatile Thread startupThread;

    public SearXNGManager(SearXNGProperties properties, DockerCommandExecutor docker, ObjectMapper objectMapper) {
        this.properties = properties;
        this.docker = docker;
        this.objectMapper = objectMapper;
        this.dockerExecutable = resolveDockerExecutable(properties.dockerExecutable());
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    @Override
    public synchronized void start() {
        if (lifecycleRunning) {
            return;
        }
        stopRequested = false;
        startupThread = Thread.currentThread();
        try {
            if (!properties.enabled()) {
                logger.info("SearXNG integration is disabled");
                lifecycleRunning = true;
                return;
            }
            if (!properties.autoStart()) {
                logger.info("SearXNG auto-start is disabled; checking the configured endpoint");
                available = waitForReadiness(Duration.ZERO);
                lifecycleRunning = true;
                if (!available) {
                    logger.warn("SearXNG is not ready at {}; search requests will return HTTP 503", properties.baseUrl());
                }
                return;
            }

            Path composeDirectory = composeDirectory();
            ensurePersistentConfiguration(composeDirectory);
            checkDocker();
            checkCompose();
            ensureImage(composeDirectory);
            boolean alreadyRunning = findContainer(composeDirectory);
            if (alreadyRunning) {
                logger.info("SearXNG container is already running; reusing it without claiming shutdown ownership");
            } else if (containerExists(composeDirectory)) {
                logger.info("Starting the existing stopped SearXNG container");
                startedByThisApplication = true;
                requireSuccess(composeCommand(composeDirectory, "start", SERVICE), properties.startupTimeout(),
                        "Could not start the existing SearXNG container");
            } else {
                logger.info("Creating and starting the SearXNG container with Docker Compose");
                startedByThisApplication = true;
                requireSuccess(composeCommand(composeDirectory, "up", "-d", "--no-deps", SERVICE),
                        properties.startupTimeout(), "Could not create the SearXNG container");
            }

            connectToDockerNetwork(composeDirectory);
            logger.info("Waiting up to {} for the SearXNG JSON API at {}",
                    properties.startupTimeout(), properties.baseUrl());
            if (!waitForReadiness(properties.startupTimeout())) {
                throw new IllegalStateException("SearXNG did not become ready before the startup timeout");
            }
            available = true;
            lifecycleRunning = true;
            logger.info("SearXNG is ready and its JSON search API is available");
        } catch (InterruptedException exception) {
            Thread.interrupted();
            cleanupAfterStartupFailure();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("SearXNG startup was interrupted", exception);
        } catch (RuntimeException | IOException exception) {
            cleanupAfterStartupFailure();
            throw new IllegalStateException("SearXNG startup failed: " + exception.getMessage(), exception);
        } finally {
            startupThread = null;
        }
    }

    @Override
    public void stop() {
        stopRequested = true;
        Thread starting = startupThread;
        if (starting != null && starting != Thread.currentThread()) {
            starting.interrupt();
        }
        synchronized (this) {
            available = false;
            lifecycleRunning = false;
            disconnectFromDockerNetwork();
            if (!startedByThisApplication || !properties.autoStop()) {
                logger.info("SearXNG container shutdown skipped; this application did not start it or auto-stop is disabled");
            } else {
                try {
                    Path directory = composeDirectory();
                    logger.info("Stopping the SearXNG container while preserving its image, container, and configuration");
                    requireSuccess(composeCommand(directory, "stop", "--timeout", "30", SERVICE), Duration.ofSeconds(40),
                            "Could not gracefully stop the SearXNG container");
                } catch (IOException | InterruptedException | RuntimeException exception) {
                    if (exception instanceof InterruptedException) {
                        Thread.currentThread().interrupt();
                    }
                    logger.error("Failed to stop the SearXNG container cleanly", exception);
                } finally {
                    startedByThisApplication = false;
                }
            }
        }
    }

    @Override
    public void stop(Runnable callback) {
        try {
            stop();
        } finally {
            callback.run();
        }
    }

    @Override
    public boolean isRunning() {
        return lifecycleRunning;
    }

    public boolean isAvailable() {
        return properties.enabled() && available && !stopRequested;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE - 2;
    }

    private void checkDocker() throws IOException, InterruptedException {
        logger.info("Checking that Docker Engine is installed and running");
        DockerCommandExecutor.CommandResult result = execute(List.of(dockerExecutable, "info", "--format", "{{.ServerVersion}}"),
                Path.of("."), Duration.ofSeconds(15));
        requireResult(result, "Docker Engine is unavailable. Install Docker Desktop/Engine and start its daemon.");
        logger.info("Docker Engine is available (version {})", result.output());
    }

    private void checkCompose() throws IOException, InterruptedException {
        logger.info("Checking Docker Compose availability");
        DockerCommandExecutor.CommandResult result = execute(List.of(dockerExecutable, "compose", "version", "--short"),
                Path.of("."), Duration.ofSeconds(15));
        requireResult(result, "Docker Compose v2 is unavailable. Install the Docker Compose plugin.");
        logger.info("Docker Compose is available (version {})", result.output());
    }

    private void ensureImage(Path directory) throws IOException, InterruptedException {
        logger.info("Checking whether Docker image {} is available locally", IMAGE);
        DockerCommandExecutor.CommandResult result = execute(List.of(dockerExecutable, "image", "inspect", IMAGE),
                directory, Duration.ofSeconds(30));
        if (result.succeeded()) {
            logger.info("SearXNG image is already available locally");
            return;
        }
        logger.info("SearXNG image is missing; downloading {} using Docker Compose", IMAGE);
        requireSuccess(composeCommand(directory, "pull", SERVICE), properties.startupTimeout(),
                "Could not download the SearXNG image; check Internet access and Docker registry availability");
        logger.info("SearXNG image download completed");
    }

    private boolean findContainer(Path directory) throws IOException, InterruptedException {
        String containerId = containerId(directory);
        if (containerId.isEmpty()) {
            return false;
        }
        DockerCommandExecutor.CommandResult status = execute(
                List.of(dockerExecutable, "inspect", "--format", "{{.State.Running}}", containerId),
                directory, Duration.ofSeconds(30));
        requireResult(status, "Could not inspect the existing SearXNG container");
        return "true".equalsIgnoreCase(status.output());
    }

    private String containerId(Path directory) throws IOException, InterruptedException {
        DockerCommandExecutor.CommandResult result = execute(
                composeCommand(directory, "ps", "--all", "--quiet", SERVICE), directory, Duration.ofSeconds(30));
        requireResult(result, "Could not query the SearXNG container");
        return result.output().lines().findFirst().orElse("").trim();
    }

    private boolean containerExists(Path directory) throws IOException, InterruptedException {
        return !containerId(directory).isEmpty();
    }

    private void connectToDockerNetwork(Path directory) throws IOException, InterruptedException {
        if (properties.dockerNetwork() == null || properties.dockerNetwork().isBlank()) {
            return;
        }
        String id = containerId(directory);
        if (id.isEmpty()) {
            throw new IllegalStateException("SearXNG container could not be found after startup");
        }
        DockerCommandExecutor.CommandResult inspected = execute(
                List.of(dockerExecutable, "network", "inspect", "--format", "{{json .Containers}}", properties.dockerNetwork()),
                directory, Duration.ofSeconds(30));
        requireResult(inspected, "Could not inspect Docker network " + properties.dockerNetwork());
        JsonNode containers = objectMapper.readTree(inspected.output());
        boolean alreadyConnected = containers.isObject() && containers.has(id);
        if (alreadyConnected) {
            logger.info("SearXNG is already attached to Docker network {}", properties.dockerNetwork());
            return;
        }
        logger.info("Connecting SearXNG to application Docker network {}", properties.dockerNetwork());
        DockerCommandExecutor.CommandResult connected = execute(
                List.of(dockerExecutable, "network", "connect", properties.dockerNetwork(), id), directory, Duration.ofSeconds(30));
        requireResult(connected, "Could not connect SearXNG to application Docker network " + properties.dockerNetwork());
        connectedByThisApplication = true;
    }

    private void disconnectFromDockerNetwork() {
        if (!connectedByThisApplication) {
            return;
        }
        try {
            Path directory = composeDirectory();
            String id = containerId(directory);
            if (!id.isEmpty()) {
                logger.info("Disconnecting SearXNG from application Docker network {}", properties.dockerNetwork());
                DockerCommandExecutor.CommandResult disconnected = execute(
                        List.of(dockerExecutable, "network", "disconnect", properties.dockerNetwork(), id),
                        directory, Duration.ofSeconds(30));
                requireResult(disconnected, "Could not disconnect SearXNG from application Docker network");
            }
        } catch (IOException | InterruptedException | RuntimeException exception) {
            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            logger.error("Failed to disconnect SearXNG from the application Docker network", exception);
        } finally {
            connectedByThisApplication = false;
        }
    }

    private boolean waitForReadiness(Duration timeout) throws InterruptedException {
        long deadline = System.nanoTime() + timeout.toNanos();
        do {
            if (stopRequested) {
                throw new InterruptedException("Application shutdown requested during SearXNG startup");
            }
            try {
                String query = URLEncoder.encode("searxng readiness", java.nio.charset.StandardCharsets.UTF_8);
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(endpointBaseUrl() + "/search?q=" + query + "&format=json"))
                        .timeout(probeTimeout(timeout, deadline))
                        .GET()
                        .build();
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                JsonNode body = objectMapper.readTree(response.body());
                if (response.statusCode() == 200 && body != null && body.path("results").isArray()) {
                    return true;
                }
                logger.debug("SearXNG readiness returned HTTP {}", response.statusCode());
            } catch (IOException | IllegalArgumentException exception) {
                logger.debug("SearXNG readiness probe failed: {}", exception.getMessage());
            }
            if (timeout.isZero() || System.nanoTime() >= deadline) {
                return false;
            }
            long remainingMillis = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime());
            TimeUnit.MILLISECONDS.sleep(Math.max(1, Math.min(1_000, remainingMillis)));
        } while (true);
    }

    private String endpointBaseUrl() {
        return properties.baseUrl().replaceAll("/+$", "");
    }

    private Duration probeTimeout(Duration timeout, long deadline) {
        if (timeout.isZero()) {
            return Duration.ofSeconds(3);
        }
        return Duration.ofNanos(Math.max(1, Math.min(Duration.ofSeconds(3).toNanos(), deadline - System.nanoTime())));
    }

    private Path composeDirectory() {
        Path path = Path.of(properties.dockerComposeDirectory()).toAbsolutePath().normalize();
        if (!Files.isRegularFile(path.resolve("docker-compose.yml"))) {
            throw new IllegalStateException("SearXNG Compose file not found: " + path.resolve("docker-compose.yml"));
        }
        if (!Files.isRegularFile(path.resolve("settings.yml"))) {
            throw new IllegalStateException("SearXNG settings file not found: " + path.resolve("settings.yml"));
        }
        return path;
    }

    private void ensurePersistentConfiguration(Path directory) throws IOException {
        Path envFile = directory.resolve(".env");
        String previous = Files.exists(envFile) ? Files.readString(envFile) : "";
        List<String> lines = new java.util.ArrayList<>(previous.lines().toList());
        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put("SEARXNG_SECRET", randomSecret());
        defaults.put("SEARXNG_HOST", "127.0.0.1");
        defaults.put("SEARXNG_PORT", "9080");
        defaults.put("SEARXNG_BASE_URL", "http://localhost:9080/");
        defaults.put("SEARXNG_VERSION", "latest");
        boolean changed = false;
        for (Map.Entry<String, String> entry : defaults.entrySet()) {
            String prefix = entry.getKey() + "=";
            boolean configured = lines.stream()
                    .anyMatch(line -> line.startsWith(prefix) && !line.substring(prefix.length()).isBlank());
            if (!configured) {
                lines.removeIf(line -> line.startsWith(prefix));
                lines.add(prefix + entry.getValue());
                changed = true;
            }
        }
        if (!changed) {
            return;
        }
        String contents = String.join(System.lineSeparator(), lines) + System.lineSeparator();
        Path temporary = Files.createTempFile(directory, ".searxng-env-", ".tmp");
        try {
            Files.writeString(temporary, contents);
            try {
                Files.setPosixFilePermissions(temporary, Set.of(
                        PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
            } catch (UnsupportedOperationException ignored) {
                logger.debug("POSIX file permissions are not supported for the generated SearXNG secret file");
            }
            try {
                Files.move(temporary, envFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException exception) {
                Files.move(temporary, envFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
        logger.info("Created or completed persistent SearXNG configuration in {}", envFile);
    }

    private String randomSecret() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private List<String> composeCommand(Path directory, String... arguments) {
        java.util.ArrayList<String> command = new java.util.ArrayList<>(
                List.of(dockerExecutable, "compose", "-f", directory.resolve("docker-compose.yml").toString()));
        command.addAll(List.of(arguments));
        return command;
    }

    private String resolveDockerExecutable(String configuredExecutable) {
        String executable = configuredExecutable == null || configuredExecutable.isBlank()
                ? "docker"
                : configuredExecutable;
        Path configuredPath = Path.of(executable);
        if (configuredPath.isAbsolute() || executable.contains("/") || executable.contains("\\")) {
            return executable;
        }

        String path = System.getenv("PATH");
        if (path != null) {
            for (String directory : path.split(java.io.File.pathSeparator)) {
                if (!directory.isBlank()) {
                    Path candidate = Path.of(directory).resolve(executable);
                    if (Files.isExecutable(candidate)) {
                        return candidate.toAbsolutePath().normalize().toString();
                    }
                }
            }
        }

        for (String candidate : List.of(
                "/opt/homebrew/bin/" + executable,
                "/usr/local/bin/" + executable,
                "/Applications/Docker.app/Contents/Resources/bin/" + executable
        )) {
            if (Files.isExecutable(Path.of(candidate))) {
                return candidate;
            }
        }
        return executable;
    }

    private DockerCommandExecutor.CommandResult execute(List<String> command, Path directory, Duration timeout)
            throws IOException, InterruptedException {
        logger.debug("Executing Docker command: {}", String.join(" ", command));
        DockerCommandExecutor.CommandResult result = docker.execute(command, directory, timeout);
        if (!result.output().isBlank()) {
            logger.debug("Docker command output: {}", result.output());
        }
        return result;
    }

    private void requireSuccess(List<String> command, Duration timeout, String message)
            throws IOException, InterruptedException {
        requireResult(execute(command, composeDirectory(), timeout), message);
    }

    private void requireResult(DockerCommandExecutor.CommandResult result, String message) {
        if (!result.succeeded()) {
            throw new IllegalStateException(message + " (exit code " + result.exitCode() + ")"
                    + (result.output().isBlank() ? "" : ": " + result.output()));
        }
    }

    private void cleanupAfterStartupFailure() {
        available = false;
        lifecycleRunning = false;
        disconnectFromDockerNetwork();
        if (startedByThisApplication && properties.autoStop()) {
            try {
                logger.warn("Startup did not complete; stopping the SearXNG container started by this application");
                DockerCommandExecutor.CommandResult result = docker.execute(
                        composeCommand(composeDirectory(), "stop", "--timeout", "30", SERVICE),
                        composeDirectory(), Duration.ofSeconds(40));
                requireResult(result, "Could not clean up SearXNG after startup failure");
            } catch (IOException exception) {
                logger.error("Could not clean up SearXNG after startup failure", exception);
            } catch (InterruptedException exception) {
                Thread.interrupted();
                logger.error("Interrupted while cleaning up SearXNG after startup failure", exception);
            } catch (RuntimeException exception) {
                logger.error("Could not clean up SearXNG after startup failure", exception);
            } finally {
                startedByThisApplication = false;
            }
        }
    }
}
