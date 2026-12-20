package com.example.gamedetails.repository;

import com.example.gamedetails.entity.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GameRepository extends JpaRepository<Game, Long> {

    @Query(
            value = """
                    SELECT g.*
                    FROM games g
                    JOIN game_details gd ON gd.appid = g.appid
                    WHERE JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.release_date.date')) = :releaseDate
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM games g
                    JOIN game_details gd ON gd.appid = g.appid
                    WHERE JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.release_date.date')) = :releaseDate
                    """,
            nativeQuery = true
    )
    Page<Game> findByReleaseDate(
            @Param("releaseDate") String releaseDate,
            Pageable pageable
    );

    @Query(
            value = """
                    SELECT g.*
                    FROM games g
                    WHERE LOWER(g.game_name) LIKE LOWER(CONCAT('%', :query, '%'))
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM games g
                    WHERE LOWER(g.game_name) LIKE LOWER(CONCAT('%', :query, '%'))
                    """,
            nativeQuery = true
    )
    Page<Game> searchByName(@Param("query") String query, Pageable pageable);

    @Query(
            value = """
                    SELECT g.*
                    FROM games g
                    JOIN game_details gd ON gd.appid = g.appid
                    WHERE (:isFree IS NULL OR gd.is_free = :isFree)
                      AND (:releaseDate IS NULL OR JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.release_date.date')) = :releaseDate)
                      AND (:platform IS NULL OR JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, CONCAT('$.platforms.', :platform))) = 'true')
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM games g
                    JOIN game_details gd ON gd.appid = g.appid
                    WHERE (:isFree IS NULL OR gd.is_free = :isFree)
                      AND (:releaseDate IS NULL OR JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.release_date.date')) = :releaseDate)
                      AND (:platform IS NULL OR JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, CONCAT('$.platforms.', :platform))) = 'true')
                    """,
            nativeQuery = true
    )
    Page<Game> filterGames(
            @Param("isFree") Boolean isFree,
            @Param("releaseDate") String releaseDate,
            @Param("platform") String platform,
            Pageable pageable
    );

    @Query(
            value = """
                    SELECT CAST(JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.metacritic.score')) AS UNSIGNED)
                    FROM games g
                    JOIN game_details gd ON gd.appid = g.appid
                    WHERE JSON_EXTRACT(gd.all_game_information, '$.metacritic.score') IS NOT NULL
                    ORDER BY
                      CASE WHEN :direction = 'DESC' THEN CAST(JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.metacritic.score')) AS UNSIGNED) END DESC,
                      CASE WHEN :direction = 'ASC' THEN CAST(JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.metacritic.score')) AS UNSIGNED) END ASC,
                      g.appid ASC
                    LIMIT :limit
                    """,
            nativeQuery = true
    )
    List<Integer> findTopMetacriticScores(@Param("direction") String direction, @Param("limit") int limit);

    @Query(
            value = """
                    SELECT CAST(JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.recommendations.total')) AS UNSIGNED)
                    FROM games g
                    JOIN game_details gd ON gd.appid = g.appid
                    WHERE JSON_EXTRACT(gd.all_game_information, '$.recommendations.total') IS NOT NULL
                    ORDER BY
                      CASE WHEN :direction = 'DESC' THEN CAST(JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.recommendations.total')) AS UNSIGNED) END DESC,
                      CASE WHEN :direction = 'ASC' THEN CAST(JSON_UNQUOTE(JSON_EXTRACT(gd.all_game_information, '$.recommendations.total')) AS UNSIGNED) END ASC,
                      g.appid ASC
                    LIMIT :limit
                    """,
            nativeQuery = true
    )
    List<Long> findTopRecommendationCounts(@Param("direction") String direction, @Param("limit") int limit);

    List<Game> findByAppidIn(List<Long> appids);
}