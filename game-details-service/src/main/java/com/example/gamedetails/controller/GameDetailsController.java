package com.example.gamedetails.controller;

import com.example.gamedetails.entity.GameDetails;
import com.example.gamedetails.repository.GameDetailsRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game-details")
public class GameDetailsController {

    private final GameDetailsRepository gameDetailsRepository;

    public GameDetailsController(GameDetailsRepository gameDetailsRepository) {
        this.gameDetailsRepository = gameDetailsRepository;
    }

    @GetMapping("/{appid}")
    public ResponseEntity<GameDetails> getByAppId(@PathVariable Long appid) {
        return gameDetailsRepository.findByAppid(appid)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}