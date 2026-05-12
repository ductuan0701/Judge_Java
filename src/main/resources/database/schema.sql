-- 1. Tạo bảng CHA trước (Không tham chiếu ai cả)
CREATE TABLE IF NOT EXISTS Problems (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content_text TEXT,
    image_url VARCHAR(500),
    image_data LONGBLOB,
    time_limit INT DEFAULT 1000,
    memory_limit INT DEFAULT 256,
    checker_code TEXT,
    checker_language VARCHAR(50),
    validator_code TEXT,
    validator_language VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at DATETIME DEFAULT NULL,
    INDEX (deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Tạo bảng CON của Problems
CREATE TABLE IF NOT EXISTS Testcases (
    id INT AUTO_INCREMENT PRIMARY KEY,
    problem_id INT NOT NULL,
    input_data LONGTEXT,
    expected_output LONGTEXT,
    is_hidden BOOLEAN DEFAULT FALSE,
    is_ai_generated BOOLEAN DEFAULT FALSE,
    ai_explanation TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at DATETIME DEFAULT NULL,
    CONSTRAINT fk_testcase_problem FOREIGN KEY (problem_id) REFERENCES Problems(id) ON DELETE CASCADE,
    INDEX (deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Tạo bảng CON của Problems (Bảng này phải có trước SolutionResults)
CREATE TABLE IF NOT EXISTS ModelSolutions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    problem_id INT NOT NULL,
    source_code LONGTEXT NOT NULL,
    language VARCHAR(50) NOT NULL,
    expected_verdict VARCHAR(10),
    actual_verdict VARCHAR(10),
    is_ai_generated BOOLEAN DEFAULT FALSE,
    execution_time INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at DATETIME DEFAULT NULL,
    CONSTRAINT fk_solution_problem FOREIGN KEY (problem_id) REFERENCES Problems(id) ON DELETE CASCADE,
    INDEX (deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Cuối cùng mới tạo bảng CHÁU (Tham chiếu tới cả Testcases và ModelSolutions)
CREATE TABLE IF NOT EXISTS SolutionResults (
    id INT AUTO_INCREMENT PRIMARY KEY,
    solution_id INT NOT NULL,
    testcase_id INT NOT NULL,
    status VARCHAR(10),
    execution_time INT,
    memory_used INT,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_result_solution FOREIGN KEY (solution_id) REFERENCES ModelSolutions(id) ON DELETE CASCADE,
    CONSTRAINT fk_result_testcase FOREIGN KEY (testcase_id) REFERENCES Testcases(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;