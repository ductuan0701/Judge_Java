# 📚 Sổ tay Hướng dẫn sử dụng toàn diện - AI Judge System

Tài liệu này cung cấp hướng dẫn chuyên sâu để cấu hình, vận hành và khai thác toàn bộ sức mạnh của **Hệ Thống Chấm Điểm AI (Judge_Java)**. Đây là tài liệu hữu ích dành cho cả giáo viên (người quản lý hệ thống) và sinh viên.

---

## 👨‍🏫 Dành cho Admin / Giáo viên (Người ra đề)

### 1. Quản lý Đề bài (Problems)
Đây là nơi bạn xây dựng ngân hàng câu hỏi cho hệ thống.
* **Thông số cơ bản:** Thiết lập Tên bài, Giới hạn thời gian (Time Limit - tính bằng mili-giây) và Giới hạn bộ nhớ (Memory Limit - tính bằng MB). *Lưu ý: Hệ thống hỗ trợ xử lý việc giới hạn RAM rất chặt chẽ, đặc biệt khi bật Docker Sandbox.*
* **Nội dung Đề:** Hỗ trợ nhập liệu văn bản và **Đính kèm hình ảnh**. Bạn có thể chụp trực tiếp một phương trình, đồ thị hoặc đề bài từ sách để đưa lên.
* **Custom Checker:** Nếu bài toán có nhiều cách in ra đáp án (Ví dụ: In ra một cặp số bất kỳ có tổng bằng K), bạn cần viết một trình chấm tùy chỉnh (Custom Checker). Hệ thống hỗ trợ viết checker bằng C++ hoặc Python.
* **Validator:** Hỗ trợ nhập một đoạn code để tự động kiểm tra xem các testcase bạn định đưa vào có thoả mãn các giới hạn đề bài đưa ra không (đảm bảo đề không bị sai).

### 2. Sức mạnh của Trí tuệ Nhân tạo (Gemini / OpenRouter)
* **Sinh Testcase (Edge Cases) tự động:** Khi làm đề, điều khó nhất là nghĩ ra được các testcase đánh lừa sinh viên (VD: N=0, Mảng toàn số âm, Số cực lớn...). Với tính năng AI:
  * Bạn chỉ cần cung cấp mã nguồn chuẩn, hoặc để AI đọc trực tiếp **Mô tả/Hình ảnh đề bài**.
  * AI sẽ phân tích thuật toán và tự động trả về một bộ Testcase độ khó cao để thử thách sinh viên.
* **Sinh Custom Checker tự động:** AI có thể phân tích yêu cầu bài toán để tự động viết ra mã C++ hoặc Python làm Custom Checker, giúp bạn tiết kiệm đáng kể thời gian ra đề.
* **Xử lý linh hoạt:** Hệ thống AI tự động phát hiện API lỗi, quá tải (Rate limit) và có cơ chế fallback (chuyển đổi qua lại giữa các mô hình như `gemini-1.5-flash`, `gpt-4o-mini`) để luôn đảm bảo luồng công việc không bị gián đoạn.

---

## 👨‍🎓 Dành cho Sinh viên / Người nộp bài

### 1. Nộp bài (Submit)
* Hệ thống hỗ trợ nộp bài bằng **C++17**, **Java**, và **Python 3**.
* Chú ý với Java: Hệ thống sẽ tự động trích xuất tên class `public` trong source code của bạn để biên dịch và chạy mà không bắt buộc bạn phải đặt tên file cố định.

### 2. Đọc và hiểu các kết quả chấm (Verdicts)
* ✅ **AC (Accepted):** Code chạy đúng hoàn toàn và vượt qua tất cả testcase.
* ❌ **WA (Wrong Answer):** Code ra kết quả không khớp với đáp án đúng. Hệ thống sẽ hiển thị một phần Output của bạn so với Output kỳ vọng để bạn debug.
* ⏱️ **TLE (Time Limit Exceeded):** Code chạy quá thời gian quy định (thường là do sử dụng thuật toán độ phức tạp quá cao, bị lặp vô hạn).
* 💾 **MLE (Memory Limit Exceeded):** Cấu trúc dữ liệu của bạn chiếm quá nhiều bộ nhớ (ví dụ mảng quá lớn, hoặc đệ quy quá sâu gây tràn stack).
* 💥 **RE (Runtime Error):** Code gặp lỗi trong lúc chạy (chia cho 0, truy cập ngoài mảng, v.v.).
* 🛠️ **CE (Compile Error):** Code bị lỗi cú pháp không thể biên dịch.

### 3. Hỏi AI về lỗi Code (AI Explain)
Khi bạn gặp các lỗi CE, WA, RE hoặc TLE mà không hiểu lý do vì sao, hãy bấm nút hỗ trợ từ AI. AI sẽ phân tích cả đề bài lẫn đoạn code bị lỗi của bạn để chỉ ra cụ thể dòng code sai logic và đưa ra gợi ý tối ưu.

---

## 🚀 Các Công cụ Nâng cao (Dành cho Chuyên gia)

### 1. Công cụ Stress Test (Pipeline Tester & Stress Test Runner)
Một tính năng chuẩn ICPC dùng để tìm lỗi ẩn khi bạn biết thuật toán của mình sai ở đâu đó nhưng nộp lên máy chủ cứ bị WA.
* **Cách thực hiện:**
  1. Viết mã **Sinh Test (Generator):** In ra một input ngẫu nhiên theo định dạng bài toán.
  2. Viết mã **Code Trâu (Reference Solution):** Code chậm (VD: $O(N^3)$) nhưng đảm bảo 100% đúng.
  3. Đưa **Code cần tối ưu (Optimized Solution):** Code nhanh (VD: $O(N \log N)$) nhưng đang bị sai.
* **Chạy:** Hệ thống sẽ chạy lặp đi lặp lại chu trình này (sinh test $\rightarrow$ chạy code trâu $\rightarrow$ chạy code tối ưu $\rightarrow$ so sánh) cho đến khi tìm thấy 1 input mà kết quả 2 bên khác nhau. Bạn sẽ lấy input này để sửa code của mình!

### 2. Chế độ Sandboxing với Docker
* Nếu hệ thống được cấu hình `judge.use_docker_sandbox=true`, mỗi đoạn code bạn nộp sẽ được đặt trong một Docker container siêu nhẹ (`gcc:latest`, `python:3.9-slim`, `openjdk:17-slim`).
* Điều này giúp hệ thống an toàn 100% trước bất kỳ mã lệnh nào cố tình phá hoại máy chủ (xóa file, chạy bom thư mục, v.v.) và đảm bảo tính công bằng cao nhất khi giới hạn Memory Limit.
* Nếu không sử dụng Docker, hệ thống vẫn dùng hệ thống lệnh bash (`ulimit -v`) trên Linux để cố gắng giới hạn RAM.

---
*Chúc các bạn rèn luyện thuật toán hiệu quả với nền tảng Judge_Java!*
