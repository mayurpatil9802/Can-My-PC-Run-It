package com.example.gamedetails.service;

import com.example.gamedetails.dto.GameComparison;
import com.example.gamedetails.entity.Game;
import com.example.gamedetails.entity.GameDetails;
import com.example.gamedetails.repository.GameDetailsRepository;
import com.example.gamedetails.repository.GameRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GameListService {

    private final GameRepository gameRepository;
    private final GameDetailsRepository gameDetailsRepository;

    public GameListService(GameRepository gameRepository, GameDetailsRepository gameDetailsRepository) {
        this.gameRepository = gameRepository;
        this.gameDetailsRepository = gameDetailsRepository;
    }

    public Page<Game> getGames(Pageable pageable) {
        return gameRepository.findAll(pageable);
    }

    public Page<Game> getGamesByReleaseDate(String releaseDate, Pageable pageable) {
        return gameRepository.findByReleaseDate(releaseDate, pageable);
    }

    public Page<Game> searchGames(String query, Pageable pageable) {
        return gameRepository.searchByName(query, pageable);
    }

    public Page<Game> filterGames(Boolean isFree, String releaseDate, String platform, Pageable pageable) {
        return gameRepository.filterGames(isFree, releaseDate, platform, pageable);
    }

    public List<?> getTopGameValues(int limit, String column, Sort sort) {
        if ("metacriticScore".equals(column)) {
            return gameRepository.findTopMetacriticScores(sortOrder(sort), limit);
        }
        if ("recommendations".equals(column)) {
            return gameRepository.findTopRecommendationCounts(sortOrder(sort), limit);
        }
        List<Game> games = gameRepository.findAll(PageRequest.of(0, limit, sort)).getContent();
        if ("appid".equals(column)) {
            return games.stream().map(Game::getAppid).toList();
        }
        return games.stream().map(Game::getGameName).toList();
    }

    public List<GameComparison> compareGames(List<Long> appids) {
        Map<Long, Game> gamesById = gameRepository.findAllById(appids).stream()
                .collect(Collectors.toMap(Game::getAppid, Function.identity()));
        Map<Long, GameDetails> detailsById = gameDetailsRepository.findAllById(appids).stream()
                .collect(Collectors.toMap(GameDetails::getAppid, Function.identity()));
        if (gamesById.size() != appids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more games were not found.");
        }
        return appids.stream()
                .map(appid -> {
                    Game game = gamesById.get(appid);
                    return new GameComparison(appid, game.getGameName(), detailsById.get(appid));
                })
                .toList();
    }

    private String sortOrder(Sort sort) {
        return sort.stream().findFirst()
                .map(order -> order.getDirection().name())
                .orElse(Sort.Direction.DESC.name());
    }

    public Page<GameDetails> getGameDetails(Pageable pageable) {
        return gameDetailsRepository.findAll(pageable);
    }

    public Page<Game> getGames(int page, int size) {
        return gameRepository.findAll(PageRequest.of(page, size));
    }

    public Page<GameDetails> getGameDetails(int page, int size) {
        return gameDetailsRepository.findAll(PageRequest.of(page, size));
    }
}