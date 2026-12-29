package com.example.searxngmanager.service;

import com.example.searxngmanager.config.SearXNGProperties;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearXNGManagerTest {

    @TempDir
    private Path tempDirectory;
    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void dockerUnavailableFailsStartupBeforeContainerCommands() throws Exception {
        FakeDocker docker = new FakeDocker();
        docker.dockerAvailable = false;
        SearXNGManager manager = manager(docker, Duration.ofMillis(100), 200);

        IllegalStateException exception = assertThrows(IllegalStateException.class, manager::start);

        assertTrue(exception.getMessage().contains("Docker Engine is unavailable"));
        assertFalse(manager.isAvailable());
        assertEquals(1, docker.commands.size());
    }

    @Test
    void usesConfiguredDockerExecutableForEveryCommand() throws Exception {
        FakeDocker docker = new FakeDocker();
        SearXNGManager manager = manager(docker, Duration.ofSeconds(2), 200, "", "/custom/bin/docker");

        manager.start();
        manager.stop();

        assertTrue(docker.commands.stream().allMatch(command -> command.get(0).equals("/custom/bin/docker")));
    }

    @Test
    void createsContainerPullsMissingImageWaitsForApiAndStopsOnShutdown() throws Exception {
        FakeDocker docker = new FakeDocker();
        docker.imageAvailable = false;
        SearXNGManager manager = manager(docker, Duration.ofSeconds(2), 200);

        manager.start();

        assertTrue(manager.isAvailable());
        assertTrue(docker.commands.stream().anyMatch(command -> command.contains("pull")));
        assertTrue(docker.commands.stream().anyMatch(command -> command.contains("up")));
        String searxngEnvironment = Files.readString(docker.directory.resolve(".env"));
        assertTrue(searxngEnvironment.contains("SEARXNG_SECRET="));
        assertTrue(searxngEnvironment.contains("SEARXNG_BASE_URL=http://localhost:9080/"));

        AtomicBoolean callbackCalled = new AtomicBoolean();
        manager.stop(() -> callbackCalled.set(true));

        assertTrue(callbackCalled.get());
        assertFalse(manager.isAvailable());
        assertEquals(1, docker.countCommand("stop"));
    }

    @Test
    void reusesAlreadyRunningContainerAndDoesNotStopContainerItDidNotStart() throws Exception {
        FakeDocker docker = new FakeDocker();
        docker.containerExists = true;
        docker.containerRunning = true;
        SearXNGManager manager = manager(docker, Duration.ofSeconds(2), 200);

        manager.start();
        manager.stop();

        assertFalse(manager.isAvailable());
        assertEquals(0, docker.countCommand("up"));
        assertEquals(0, docker.countCommand("start"));
        assertEquals(0, docker.countCommand("stop"));
    }

    @Test
    void startsStoppedContainerAndStopsItOnShutdown() throws Exception {
        FakeDocker docker = new FakeDocker();
        docker.containerExists = true;
        docker.containerRunning = false;
        SearXNGManager manager = manager(docker, Duration.ofSeconds(2), 200);

        manager.start();
        manager.stop();

        assertEquals(1, docker.countCommand("start"));
        assertEquals(1, docker.countCommand("stop"));
    }

    @Test
    void restartsStoppedManagerAndContainerIdempotently() throws Exception {
        FakeDocker docker = new FakeDocker();
        SearXNGManager manager = manager(docker, Duration.ofSeconds(2), 200);

        manager.start();
        manager.stop();
        manager.start();
        manager.stop();

        assertEquals(1, docker.countCommand("up"));
        assertEquals(1, docker.countCommand("start"));
        assertEquals(2, docker.countCommand("stop"));
    }

    @Test
    void connectsAndDisconnectsManagedContainerFromConfiguredApplicationNetwork() throws Exception {
        FakeDocker docker = new FakeDocker();
        SearXNGManager manager = manager(docker, Duration.ofSeconds(2), 200, "app-network");

        manager.start();
        manager.stop();

        assertEquals(1, docker.countCommand("connect"));
        assertEquals(1, docker.countCommand("disconnect"));
    }

    @Test
    void failedReadinessStopsContainerStartedByThisApplication() throws Exception {
        FakeDocker docker = new FakeDocker();
        SearXNGManager manager = manager(docker, Duration.ofMillis(30), 503);

        IllegalStateException exception = assertThrows(IllegalStateException.class, manager::start);

        assertTrue(exception.getMessage().contains("did not become ready"));
        assertEquals(1, docker.countCommand("up"));
        assertEquals(1, docker.countCommand("stop"));
        assertFalse(manager.isAvailable());
    }

    @Test
    void shutdownDuringStartupInterruptsStartupAndStopsItsContainer() throws Exception {
        FakeDocker docker = new FakeDocker();
        docker.blockStartup = true;
        SearXNGManager manager = manager(docker, Duration.ofSeconds(2), 200);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            var startup = executor.submit(manager::start);
            assertTrue(docker.startupCommandStarted.await(2, TimeUnit.SECONDS));

            manager.stop();

            assertThrows(ExecutionException.class, () -> startup.get(2, TimeUnit.SECONDS));
            assertEquals(1, docker.countCommand("stop"));
            assertFalse(manager.isAvailable());
        } finally {
            executor.shutdownNow();
        }
    }

    private SearXNGManager manager(FakeDocker docker, Duration startupTimeout, int readinessStatus) throws IOException {
        return manager(docker, startupTimeout, readinessStatus, "");
    }

    private SearXNGManager manager(FakeDocker docker, Duration startupTimeout, int readinessStatus, String network)
            throws IOException {
        return manager(docker, startupTimeout, readinessStatus, network, "docker");
    }

    private SearXNGManager manager(
            FakeDocker docker, Duration startupTimeout, int readinessStatus, String network, String dockerExecutable)
            throws IOException {
        docker.directory = Files.createDirectories(tempDirectory.resolve("searxng"));
        Files.writeString(docker.directory.resolve("docker-compose.yml"), "services: {}");
        Files.writeString(docker.directory.resolve("settings.yml"), "search: {}");
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/search", exchange -> {
            byte[] body = "{\"results\":[]}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(readinessStatus, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        SearXNGProperties properties = new SearXNGProperties(
                true,
                "http://127.0.0.1:" + server.getAddress().getPort(),
                startupTimeout,
                Duration.ofSeconds(1),
                docker.directory.toString(),
                network,
                dockerExecutable,
                true,
                true
        );
        return new SearXNGManager(properties, docker, new ObjectMapper());
    }

    private static final class FakeDocker implements DockerCommandExecutor {
        private final List<List<String>> commands = new ArrayList<>();
        private Path directory;
        private boolean dockerAvailable = true;
        private boolean imageAvailable = true;
        private boolean containerExists;
        private boolean containerRunning;
        private boolean blockStartup;
        private final CountDownLatch startupCommandStarted = new CountDownLatch(1);
        private final CountDownLatch allowStartupCommand = new CountDownLatch(1);

        @Override
        public CommandResult execute(List<String> command, Path workingDirectory, Duration timeout)
                throws InterruptedException {
            commands.add(List.copyOf(command));
            if (command.contains("info")) {
                return result(dockerAvailable, "27.0.0");
            }
            if (command.contains("version")) {
                return result(true, "2.29.0");
            }
            if (command.contains("inspect") && command.contains(IMAGE)) {
                return result(imageAvailable, "");
            }
            if (command.contains("ps")) {
                return result(true, containerExists ? "container-id" : "");
            }
            if (command.contains("network") && command.contains("inspect")) {
                return result(true, "{}");
            }
            if (command.contains("--format")) {
                return result(true, Boolean.toString(containerRunning));
            }
            if (command.contains("pull")) {
                imageAvailable = true;
                return result(true, "");
            }
            if (command.contains("up")) {
                if (blockStartup) {
                    startupCommandStarted.countDown();
                    allowStartupCommand.await();
                }
                containerExists = true;
                containerRunning = true;
                return result(true, "");
            }
            if (command.contains("start")) {
                containerExists = true;
                containerRunning = true;
                return result(true, "");
            }
            if (command.contains("stop")) {
                containerRunning = false;
                return result(true, "");
            }
            return result(true, "");
        }

        private int countCommand(String command) {
            return (int) commands.stream().filter(arguments -> arguments.contains(command)).count();
        }

        private CommandResult result(boolean succeeds, String output) {
            return new CommandResult(succeeds ? 0 : 1, output);
        }
    }

    private static final String IMAGE = "docker.io/searxng/searxng:latest";
}
