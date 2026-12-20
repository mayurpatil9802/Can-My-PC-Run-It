package com.example.gamedetails.controller;

import com.example.gamedetails.dto.GameComparison;
import com.example.gamedetails.entity.Game;
import com.example.gamedetails.entity.GameDetails;
import com.example.gamedetails.service.GameListService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/games/list")
public class GameListController {

    private static final Set<String> SORTABLE_GAME_FIELDS = Set.of("appid", "gameName");
    private static final Set<String> TOP_GAME_COLUMNS =
            Set.of("appid", "gameName", "metacriticScore", "recommendations");
    private static final Set<String> PLATFORMS = Set.of("windows", "mac", "linux");
    private static final int MAX_PAGE_SIZE = 200;
    private static final int MAX_TOP_LIMIT = 500;

    private final GameListService gameListService;

    public GameListController(GameListService gameListService) {
        this.gameListService = gameListService;
    }

    @GetMapping("/games")
    public ResponseEntity<Page<Game>> getGames(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {
        if (size > MAX_PAGE_SIZE) {
            return ResponseEntity.badRequest().build();
        }
        Sort sort = Sort.unsorted();
        if (sortBy != null) {
            if (!SORTABLE_GAME_FIELDS.contains(sortBy)) {
                return ResponseEntity.badRequest().build();
            }
            try {
                sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
            } catch (IllegalArgumentException exception) {
                return ResponseEntity.badRequest().build();
            }
        } else if (!"ASC".equalsIgnoreCase(direction)) {
            return ResponseEntity.badRequest().build();
        }
        Pageable pageable;
        try {
            pageable = PageRequest.of(page, size, sort);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(gameListService.getGames(pageable));
    }

    @GetMapping("/games/by-release-date")
    public ResponseEntity<Page<Game>> getGamesByReleaseDate(
            @RequestParam String releaseDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (size > MAX_PAGE_SIZE) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Pageable pageable = PageRequest.of(page, size);
            return ResponseEntity.ok(gameListService.getGamesByReleaseDate(releaseDate, pageable));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/games/search")
    public ResponseEntity<Page<Game>> searchGames(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (q.isBlank() || size > MAX_PAGE_SIZE) {
            return ResponseEntity.badRequest().build();
        }
        try {
            return ResponseEntity.ok(gameListService.searchGames(q.trim(), PageRequest.of(page, size)));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/games/filter")
    public ResponseEntity<Page<Game>> filterGames(
            @RequestParam(required = false) Boolean isFree,
            @RequestParam(required = false) String releaseDate,
            @RequestParam(required = false) String platform,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if ((isFree == null && releaseDate == null && platform == null)
                || (platform != null && !PLATFORMS.contains(platform.toLowerCase()))
                || size > MAX_PAGE_SIZE) {
            return ResponseEntity.badRequest().build();
        }
        try {
            String normalizedPlatform = platform == null ? null : platform.toLowerCase();
            return ResponseEntity.ok(gameListService.filterGames(
                    isFree, releaseDate, normalizedPlatform, PageRequest.of(page, size)));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/games/top")
    public ResponseEntity<List<?>> getTopGames(
            @RequestParam String column,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "DESC") String direction) {
        if (!TOP_GAME_COLUMNS.contains(column) || limit < 1 || limit > MAX_TOP_LIMIT
                || direction == null
                || (!"ASC".equalsIgnoreCase(direction) && !"DESC".equalsIgnoreCase(direction))) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Sort.Direction sortDirection = Sort.Direction.fromString(direction);
            Sort sort = Sort.by(sortDirection, column);
            return ResponseEntity.ok(gameListService.getTopGameValues(limit, column, sort));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/games/compare")
    public ResponseEntity<List<GameComparison>> compareGames(@RequestParam List<Long> appids) {
        List<Long> uniqueAppids = appids.stream().distinct().toList();
        if (uniqueAppids.size() < 2 || uniqueAppids.size() > 5) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(gameListService.compareGames(uniqueAppids));
    }

    @GetMapping("/details")
    public ResponseEntity<Page<GameDetails>> getGameDetails(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(gameListService.getGameDetails(pageable));
    }
}