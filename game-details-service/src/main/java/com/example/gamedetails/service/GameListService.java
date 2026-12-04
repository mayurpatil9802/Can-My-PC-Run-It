package com.example.gamedetails.service;

import com.example.gamedetails.entity.Game;
import com.example.gamedetails.entity.GameDetails;
import com.example.gamedetails.repository.GameDetailsRepository;
import com.example.gamedetails.repository.GameRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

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