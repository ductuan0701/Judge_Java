-- DỮ LIỆU MẪU CHO HỆ THỐNG AI ONLINE JUDGE
-- Vui lòng chạy file schema.sql trước khi chạy file này!

USE judge_db;

-- Xoá dữ liệu cũ (nếu có) để tránh trùng lặp
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE SolutionResults;
TRUNCATE TABLE ModelSolutions;
TRUNCATE TABLE Testcases;
TRUNCATE TABLE Problems;
SET FOREIGN_KEY_CHECKS = 1;

-- ==========================================
-- 1. THÊM BÀI TẬP (PROBLEMS)
-- ==========================================
INSERT INTO Problems (id, title, content_text, image_url, time_limit, memory_limit, checker_code, checker_language) VALUES
(1, 'Tính tổng 2 số A và B', 'Cho hai số nguyên dương A và B (A, B <= 10^9). Hãy in ra tổng của hai số đó.\nInput: 1 dòng chứa 2 số A và B.\nOutput: Tổng A + B.', 'https://example.com/img1.png', 1000, 256, '', ''),
(2, 'Kiểm tra số nguyên tố', 'Cho một số nguyên dương N (N <= 10^12). Hãy kiểm tra xem N có phải là số nguyên tố hay không. In ra YES nếu đúng, ngược lại in ra NO.', '', 2000, 256, '', ''),
(3, 'Đường đi ngắn nhất trong mê cung', 'Cho một ma trận N x M đại diện cho mê cung. Số 0 là đường đi, số 1 là tường. Tìm đường đi ngắn nhất từ góc (0,0) đến (N-1, M-1).', '', 1500, 512, 'import sys\n\ntry:\n    with open(sys.argv[2], "r") as f_user, open(sys.argv[3], "r") as f_exp:\n        user_ans = f_user.read().strip()\n        exp_ans = f_exp.read().strip()\n        if user_ans == exp_ans:\n            sys.exit(0)\n        else:\n            sys.exit(1)\nexcept Exception:\n    sys.exit(1)', 'Python');

-- ==========================================
-- 2. THÊM TESTCASES
-- ==========================================
-- Testcase cho bài 1 (A + B)
INSERT INTO Testcases (problem_id, input_data, expected_output, is_hidden, is_ai_generated, ai_explanation) VALUES
(1, '5 10\n', '15\n', FALSE, FALSE, ''),
(1, '1000000000 1000000000\n', '2000000000\n', TRUE, TRUE, 'AI: Testcase bắt lỗi tràn số kiểu int ở một số ngôn ngữ 16-bit, yêu cầu kiểu dữ liệu 32-bit trở lên.'),
(1, '0 0\n', '0\n', TRUE, TRUE, 'AI: Testcase biên (Edge case) với giá trị bằng 0.');

-- Testcase cho bài 2 (Số nguyên tố)
INSERT INTO Testcases (problem_id, input_data, expected_output, is_hidden, is_ai_generated, ai_explanation) VALUES
(2, '7\n', 'YES\n', FALSE, FALSE, ''),
(2, '1\n', 'NO\n', FALSE, TRUE, 'AI: Số 1 không phải là số nguyên tố, thường bị code trâu bỏ qua.'),
(2, '999999999989\n', 'YES\n', TRUE, TRUE, 'AI: Số nguyên tố lớn để kiểm tra thuật toán tối ưu (Time Limit).');

-- ==========================================
-- 3. THÊM CODE MẪU ĐỂ ĐÁNH GIÁ (MODEL SOLUTIONS)
-- ==========================================
-- Giải pháp cho bài 1 (A + B)
INSERT INTO ModelSolutions (id, problem_id, source_code, language, expected_verdict, actual_verdict, is_ai_generated, execution_time) VALUES
(1, 1, '#include <iostream>\nusing namespace std;\nint main() {\n    long long a, b;\n    cin >> a >> b;\n    cout << a + b;\n    return 0;\n}', 'C++', 'AC', 'Pending', FALSE, 0),
(2, 1, 'a, b = map(int, input().split())\nprint(a - b) # Cố tình in ra hiệu thay vì tổng', 'Python', 'WA', 'Pending', FALSE, 0);

-- Giải pháp cho bài 2 (Số nguyên tố)
INSERT INTO ModelSolutions (id, problem_id, source_code, language, expected_verdict, actual_verdict, is_ai_generated, execution_time) VALUES
(3, 2, '# Code chuẩn O(sqrt(N))\n...', 'C++', 'AC', 'Pending', FALSE, 0),
(4, 2, '# Code chạy vòng lặp từ 1 đến N (sẽ bị TLE với số lớn)\n...', 'Python', 'TLE', 'Pending', FALSE, 0);

-- ==========================================
-- 4. THÊM KẾT QUẢ CHẤM MẪU (SOLUTION RESULTS)
-- ==========================================
-- Giả lập việc Hệ thống đã chấm Code 1 (C++) qua 3 testcase của bài 1
INSERT INTO SolutionResults (solution_id, testcase_id, status, execution_time, memory_used, error_message) VALUES
(1, 1, 'AC', 12, 1024, ''),
(1, 2, 'AC', 15, 1024, ''),
(1, 3, 'AC', 11, 1024, '');
UPDATE ModelSolutions SET actual_verdict = 'AC', execution_time = 38 WHERE id = 1;

-- Giả lập Code 2 (Python cố tình sai)
INSERT INTO SolutionResults (solution_id, testcase_id, status, execution_time, memory_used, error_message) VALUES
(2, 1, 'WA', 25, 4096, 'Output differs: expected 15, got -5'),
(2, 2, 'WA', 26, 4096, 'Output differs: expected 2000000000, got 0'),
(2, 3, 'AC', 24, 4096, ''); -- Vô tình đúng vì 0 - 0 = 0
UPDATE ModelSolutions SET actual_verdict = 'WA', execution_time = 75 WHERE id = 2;
