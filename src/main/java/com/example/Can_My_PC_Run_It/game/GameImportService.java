package com.example.Can_My_PC_Run_It.game;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameImportService {

    private final GameRepository gameRepository;
    private final JsonMapper objectMapper;
    private final String defaultDataPath;

    public GameImportService(GameRepository gameRepository,
                             @Value("${games.appid.data-path:games_appid.json}") String defaultDataPath) {
        this.gameRepository = gameRepository;
        this.defaultDataPath = defaultDataPath;
        this.objectMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }

    @Transactional
    public int importFromDefaultPath() {
        return importFromPath(Path.of(defaultDataPath));
    }

    @Transactional
    public int importFromPath(Path path) {
        List<AppRecord> records = objectMapper.readValue(path.toFile(), new TypeReference<>() {});
        List<Game> games = new ArrayList<>(records.size());
        for (AppRecord record : records) {
            if (record.appid() == null || record.name() == null) {
                continue;
            }
            games.add(new Game(record.appid(), record.name()));
        }
        gameRepository.saveAll(games);
        return games.size();
    }

    private record AppRecord(Long appid, String name) {
    }
}
