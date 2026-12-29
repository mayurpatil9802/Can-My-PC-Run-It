package com.example.searxngmanager.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@EnabledOnOs({OS.MAC, OS.LINUX})
class ProcessDockerCommandExecutorTest {

    private final ProcessDockerCommandExecutor executor = new ProcessDockerCommandExecutor();

    @Test
    void capturesCommandExitCodeAndOutput() throws Exception {
        DockerCommandExecutor.CommandResult result = executor.execute(
                List.of("printf", "docker-cli-check"), Path.of("."), Duration.ofSeconds(2));

        assertEquals(0, result.exitCode());
        assertEquals("docker-cli-check", result.output());
    }

    @Test
    void killsCommandWhenTimeoutExpires() {
        IOException exception = assertThrows(IOException.class, () -> executor.execute(
                List.of("/bin/sleep", "5"), Path.of("."), Duration.ofMillis(50)));

        assertTrue(exception.getMessage().contains("timed out"));
    }
}
