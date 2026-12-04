package com.example.games.repository;

import com.example.games.entity.GameDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface GameDetailsRepository extends JpaRepository<GameDetails, Long> {
    @Query(value = "select * from game_details where appid = :appid", nativeQuery = true)
    Optional<GameDetails> getDetailsByAppid(@Param("appid") Long appid);
}