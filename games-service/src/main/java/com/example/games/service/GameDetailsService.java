package com.example.games.service;

import com.example.games.entity.GameDetails;
import com.example.games.repository.GameDetailsRepository;
import com.example.games.repository.GameRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GameDetailsService {

    private static final Logger log = LoggerFactory.getLogger(GameDetailsService.class);
    private static final String APP_DETAILS_URL = "https://store.steampowered.com/api/appdetails?appids={appid}";

    private final GameRepository gameRepository;
    private final GameDetailsRepository gameDetailsRepository;
    private final RestClient restClient;
    private final JsonMapper objectMapper;
    private final int batchSize;
    private final long requestDelayMs;

    public GameDetailsService(GameRepository gameRepository,
                              GameDetailsRepository gameDetailsRepository,
                              @Value("${games.details.batch-size:5}") int batchSize,
                              @Value("${games.details.delay-ms:1500}") long requestDelayMs) {
        this.gameRepository = gameRepository;
        this.gameDetailsRepository = gameDetailsRepository;
        this.batchSize = batchSize;
        this.requestDelayMs = requestDelayMs;
        this.objectMapper = JsonMapper.builder().build();
        this.restClient = RestClient.create();
    }

    public Map<String, Object> fetchAndStoreAllDetails() {
        List<Long> appIds = gameRepository.findAppIdsMissingDetails();
        log.info("Missing game_details count: {}", appIds.size());
        int stored = 0;
        int failed = 0;
        int skipped = 0;

        for (int i = 0; i < appIds.size(); i += batchSize) {
            List<Long> chunk = appIds.subList(i, Math.min(i + batchSize, appIds.size()));
            Map<Long, GameDetails> batch = new LinkedHashMap<>(chunk.size());

            for (Long appid : chunk) {
                try {
                    log.info("Fetching details for appid: {}", appid);
                    GameDetails details = fetchDetailsForAppId(appid);
                    if (details == null) {
                        skipped++;
                    } else {
                        batch.put(appid, details);
                    }
                } catch (RestClientException e) {
                    failed++;
                    log.warn("Request failed for appid: {} - {}", appid, e.getMessage());
                } catch (Exception e) {
                    failed++;
                    log.error("Failed to fetch/store details for appid: {}", appid, e);
                }
                delayBetweenRequests();
            }

            if (!batch.isEmpty()) {
                try {
                    stored += saveBatch(batch);
                } catch (Exception e) {
                    failed += batch.size();
                    log.error("Failed to insert batch for appids: {}", new ArrayList<>(batch.keySet()), e);
                }
            }
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalMissing", appIds.size());
        summary.put("stored", stored);
        summary.put("skipped", skipped);
        summary.put("failed", failed);
        log.info("Fetch complete. totalMissing={}, stored={}, skipped={}, failed={}", appIds.size(), stored, skipped, failed);
        return summary;
    }

    private void delayBetweenRequests() {
        if (requestDelayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(requestDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting between Steam API requests", e);
        }
    }

    private int saveBatch(Map<Long, GameDetails> batch) {
        List<Long> appids = new ArrayList<>(batch.keySet());
        int count = gameDetailsRepository.saveAll(new ArrayList<>(batch.values())).size();
        log.info("Inserted batch of {} appids: {}", count, appids);
        return count;
    }

    private GameDetails fetchDetailsForAppId(Long appid) {
        String response = restClient.get()
                .uri(APP_DETAILS_URL, appid)
                .retrieve()
                .body(String.class);

        if (response == null || response.isBlank()) {
            log.warn("Null or empty response from APP_DETAILS_URL for appid: {}", appid);
            return null;
        }

        JsonNode root;
        try {
            root = objectMapper.readTree(response);
        } catch (Exception e) {
            log.warn("Failed to parse response for appid: {}", appid, e);
            return null;
        }
        JsonNode appNode = root.path(String.valueOf(appid));
        if (!appNode.path("success").asBoolean(false) || appNode.path("data").isMissingNode() || appNode.path("data").isNull()) {
            log.warn("No valid data in response for appid: {}", appid);
            return null;
        }

        JsonNode data = appNode.path("data");

        GameDetails details = new GameDetails();
        details.setAppid(appid);
        details.setIsFree(data.path("is_free").asBoolean(false));
        details.setDescription(buildDescriptionJson(data));
        details.setHeaderImageUrl(textOrNull(data.path("header_image")));
        details.setWindowsRequirements(buildRequirementsJson(data.path("pc_requirements")));
        details.setMacRequirements(buildRequirementsJson(data.path("mac_requirements")));
        details.setLinuxRequirements(buildRequirementsJson(data.path("linux_requirements")));
        details.setAllGameInformation(data.toString());
        return details;
    }

    private String buildDescriptionJson(JsonNode data) {
        ObjectNode description = objectMapper.createObjectNode();
        putTextOrNull(description, "detailed_description", data.path("detailed_description"));
        putTextOrNull(description, "about_the_game", data.path("about_the_game"));
        putTextOrNull(description, "short_description", data.path("short_description"));
        return description.toString();
    }

    private String buildRequirementsJson(JsonNode requirementsNode) {
        ObjectNode requirements = objectMapper.createObjectNode();
        if (requirementsNode == null || requirementsNode.isMissingNode() || requirementsNode.isNull() || !requirementsNode.isObject()) {
            requirements.putNull("minimum");
            requirements.putNull("maximum");
            return requirements.toString();
        }

        JsonNode minimumNode = requirementsNode.path("minimum");
        JsonNode maximumNode = requirementsNode.path("maximum");
        if (maximumNode.isMissingNode() || maximumNode.isNull()) {
            maximumNode = requirementsNode.path("recommended");
        }

        putNodeValue(requirements, "minimum", minimumNode);
        putNodeValue(requirements, "maximum", maximumNode);
        return requirements.toString();
    }

    private void putTextOrNull(ObjectNode target, String field, JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            target.putNull(field);
            return;
        }
        target.put(field, node.asString());
    }

    private void putNodeValue(ObjectNode target, String field, JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            target.putNull(field);
            return;
        }
        if (node.isString()) {
            target.put(field, node.asString());
            return;
        }
        target.set(field, node);
    }

    private String textOrNull(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        return node.asString();
    }
}