<<<<<<< HEAD
# ⚖️ Hệ Thống Chấm Điểm Lập Trình Tích Hợp AI (AI-Powered Judge System)

Một hệ thống tự động chấm điểm mã nguồn theo chuẩn các kỳ thi lập trình (ICPC/IOI), được nâng cấp vượt trội nhờ sự hỗ trợ của Trí tuệ Nhân tạo (Gemini / OpenRouter). Dự án cung cấp môi trường chấm điểm an toàn, hỗ trợ nhiều ngôn ngữ và cung cấp các công cụ mạnh mẽ dành cho cả giáo viên (người ra đề) lẫn sinh viên (người thi).

## 🌟 Các tính năng nổi bật
* **Đa ngôn ngữ & Cấu hình bộ nhớ:** Hỗ trợ chấm điểm code viết bằng **C++ (c++17)**, **Java (JDK 17)**, và **Python 3**. Mỗi bài toán đều có thể cấu hình chi tiết Giới hạn thời gian (Time Limit) và Giới hạn bộ nhớ (Memory Limit).
* **Môi trường cách ly (Sandboxing):** Hệ thống có khả năng chạy mã nguồn trực tiếp trên máy host (sử dụng `ulimit` để quản lý tài nguyên) hoặc chạy hoàn toàn độc lập và an toàn trong **Docker Containers** nhằm chống lại các mã độc hoặc tấn công phá hoại.
* **Tích hợp AI Đa phương thức (Multimodal AI):**
  * Hỗ trợ API từ cả Google Gemini và OpenRouter.
  * Tự động sinh bộ Testcases (Edge Cases) từ mô tả văn bản hoặc thậm chí từ **hình ảnh đề bài**.
  * Hỗ trợ tự động tạo mã Custom Checker từ yêu cầu đề bài.
  * Phân tích và giải thích cặn kẽ các lỗi sai trong mã nguồn (Compile Error, Logic Error) để sinh viên cải thiện.
* **Hệ thống chấm điểm linh hoạt (Judge Pipeline):**
  * Chấm bài chuẩn xác (Standard Judge) hoặc dùng **Custom Checker** do người ra đề định nghĩa (cho các bài toán nhiều đáp án đúng).
  * Hỗ trợ **Validator** để kiểm chứng tính hợp lệ của dữ liệu đầu vào.
* **Công cụ Kiểm thử cường độ cao (Stress Test):** Sinh testcase ngẫu nhiên liên tục và so khớp giữa code "chuẩn" và code đang thử nghiệm để bắt các lỗi ẩn (corner cases).

## 🛠 Công nghệ sử dụng
* **Ngôn ngữ & Giao diện:** Java, JavaFX (Phát triển giao diện Desktop app chuyên nghiệp).
* **Quản lý dự án:** Maven.
* **Cơ sở dữ liệu:** Hệ quản trị MySQL / SQL Server, sử dụng DAO pattern để truy xuất dữ liệu.
* **Đóng gói & An toàn:** Docker.
* **API Trí tuệ Nhân tạo:** Gemini API (Google), OpenRouter.

## ⚙️ Yêu cầu cài đặt
* Java JDK 17 (hoặc mới hơn).
* Apache Maven.
* Hệ quản trị Cơ sở dữ liệu (MySQL / SQL Server).
* *(Tùy chọn nhưng khuyến khích)* **Docker Desktop** (Nếu muốn sử dụng tính năng Sandboxing để chấm bài).

## 🚀 Cách thiết lập ban đầu

1. **Clone dự án về máy:**
   ```bash
   git clone https://github.com/ductuan0701/Judge_Java.git
   ```

2. **Cấu hình hệ thống:** Tạo một file tên là `config.properties` trong thư mục `src/main/resources/` với các thông tin cấu hình quan trọng sau:
   ```properties
   # --- CẤU HÌNH AI (Chọn 1 trong 2: OpenRouter hoặc Gemini) ---
   gemini.api.key=ĐIỀN_API_KEY_CỦA_BẠN_VÀO_ĐÂY
   gemini.model=gemini-1.5-flash-latest
   
   openrouter.api.key=ĐIỀN_API_KEY_OPENROUTER_VÀO_ĐÂY
   openrouter.model=gpt-4o-mini
   
   # --- CẤU HÌNH JUDGE ENGINE ---
   # Bật true nếu máy đã cài sẵn Docker và muốn code chạy trong container.
   # Để false, code sẽ chạy trực tiếp trên máy tính.
   judge.use_docker_sandbox=false
   ```

3. **Cấu hình Cơ sở dữ liệu:** 
   - Đảm bảo Database server đã khởi động.
   - Kiểm tra chuỗi kết nối và thông tin đăng nhập trong file `src/main/java/com/judge/database/Database.java`.

## 💻 Cách chạy ứng dụng
Mở Terminal tại thư mục dự án và thực thi lệnh sau:
=======
# 🏆 AI Online Judge System (ICPC/IOI)

> Hệ thống chấm bài tự động tích hợp AI dành cho các kỳ thi lập trình Competitive Programming.

