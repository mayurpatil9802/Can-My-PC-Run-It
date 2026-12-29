package com.example.searxngmanager.service;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public interface DockerCommandExecutor {

    CommandResult execute(List<String> command, Path workingDirectory, Duration timeout)
            throws IOException, InterruptedException;

    record CommandResult(int exitCode, String output) {
        public boolean succeeded() {
            return exitCode == 0;
        }
    }
}
