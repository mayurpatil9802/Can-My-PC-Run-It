package com.example.searxngmanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "searxng")
public record SearXNGProperties(
        boolean enabled,
        String baseUrl,
        Duration startupTimeout,
        Duration requestTimeout,
        String dockerComposeDirectory,
        String dockerNetwork,
        String dockerExecutable,
        boolean autoStart,
        boolean autoStop
) {
    public SearXNGProperties {
        dockerExecutable = dockerExecutable == null || dockerExecutable.isBlank() ? "docker" : dockerExecutable;
    }
}
