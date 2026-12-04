package com.example.gamedetails.repository;

import com.example.gamedetails.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {
}