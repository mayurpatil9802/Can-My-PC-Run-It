package com.example.games.controller;

import com.example.games.entity.Game;
import com.example.games.entity.GameDetails;
import com.example.games.repository.GameRepository;
import com.example.games.repository.GameDetailsRepository;
import com.example.games.service.GameDetailsService;
import com.example.games.service.GameImportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/games")
public class GamesController {

    private final GameRepository gameRepository;
    private final GameDetailsRepository gameDetailsRepository;
    private final GameImportService gameImportService;
    private final GameDetailsService gameDetailsService;

    public GamesController(GameRepository gameRepository,
                           GameDetailsRepository gameDetailsRepository,
                           GameImportService gameImportService,
                           GameDetailsService gameDetailsService) {
        this.gameRepository = gameRepository;
        this.gameDetailsRepository = gameDetailsRepository;
        this.gameImportService = gameImportService;
        this.gameDetailsService = gameDetailsService;
    }

    @GetMapping("/{appid}")
    public ResponseEntity<Game> getByAppId(@PathVariable Long appid) {
        return gameRepository.findById(appid)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importGames() {
        int imported = gameImportService.importFromDefaultPath();
        return ResponseEntity.ok(Map.of("imported", imported));
    }

    @PostMapping("/details/fetch")
    public ResponseEntity<Map<String, Object>> fetchGameDetails() {
        return ResponseEntity.ok(gameDetailsService.fetchAndStoreAllDetails());
    }

    @GetMapping("/list/games")
    public ResponseEntity<Page<Game>> getGames(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(gameRepository.findAll(pageable));
    }

    @GetMapping("/list/details")
    public ResponseEntity<Page<GameDetails>> getGameDetails(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(gameDetailsRepository.findAll(pageable));
    }
}