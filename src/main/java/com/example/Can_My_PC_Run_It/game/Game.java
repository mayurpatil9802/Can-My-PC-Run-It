package com.example.Can_My_PC_Run_It.game;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "games")
public class Game {

    @Id
    @Column(name = "appid")
    private Long appid;

    @Column(name = "game_name", nullable = false, length = 255)
    private String gameName;

    public Game() {
    }

    public Game(Long appid, String gameName) {
        this.appid = appid;
        this.gameName = gameName;
    }

    public Long getAppid() {
        return appid;
    }

    public void setAppid(Long appid) {
        this.appid = appid;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }
}
