package com.example.gamedetails.repository;

import com.example.gamedetails.entity.GameDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GameDetailsRepository extends JpaRepository<GameDetails, Long> {
    Optional<GameDetails> findByAppid(Long appid);
}