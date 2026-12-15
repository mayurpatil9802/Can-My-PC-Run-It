CREATE TABLE IF NOT EXISTS hardware_benchmarks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    hardware_type VARCHAR(8) NOT NULL,
    hardware_name VARCHAR(255) NOT NULL,
    performance_score INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_hardware_type_name UNIQUE (hardware_type, hardware_name),
    INDEX idx_hardware_lookup (hardware_type, hardware_name)
);

CREATE TABLE IF NOT EXISTS games_requirements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    game_name VARCHAR(255) NOT NULL,
    min_cpu_name VARCHAR(255) NOT NULL,
    min_cpu_score INT NOT NULL,
    rec_cpu_name VARCHAR(255),
    rec_cpu_score INT,
    min_gpu_name VARCHAR(255) NOT NULL,
    min_gpu_score INT NOT NULL,
    rec_gpu_name VARCHAR(255),
    rec_gpu_score INT,
    min_ram_gb INT NOT NULL,
    rec_ram_gb INT,
    min_storage_gb INT NOT NULL,
    rec_storage_gb INT,
    PRIMARY KEY (id),
    CONSTRAINT uk_game_requirements_name UNIQUE (game_name),
    INDEX idx_game_requirements_name (game_name)
);

CREATE TABLE IF NOT EXISTS user_pc_specs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cpu_name VARCHAR(255),
    cpu_score INT,
    gpu_name VARCHAR(255),
    gpu_score INT,
    ram_gb INT,
    storage_gb INT,
    PRIMARY KEY (id)
);
