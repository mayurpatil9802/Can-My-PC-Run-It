package com.example.searxngmanager.controller;

import com.example.searxngmanager.service.SearXNGManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ManagerHealthController {

    private final SearXNGManager manager;

    public ManagerHealthController(SearXNGManager manager) {
        this.manager = manager;
    }

    @GetMapping("/internal/health")
    public ResponseEntity<Map<String, Boolean>> health() {
        boolean ready = manager.isAvailable();
        return ResponseEntity.status(ready ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("ready", ready));
    }
}
