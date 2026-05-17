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
```bash
mvn clean javafx:run
```

## 📖 Sổ tay hướng dẫn
Để khám phá toàn bộ sức mạnh của dự án, từ cách ra đề, cấu hình checker đến phân tích code bằng AI, hãy xem chi tiết tại:
👉 **[Tài liệu Hướng dẫn sử dụng (USER GUIDE)](docs/USER_GUIDE.md)**
