package com.example.searxngmanager;

import com.example.searxngmanager.config.SearXNGProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(SearXNGProperties.class)
public class SearXNGManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SearXNGManagerApplication.class, args);
    }
}
