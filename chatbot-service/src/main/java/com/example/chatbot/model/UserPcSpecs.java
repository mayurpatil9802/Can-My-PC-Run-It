package com.example.chatbot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_pc_specs")
@Getter
@Setter
@NoArgsConstructor
public class UserPcSpecs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cpu_name")
    private String cpuName;

    @Min(1)
    @Column(name = "cpu_score")
    private Integer cpuScore;

    @Column(name = "gpu_name")
    private String gpuName;

    @Min(1)
    @Column(name = "gpu_score")
    private Integer gpuScore;

    @Min(1)
    @Column(name = "ram_gb")
    private Integer ramGb;

    @Min(1)
    @Column(name = "storage_gb")
    private Integer storageGb;
}
