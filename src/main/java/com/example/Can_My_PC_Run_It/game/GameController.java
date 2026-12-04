package com.example.Can_My_PC_Run_It.game;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameRepository gameRepository;
    private final GameImportService gameImportService;

    public GameController(GameRepository gameRepository, GameImportService gameImportService) {
        this.gameRepository = gameRepository;
        this.gameImportService = gameImportService;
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
}
