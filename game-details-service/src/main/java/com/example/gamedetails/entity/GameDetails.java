package com.example.gamedetails.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "game_details")
public class GameDetails {

    @Id
    @Column(name = "appid")
    private Long appid;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appid", insertable = false, updatable = false)
    @JsonIgnore
    private Game game;

    @Column(name = "is_free")
    private Boolean isFree = false;

    @Column(name = "description", columnDefinition = "json")
    private String description;

    @Column(name = "header_image_url", columnDefinition = "text")
    private String headerImageUrl;

    @Column(name = "windows_requirements", columnDefinition = "json")
    private String windowsRequirements;

    @Column(name = "mac_requirements", columnDefinition = "json")
    private String macRequirements;

    @Column(name = "linux_requirements", columnDefinition = "json")
    private String linuxRequirements;

    @Column(name = "all_game_information", columnDefinition = "json")
    private String allGameInformation;

    public GameDetails() {
    }

    public Long getAppid() {
        return appid;
    }

    public void setAppid(Long appid) {
        this.appid = appid;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Boolean getIsFree() {
        return isFree;
    }

    public void setIsFree(Boolean isFree) {
        this.isFree = isFree;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHeaderImageUrl() {
        return headerImageUrl;
    }

    public void setHeaderImageUrl(String headerImageUrl) {
        this.headerImageUrl = headerImageUrl;
    }

    public String getWindowsRequirements() {
        return windowsRequirements;
    }

    public void setWindowsRequirements(String windowsRequirements) {
        this.windowsRequirements = windowsRequirements;
    }

    public String getMacRequirements() {
        return macRequirements;
    }

    public void setMacRequirements(String macRequirements) {
        this.macRequirements = macRequirements;
    }

    public String getLinuxRequirements() {
        return linuxRequirements;
    }

    public void setLinuxRequirements(String linuxRequirements) {
        this.linuxRequirements = linuxRequirements;
    }

    public String getAllGameInformation() {
        return allGameInformation;
    }

    public void setAllGameInformation(String allGameInformation) {
        this.allGameInformation = allGameInformation;
    }
}