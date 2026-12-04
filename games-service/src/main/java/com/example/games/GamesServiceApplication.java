package com.example.games;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
@EnableJpaRepositories (basePackages = {"com.example.games.repository"})
@SpringBootApplication
public class GamesServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(GamesServiceApplication.class, args);
    }
}