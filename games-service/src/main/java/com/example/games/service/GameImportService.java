package com.example.games.service;

import com.example.games.entity.Game;
import com.example.games.repository.GameRepository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameImportService {

    private static final int BATCH_SIZE = 30;
    private static final int NAME_MAX_LENGTH = 255;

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

    public int importFromDefaultPath() {
        return importFromPath(Path.of(defaultDataPath));
    }

    public int importFromPath(Path path) {
        List<AppRecord> records = objectMapper.readValue(path.toFile(), new TypeReference<>() {});

        List<Game> batch = new ArrayList<>(BATCH_SIZE);
        int imported = 0;

        for (AppRecord record : records) {
            if (record.appid() == null || record.name() == null) {
                continue;
            }
            batch.add(new Game(record.appid(), normalizeName(record.name())));
            if (batch.size() == BATCH_SIZE) {
                gameRepository.saveAll(batch);
                imported += batch.size();
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            gameRepository.saveAll(batch);
            imported += batch.size();
        }

        return imported;
    }

    private String normalizeName(String name) {
        if (name.length() <= NAME_MAX_LENGTH) {
            return name;
        }
        return name.substring(0, NAME_MAX_LENGTH);
    }

    private record AppRecord(Long appid, String name) {
    }
}