package com.example.searxngmanager.service;

import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class ProcessDockerCommandExecutor implements DockerCommandExecutor {

    private static final int MAX_CAPTURED_OUTPUT_BYTES = 32 * 1024;

    @Override
    public CommandResult execute(List<String> command, Path workingDirectory, Duration timeout)
            throws IOException, InterruptedException {
        Process process = new ProcessBuilder(command)
                .directory(workingDirectory.toFile())
                .redirectErrorStream(true)
                .start();
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        Thread outputReader = new Thread(() -> drain(process.getInputStream(), captured), "docker-command-output");
        outputReader.setDaemon(true);
        outputReader.start();

        try {
            if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                process.destroy();
                if (!process.waitFor(2, TimeUnit.SECONDS)) {
                    process.destroyForcibly();
                    process.waitFor(2, TimeUnit.SECONDS);
                }
                outputReader.join(2_000);
                throw new IOException("Docker command timed out after " + timeout + ": " + String.join(" ", command)
                        + output(captured));
            }
            outputReader.join(2_000);
            return new CommandResult(process.exitValue(), output(captured));
        } catch (InterruptedException exception) {
            process.destroy();
            if (!process.waitFor(2, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
            outputReader.interrupt();
            throw exception;
        }
    }

    private void drain(InputStream input, ByteArrayOutputStream captured) {
        try (input) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) != -1) {
                synchronized (captured) {
                    int remaining = MAX_CAPTURED_OUTPUT_BYTES - captured.size();
                    if (remaining > 0) {
                        captured.write(buffer, 0, Math.min(read, remaining));
                    }
                }
            }
        } catch (IOException ignored) {
            // The process may close its output stream while being terminated.
        }
    }

    private String output(ByteArrayOutputStream captured) {
        synchronized (captured) {
            return captured.toString(java.nio.charset.StandardCharsets.UTF_8).trim();
        }
    }
}
