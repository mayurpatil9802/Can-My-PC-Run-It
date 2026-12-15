package com.example.chatbot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "hardware_benchmarks",
        uniqueConstraints = @UniqueConstraint(name = "uk_hardware_type_name", columnNames = {"hardware_type", "hardware_name"}))
@Getter
@Setter
public class HardwareBenchmark {

    public enum HardwareType {
        CPU, GPU
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "hardware_type", nullable = false, length = 8)
    private HardwareType hardwareType;

    @Column(name = "hardware_name", nullable = false, length = 255)
    private String hardwareName;

    @Column(name = "performance_score", nullable = false)
    private Integer performanceScore;

    protected HardwareBenchmark() {
    }
}
