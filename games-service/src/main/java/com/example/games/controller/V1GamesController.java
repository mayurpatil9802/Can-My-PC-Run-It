package com.example.games.controller;

import com.example.games.dto.GameDetailDto;
import com.example.games.dto.GameListItemDto;
import com.example.games.dto.GameDtoMapper;
import com.example.games.dto.GamesListResponse;
import com.example.games.entity.Game;
import com.example.games.entity.GameDetails;
import com.example.games.repository.GameDetailsRepository;
import com.example.games.repository.GameRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/games")
public class V1GamesController {

    private final GameRepository gameRepository;
    private final GameDetailsRepository gameDetailsRepository;
    private final GameDtoMapper mapper;

    public V1GamesController(GameRepository gameRepository,
                             GameDetailsRepository gameDetailsRepository,
                             GameDtoMapper mapper) {
        this.gameRepository = gameRepository;
        this.gameDetailsRepository = gameDetailsRepository;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<GamesListResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Game> gamePage = gameRepository.findAll(pageable);

        List<GameListItemDto> items = gamePage.getContent().stream()
                .map(game -> {
                    GameDetails details = gameDetailsRepository.findById(game.getAppid()).orElse(null);
                    return mapper.toCatalogDto(game, details);
                })
                .collect(Collectors.toList());

        GamesListResponse response = new GamesListResponse(
                items, page, size, gamePage.getTotalElements(), gamePage.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{appid}")
    public ResponseEntity<GameDetailDto> detail(@PathVariable Long appid) {
        Game game = gameRepository.findById(appid).orElse(null);
        GameDetails details = gameDetailsRepository.getDetailsByAppid(appid).orElse(null);
        return ResponseEntity.ok(mapper.toDetailDto(game, details));
        // return gameRepository.findById(appid)
        //         .map(game -> {
        //             GameDetails details = gameDetailsRepository.findByAppid(appid).orElse(null);
        //             return ResponseEntity.ok(mapper.toDetailDto(game, details));
        //         })
        //         .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
