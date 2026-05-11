-- 1. Bảng Problems (Đề bài)
CREATE TABLE IF NOT EXISTS Problems (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255),
    content_text TEXT,
    image_url VARCHAR(500),         -- Lưu đường dẫn ảnh đề bài nếu có
    image_data LONGBLOB,            -- Lưu ảnh đề bài dạng byte[] (binary)
    time_limit INT,                 -- Tính bằng milliseconds
    memory_limit INT,               -- Dung lượng RAM giới hạn (KB/MB)
    checker_code TEXT,              -- Lưu code checker (C++ hoặc Python) nếu bài toán yêu cầu
    checker_language VARCHAR(50),   -- Ngôn ngữ của checker
    validator_code TEXT,            -- ICPC/IOI: Code kiểm tra input có hợp lệ không
    validator_language VARCHAR(50)  -- Ngôn ngữ của validator
);

-- 2. Bảng Testcases (Dữ liệu kiểm thử)
CREATE TABLE IF NOT EXISTS Testcases (
    id INT PRIMARY KEY AUTO_INCREMENT,
    problem_id INT,
    input_data TEXT,
    expected_output TEXT,
    is_hidden BOOLEAN,
    is_ai_generated BOOLEAN DEFAULT FALSE, -- Đánh dấu testcase này do AI sinh ra
    ai_explanation TEXT,                   -- Lưu lại lý do AI sinh ra testcase này
    FOREIGN KEY (problem_id) REFERENCES Problems(id) ON DELETE CASCADE
);

-- 3. Bảng ModelSolutions (Đổi tên từ Submissions cho đúng ngữ cảnh bài toán)
CREATE TABLE IF NOT EXISTS ModelSolutions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    problem_id INT,
    source_code TEXT,
    language VARCHAR(50),           -- C++, Java, Python... bắt buộc phải có để build
    expected_verdict VARCHAR(10),   -- Kết quả MONG MUỐN (AC, WA, TLE) để test độ mạnh của testcase
    actual_verdict VARCHAR(10),     -- Kết quả THỰC TẾ sau khi chạy qua bộ testcases
    is_ai_generated BOOLEAN DEFAULT FALSE, -- Đánh dấu code này do AI sinh ra
    execution_time INT,             
    FOREIGN KEY (problem_id) REFERENCES Problems(id) ON DELETE CASCADE
);

-- 4. Bảng SolutionResults (Bảng chấm bài chi tiết cho từng ModelSolution)
CREATE TABLE IF NOT EXISTS SolutionResults (
    id INT PRIMARY KEY AUTO_INCREMENT,
    solution_id INT,
    testcase_id INT,
    status VARCHAR(10),             -- AC, WA, TLE, RE... cho testcase cụ thể này
    execution_time INT,             
    memory_used INT,                
    error_message TEXT,             -- Lưu log lỗi (Compile error, Runtime error) để tiện debug
    FOREIGN KEY (solution_id) REFERENCES ModelSolutions(id) ON DELETE CASCADE,
    FOREIGN KEY (testcase_id) REFERENCES Testcases(id) ON DELETE CASCADE
);