---

## 📋 Giới thiệu tổng quan

**AI Online Judge System** là ứng dụng Desktop được xây dựng bằng **JavaFX**, cho phép:

- ✅ **Quản lý bài tập** (Problems) với đề bài, giới hạn thời gian/bộ nhớ, ảnh minh họa
- ✅ **Viết Custom Checker & Validator** bằng C++ hoặc Python — hoặc để **AI tự động sinh**
- ✅ **Quản lý Testcases** — tạo thủ công hoặc dùng **AI sinh hàng loạt** (lên đến 50 test/lần)
- ✅ **Chấm điểm code** (C++, Java, Python) với kết quả AC/WA/TLE/RE/CE/MLE
- ✅ **Stress Test** — so sánh code thí sinh với code chuẩn trên hàng trăm/nghìn test ngẫu nhiên

### Kiến trúc hệ thống

```
┌─────────────┐     ┌──────────────┐     ┌─────────────────┐
│  JavaFX UI  │────▶│ MainController│────▶│   JudgeEngine   │
│  (FXML)     │     │  (Logic)     │     │ (Compile & Run) │
└─────────────┘     └──────┬───────┘     └─────────────────┘
                           │
                    ┌──────┴───────┐
                    │   AiService  │──── Google Gemini API
                    └──────┬───────┘     (hoặc OpenRouter)
                           │
                    ┌──────┴───────┐
                    │  MySQL (DAO) │──── HikariCP Pool
                    └──────────────┘
```

---

## 💻 Yêu cầu hệ thống

### Bắt buộc

| Thành phần   | Phiên bản tối thiểu | Ghi chú                           |
|--------------|---------------------|-----------------------------------|
| **Java JDK** | 17+                 | Khuyến nghị JDK 21                |
| **Maven**    | 3.8+                | Quản lý dependencies              |
| **MySQL**    | 8.0+                | Lưu trữ dữ liệu                  |
| **g++**      | 11+                 | Biên dịch C++ (cần cài sẵn)       |
| **Python 3** | 3.8+                | Chạy Python solutions & Generator |

### Tùy chọn

| Thành phần | Mục đích                                     |
|------------|----------------------------------------------|
| **javac**  | Biên dịch Java solutions (thường đi kèm JDK) |

### Kiểm tra nhanh

```bash
java -version        # Java 17+
mvn -version         # Maven 3.8+
mysql --version      # MySQL 8.0+
g++ --version        # g++ compiler
python3 --version    # Python 3.8+
```

---

## 🔧 Cài đặt và cấu hình

### Bước 1: Clone dự án

```bash
git clone https://github.com/ductuan0701/Judge_Java.git
cd Judge_Java
```

### Bước 2: Tạo cơ sở dữ liệu MySQL

Đăng nhập MySQL và chạy:

```sql
-- Tạo database
CREATE DATABASE IF NOT EXISTS judge_db2
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- Tạo user riêng (khuyến nghị)
CREATE USER IF NOT EXISTS 'judge_user'@'localhost' IDENTIFIED BY 'JudgePass2026!';
GRANT ALL PRIVILEGES ON judge_db2.* TO 'judge_user'@'localhost';
FLUSH PRIVILEGES;
```

Sau đó chạy file schema có sẵn trong dự án:

```bash
mysql -u judge_user -p judge_db2 < src/main/resources/database/schema.sql
```

Hoặc copy nội dung file `schema.sql` vào MySQL Workbench để chạy. File này sẽ tạo 4 bảng:

| Bảng             | Mô tả                                                    |
|------------------|----------------------------------------------------------|
| `Problems`       | Danh sách bài tập (đề bài, giới hạn, checker, validator) |
| `Testcases`      | Dữ liệu test cho từng bài (input/output)                 |
| `ModelSolutions` | Các bài giải mẫu (code chuẩn, code sai, code chậm…)     |
| `SolutionResults`| Kết quả chấm từng test của từng solution                 |

### Bước 3: Cấu hình file `config.properties`

Mở file `src/main/resources/config.properties` và chỉnh sửa:

```properties
# === AI API ===
# Gemini API Key (lấy tại https://aistudio.google.com/apikey)
gemini.api.key=YOUR_GEMINI_API_KEY_HERE
gemini.model=gemini-2.0-flash
gemini.alternative.models=gemini-2.5-flash,gemini-flash-latest

# OpenRouter (tuỳ chọn - fallback khi Gemini lỗi)
openrouter.api.key=YOUR_OPENROUTER_API_KEY
openrouter.model=qwen/qwen-2.5-coder-32b-instruct:free

# === Database ===
db.url=jdbc:mysql://localhost:3306/judge_db2?useSSL=false&serverTimezone=UTC
db.user=judge_user
db.password=JudgePass2026!
```

> ⚠️ **Lưu ý bảo mật**: Không commit API key lên GitHub công khai.

### Bước 4: Cài đặt dependencies

```bash
mvn clean install -DskipTests
```

---

## 🚀 Khởi chạy ứng dụng

