package com.example.chatbot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "games_requirements")
public class GameRequirements {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_name", nullable = false, unique = true)
    private String gameName;

    @Column(name = "min_cpu_name", nullable = false)
    private String minimumCpuName;

    @Column(name = "min_cpu_score", nullable = false)
    private Integer minimumCpuScore;

    @Column(name = "rec_cpu_name")
    private String recommendedCpuName;

    @Column(name = "rec_cpu_score")
    private Integer recommendedCpuScore;

    @Column(name = "min_gpu_name", nullable = false)
    private String minimumGpuName;

    @Column(name = "min_gpu_score", nullable = false)
    private Integer minimumGpuScore;

    @Column(name = "rec_gpu_name")
    private String recommendedGpuName;

    @Column(name = "rec_gpu_score")
    private Integer recommendedGpuScore;

    @Column(name = "min_ram_gb", nullable = false)
    private Integer minimumRamGb;

    @Column(name = "rec_ram_gb")
    private Integer recommendedRamGb;

    @Column(name = "min_storage_gb", nullable = false)
    private Integer minimumStorageGb;

    @Column(name = "rec_storage_gb")
    private Integer recommendedStorageGb;

    public GameRequirements() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public String getMinimumCpuName() {
        return minimumCpuName;
    }

    public void setMinimumCpuName(String minimumCpuName) {
        this.minimumCpuName = minimumCpuName;
    }

    public Integer getMinimumCpuScore() {
        return minimumCpuScore;
    }

    public void setMinimumCpuScore(Integer minimumCpuScore) {
        this.minimumCpuScore = minimumCpuScore;
    }

    public String getRecommendedCpuName() {
        return recommendedCpuName;
    }

    public void setRecommendedCpuName(String recommendedCpuName) {
        this.recommendedCpuName = recommendedCpuName;
    }

    public Integer getRecommendedCpuScore() {
        return recommendedCpuScore;
    }

    public void setRecommendedCpuScore(Integer recommendedCpuScore) {
        this.recommendedCpuScore = recommendedCpuScore;
    }

    public String getMinimumGpuName() {
        return minimumGpuName;
    }

    public void setMinimumGpuName(String minimumGpuName) {
        this.minimumGpuName = minimumGpuName;
    }

    public Integer getMinimumGpuScore() {
        return minimumGpuScore;
    }

    public void setMinimumGpuScore(Integer minimumGpuScore) {
        this.minimumGpuScore = minimumGpuScore;
    }

    public String getRecommendedGpuName() {
        return recommendedGpuName;
    }

    public void setRecommendedGpuName(String recommendedGpuName) {
        this.recommendedGpuName = recommendedGpuName;
    }

    public Integer getRecommendedGpuScore() {
        return recommendedGpuScore;
    }

    public void setRecommendedGpuScore(Integer recommendedGpuScore) {
        this.recommendedGpuScore = recommendedGpuScore;
    }

    public Integer getMinimumRamGb() {
        return minimumRamGb;
    }

    public void setMinimumRamGb(Integer minimumRamGb) {
        this.minimumRamGb = minimumRamGb;
    }

    public Integer getRecommendedRamGb() {
        return recommendedRamGb;
    }

    public void setRecommendedRamGb(Integer recommendedRamGb) {
        this.recommendedRamGb = recommendedRamGb;
    }

    public Integer getMinimumStorageGb() {
        return minimumStorageGb;
    }

    public void setMinimumStorageGb(Integer minimumStorageGb) {
        this.minimumStorageGb = minimumStorageGb;
    }

    public Integer getRecommendedStorageGb() {
        return recommendedStorageGb;
    }

    public void setRecommendedStorageGb(Integer recommendedStorageGb) {
        this.recommendedStorageGb = recommendedStorageGb;
    }
}
