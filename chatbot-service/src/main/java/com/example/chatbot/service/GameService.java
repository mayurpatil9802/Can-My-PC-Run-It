package com.example.chatbot.service;

import com.example.chatbot.model.GameContext;
import com.example.chatbot.model.GameRequirements;
import com.example.chatbot.model.RouterDecision;
import com.example.chatbot.model.UserPcSpecs;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Optional;

@Service
public class GameService {

    private static final String GAME_NAMES_QUERY = "SELECT DISTINCT game_name FROM games_requirements";

    private static final String REQUIREMENTS_QUERY = """
            SELECT id, game_name, min_cpu_name, min_cpu_score, rec_cpu_name, rec_cpu_score,
                   min_gpu_name, min_gpu_score, rec_gpu_name, rec_gpu_score,
                   min_ram_gb, rec_ram_gb, min_storage_gb, rec_storage_gb
            FROM games_requirements
            WHERE game_name = ?
            """;

    private static final String HARDWARE_SCORE_QUERY = """
            SELECT performance_score
            FROM hardware_benchmarks
            WHERE hardware_type = ? AND LOWER(hardware_name) = LOWER(?)
            """;

    private static final RowMapper<GameRequirements> REQUIREMENTS_MAPPER = (rs, rowNum) -> {
        GameRequirements requirements = new GameRequirements();
        requirements.setGameName(rs.getString("game_name"));
        requirements.setMinimumCpuName(rs.getString("min_cpu_name"));
        requirements.setMinimumCpuScore(rs.getInt("min_cpu_score"));
        requirements.setRecommendedCpuName(rs.getString("rec_cpu_name"));
        requirements.setRecommendedCpuScore((Integer) rs.getObject("rec_cpu_score"));
        requirements.setMinimumGpuName(rs.getString("min_gpu_name"));
        requirements.setMinimumGpuScore(rs.getInt("min_gpu_score"));
        requirements.setRecommendedGpuName(rs.getString("rec_gpu_name"));
        requirements.setRecommendedGpuScore((Integer) rs.getObject("rec_gpu_score"));
        requirements.setMinimumRamGb(rs.getInt("min_ram_gb"));
        requirements.setRecommendedRamGb((Integer) rs.getObject("rec_ram_gb"));
        requirements.setMinimumStorageGb(rs.getInt("min_storage_gb"));
        requirements.setRecommendedStorageGb((Integer) rs.getObject("rec_storage_gb"));
        return requirements;
    };

    private final JdbcTemplate jdbcTemplate;
    private final WebSearchService webSearchService;

    public GameService(JdbcTemplate jdbcTemplate, WebSearchService webSearchService) {
        this.jdbcTemplate = jdbcTemplate;
        this.webSearchService = webSearchService;
    }

    public Mono<GameContext> execute(RouterDecision decision, String userQuery, UserPcSpecs pcSpecs) {
        if (!decision.queryDatabase()) {
            if (!decision.searchWeb()) {
                return Mono.just(new GameContext(decision.gameName(), "", "", false, ""));
            }
            return webSearchService.search(userQuery)
                    .map(results -> GameContext.notFound(decision.gameName()).withWebSearchResults(results));
        }

        return Mono.fromCallable(() -> findRequirements(decision.gameName()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(requirements -> {
                    if (requirements.isEmpty()) {
                        GameContext missing = GameContext.notFound(decision.gameName());
                        return webSearchService.search(userQuery)
                                .map(missing::withWebSearchResults);
                    }
                    GameRequirements game = requirements.get();
                    String data = formatRequirements(game);
                    String compatibility = pcSpecs == null ? "User PC specifications were not provided."
                            : compareScores(game, pcSpecs);
                    GameContext found = new GameContext(game.getGameName(), data, compatibility, false, "");
                    if (!decision.searchWeb()) {
                        return Mono.just(found);
                    }
                    return webSearchService.search(userQuery)
                            .map(results -> new GameContext(found.gameName(), found.gameData(), found.compatibility(), false, results));
                });
    }

    private Optional<GameRequirements> findRequirements(String gameName) {
        String normalized = GameNameMatcher.normalize(gameName);
        if (normalized.isEmpty()) {
            return Optional.empty();
        }
        List<String> gameNames = jdbcTemplate.queryForList(GAME_NAMES_QUERY, String.class);
        Optional<String> matchedName = GameNameMatcher.bestMatch(gameName, gameNames);
        if (matchedName.isEmpty()) {
            return Optional.empty();
        }
        return jdbcTemplate.query(REQUIREMENTS_QUERY, REQUIREMENTS_MAPPER, matchedName.get())
                .stream()
                .findFirst();
    }

    private String formatRequirements(GameRequirements game) {
        return """
                Minimum: CPU %s (score %d), GPU %s (score %d), RAM %d GB, storage %d GB.
                Recommended: CPU %s (score %s), GPU %s (score %s), RAM %s GB, storage %s GB.
                """.formatted(
                game.getMinimumCpuName(), game.getMinimumCpuScore(),
                game.getMinimumGpuName(), game.getMinimumGpuScore(),
                game.getMinimumRamGb(), game.getMinimumStorageGb(),
                game.getRecommendedCpuName(), game.getRecommendedCpuScore(),
                game.getRecommendedGpuName(), game.getRecommendedGpuScore(),
                game.getRecommendedRamGb(), game.getRecommendedStorageGb()
        );
    }

    private String compareScores(GameRequirements game, UserPcSpecs pc) {
        Integer cpuScore = resolveScore("CPU", pc.getCpuName(), pc.getCpuScore());
        Integer gpuScore = resolveScore("GPU", pc.getGpuName(), pc.getGpuScore());
        return "Minimum requirements: " + (meets(cpuScore, game.getMinimumCpuScore())
                && meets(gpuScore, game.getMinimumGpuScore())
                && meets(pc.getRamGb(), game.getMinimumRamGb())
                && meets(pc.getStorageGb(), game.getMinimumStorageGb()) ? "PASS" : "NOT MET")
                + "; recommended requirements: " + (meets(cpuScore, game.getRecommendedCpuScore())
                && meets(gpuScore, game.getRecommendedGpuScore())
                && meets(pc.getRamGb(), game.getRecommendedRamGb())
                && meets(pc.getStorageGb(), game.getRecommendedStorageGb()) ? "PASS" : "NOT MET")
                + ". Comparison is numeric, not based on component name strings.";
    }

    private Integer resolveScore(String hardwareType, String hardwareName, Integer suppliedScore) {
        if (suppliedScore != null) {
            return suppliedScore;
        }
        if (hardwareName == null || hardwareName.isBlank()) {
            return null;
        }
        List<Integer> scores = jdbcTemplate.query(
                HARDWARE_SCORE_QUERY,
                (rs, rowNum) -> rs.getInt("performance_score"),
                hardwareType,
                hardwareName
        );
        return scores.stream().findFirst().orElse(null);
    }

    private boolean meets(Integer actual, Integer required) {
        return actual != null && required != null && actual >= required;
    }
}
