# 📖 Hướng Dẫn Sử Dụng AI Online Judge - Swing UI

## Cài Đặt & Chạy

### Yêu Cầu:
- Java 17+
- Maven 3.6+
- MySQL Database (với schema đã được tạo)

### Chạy Ứng Dụng:
```bash
cd /Users/ductuan/Documents/Judge
mvn clean compile exec:java
```

Hoặc build thành JAR và chạy:
```bash
mvn clean package
java -jar target/ai-online-judge-1.0-SNAPSHOT.jar
```

---

## 🎨 Giao Diện Người Dùng

### Tab 1: **Problems** 📋
- **Danh sách các bài toán** trong hệ thống
- **Hiển thị thông tin:**
  - ID bài toán
  - Tên bài toán
  - Giới hạn thời gian (ms)
  - Giới hạn bộ nhớ (MB)
- **Chức năng:**
  - Kích đôi lần để xem chi tiết bài toán
  - Click "Refresh" để tải lại danh sách
  - Click "Solve Selected" để chuyển sang tab Solve

### Tab 2: **Solve Problem** 💻
- **Soạn thảo mã nguồn** giải bài toán
- **Tính năng:**
  - Chọn bài toán từ dropdown
  - Chọn ngôn ngữ lập trình (C++, Java, Python)
  - Soạn thảo code trong trình soạn thảo
  - Click "Submit" để gửi giải pháp
  - Click "Clear Code" để xóa code hiện tại

- **Kết quả:**
  - Hiển thị kết quả judge cho mỗi testcase
  - Số lượng testcase passed/failed
  - Thời gian thực thi

### Tab 3: **Generate Testcase** 🤖
- **Tạo testcase bằng AI Gemini**
- **Cách sử dụng:**
  1. Chọn bài toán
  2. Chỉnh sửa prompt (hoặc để mặc định)
  3. Click "Generate with AI"
  4. AI sẽ tạo ra các edge case khó
  5. Click "Save to Database" hoặc "Copy to Clipboard"

---

## 🔧 Cấu Hình

### Gemini API Setup:
Tạo file `src/main/resources/config.properties`:
```properties
gemini.api.key=YOUR_API_KEY_HERE
gemini.model=gemini-flash-latest
judge.use_docker_sandbox=false
```

### Database Configuration:
Đảm bảo MySQL đang chạy và database đã được khởi tạo:
```bash
mysql -u root -p < src/main/resources/database/schema.sql
mysql -u root -p < src/main/resources/database/mock_data.sql
```

---

## 📊 Kiến Trúc

```
com.judge/
├── MainApp.java           (Điểm vào - Swing)
├── ui/
│   ├── MainFrame.java        (Jframe chính)
│   ├── ProblemListPanel.java  (Tab danh sách bài)
│   ├── SolvePanel.java        (Tab giải bài)
│   └── GenerateTestcasePanel.java (Tab AI generate)
├── services/
│   ├── AiService.java     (Gọi Gemini API)
│   └── JudgeEngine.java   (Chạy code & judge)
├── dao/                   (Tương tác database)
├── models/                (Entity classes)
└── database/              (Schema & mock data)
```

---

## ⚡ Tính Năng Chính

✅ **Quản lý bài toán** - Browse toàn bộ bài toán trong hệ thống
✅ **Soạn thảo code** - Support C++, Java, Python
✅ **Judge tự động** - Chạy code với các testcase và so sánh output
✅ **AI Testcase Generation** - Dùng Gemini để tạo edge case
✅ **Giao diện Swing hiện đại** - FlatLaf theme
✅ **Hoạt động đa luồng** - Không bị freeze khi xử lý nặng

---

## 🐛 Troubleshooting

### Lỗi: "Không thể kết nối database"
- Kiểm tra MySQL đang chạy: `mysql -u root -p`
- Kiểm tra connection string trong Database.java

### Lỗi: "API Key không hợp lệ"
- Cập nhật config.properties với Gemini API key đúng
- Hoặc set env variable: `export GEMINI_API_KEY=xxx`

### Lỗi: Compile không thành công
```bash
mvn clean compile -X  # Verbose mode
```

---

## 📝 Ghi Chú

- Ứng dụng sử dụng **FlatLaf** cho giao diện Swing hiện đại
- Tất cả các thao tác nặng chạy trên background thread
- JDBC + HikariCP cho connection pooling hiệu quả
- SLF4J logging cho debug

---

**Phiên bản:** 1.0
**Cập nhật:** 8/5/2026
**Language:** Vietnamese