>>>>>>> origin/main
```bash
mvn clean javafx:run
```

<<<<<<< HEAD
## 📖 Sổ tay hướng dẫn
Để khám phá toàn bộ sức mạnh của dự án, từ cách ra đề, cấu hình checker đến phân tích code bằng AI, hãy xem chi tiết tại:
👉 **[Tài liệu Hướng dẫn sử dụng (USER GUIDE)](docs/USER_GUIDE.md)**
=======
Khi khởi chạy thành công, bạn sẽ thấy trong terminal:

```
✅ HikariCP initialized. URL=jdbc:mysql://localhost:3306/judge_db2...
✅ Using Gemini API (model=gemini-2.0-flash)
```

Cửa sổ ứng dụng sẽ hiện lên với 3 tab chính. Xem **[GUIDE.md](GUIDE.md)** để biết cách sử dụng chi tiết.

---

## 📁 Cấu trúc dự án

```
Judge_Java/
├── pom.xml                          # Maven config + dependencies
├── README.md                        # Hướng dẫn cài đặt (file này)
├── GUIDE.md                         # Hướng dẫn sử dụng chi tiết
├── src/main/
│   ├── java/com/judge/
│   │   ├── MainApp.java             # Entry point (JavaFX Application)
│   │   ├── controllers/
│   │   │   └── MainController.java  # Xử lý logic giao diện
│   │   ├── models/
│   │   │   ├── Problem.java         # Model bài tập
│   │   │   ├── Testcase.java        # Model testcase
│   │   │   ├── ModelSolution.java   # Model code mẫu
│   │   │   └── SolutionResult.java  # Model kết quả chấm
│   │   ├── dao/
│   │   │   ├── ProblemDAO.java      # CRUD cho Problems
│   │   │   ├── TestcaseDAO.java     # CRUD cho Testcases
│   │   │   └── ModelSolutionDAO.java# CRUD cho Solutions + Results
│   │   ├── database/
│   │   │   └── Database.java        # HikariCP Connection Pool
│   │   ├── services/
│   │   │   ├── AiService.java       # Gọi Gemini/OpenRouter API
│   │   │   └── JudgeEngine.java     # Biên dịch + chạy + chấm code
│   │   └── tools/
│   │       ├── PipelineTester.java   # Test pipeline tự động
│   │       └── StressTestRunner.java # Stress test engine
│   └── resources/
│       ├── config.properties         # API keys + DB config
│       ├── fxml/Main.fxml            # Giao diện JavaFX
│       ├── css/style.css             # Dark theme CSS
│       └── database/schema.sql       # SQL tạo bảng
├── temp_judge/                       # Thư mục tạm khi chạy code
└── target/                           # Build output (Maven)
```

### Dependencies chính

| Library                | Version  | Mục đích                       |
|------------------------|----------|--------------------------------|
| JavaFX Controls + FXML | 21.0.1   | Giao diện Desktop              |
| MySQL Connector/J      | 8.0.33   | Kết nối MySQL                  |
| HikariCP               | 5.1.0    | Connection Pool hiệu suất cao |
| org.json               | 20231013 | Parse JSON từ AI API           |
| SLF4J Simple           | 2.0.9    | Logging (yêu cầu bởi HikariCP)|

---

## 🔥 Xử lý sự cố

### ❌ "Không thể kết nối CSDL"

- Kiểm tra MySQL đang chạy: `mysql -u judge_user -p`
- Kiểm tra đúng tên database, user, password trong `config.properties`
- Kiểm tra MySQL port (mặc định 3306)

### ❌ "Lỗi: Chưa cấu hình API Key"

- Mở `config.properties`, điền API key vào `gemini.api.key`
- Lấy key miễn phí tại: https://aistudio.google.com/apikey

### ❌ "Rate Limit Exceeded (429)"

- Hệ thống tự động retry với exponential backoff (tối đa 5 lần)
- Tự động chuyển sang model dự phòng (gemini-2.5-flash → gemini-flash-latest)
- Nếu vẫn lỗi: đợi 1 phút rồi thử lại

### ❌ "Compile Error: Không tìm thấy g++"

- Cài đặt g++:
  - **macOS**: `xcode-select --install`
  - **Ubuntu**: `sudo apt install g++`
  - **Windows**: Cài MinGW và thêm vào PATH

### ❌ Ứng dụng không hiển thị thay đổi giao diện

- Đảm bảo chạy `mvn clean javafx:run` (có `clean` để xoá cache)
- Kiểm tra đang chạy đúng thư mục dự án

---

## 📞 Thông tin

- **Ngôn ngữ hỗ trợ chấm**: C++ (g++17), Java (JDK 17+), Python 3
- **AI Models**: Google Gemini (chính), OpenRouter (dự phòng)
- **Database**: MySQL 8.0+ với HikariCP connection pooling
- **Giao diện**: JavaFX 21 với Dark Theme

> 📝 *Phiên bản 1.0-SNAPSHOT — AI Online Judge System*
>>>>>>> origin/main
