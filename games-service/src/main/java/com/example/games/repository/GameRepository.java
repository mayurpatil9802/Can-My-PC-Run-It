package com.example.games.repository;

import com.example.games.entity.Game;
import com.example.games.entity.GameDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
public interface GameRepository extends JpaRepository<Game, Long> {

    @Query("select g.appid from Game g")
    List<Long> findAllAppIds();

    @Query("select g.appid from Game g where g.appid not in (select gd.appid from GameDetails gd)")
    List<Long> findAppIdsMissingDetails();
}