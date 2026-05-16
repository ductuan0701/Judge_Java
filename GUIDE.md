# 📖 GUIDE — Hướng dẫn sử dụng AI Online Judge System

> Tài liệu này hướng dẫn chi tiết cách sử dụng từng chức năng của ứng dụng.
> Xem **[README.md](README.md)** để biết cách cài đặt và cấu hình.

---

## 📋 Mục lục

1. [Tổng quan giao diện](#1-tổng-quan-giao-diện)
2. [Tab 1 — Quản lý Bài Tập](#2-tab-1--quản-lý-bài-tập-problems)
3. [Tab 2 — Quản lý Testcases](#3-tab-2--quản-lý-testcases-icpc-pipeline)
4. [Tab 3 — Chấm Điểm Code](#4-tab-3--chấm-điểm-code-icpc-engine)
5. [Pipeline làm việc hoàn chỉnh](#5-pipeline-làm-việc-hoàn-chỉnh)
6. [Giải thích các Verdict](#6-giải-thích-các-verdict)

---

## 1. Tổng quan giao diện

Ứng dụng có **3 tab chính** trên thanh điều hướng:

| Tab | Tên                                   | Chức năng                                     |
|-----|---------------------------------------|-----------------------------------------------|
| 1   | **Quản lý Bài Tập (Problems)**        | Tạo/sửa/xóa đề bài, viết Checker & Validator |
| 2   | **Quản lý Testcases (ICPC Pipeline)** | Tạo test thủ công hoặc AI sinh hàng loạt      |
| 3   | **Chấm Điểm Code (ICPC Engine)**      | Nạp code, chấm điểm, Stress Test              |


## 2. Tab 1 — Quản lý Bài Tập (Problems)

Giao diện chia 2 phần:

- **Bên trái**: Bảng danh sách bài tập (ID, Tên, Time, Mem)
- **Bên phải**: Form thêm/sửa bài tập

### 2.1. Tạo bài tập mới

1. **Nhập tên bài** vào ô "Tên bài tập"
2. **Nhập nội dung đề** vào ô "Nội dung bài tập"
   - Mô tả rõ: Input gồm những gì, Output yêu cầu gì
   - Ghi rõ ràng buộc (constraints): phạm vi N, M, giá trị các biến
   - Đưa ví dụ mẫu (Sample Input/Output)
3. **Đính kèm ảnh** (tuỳ chọn):
   - Bấm `📁 Chọn ảnh` → chọn file ảnh đề bài từ máy
   - Bấm `🖼 Xem ảnh` → xem trước ảnh đã chọn
   - Ảnh sẽ được lưu vào DB dạng BLOB, hỗ trợ PNG/JPG/GIF/BMP
4. **Giới hạn**:
   - **Time Limit (ms)**: Thời gian tối đa cho mỗi test. Mặc định: 1000ms
   - **Memory Limit (MB)**: Bộ nhớ tối đa. Mặc định: 256MB
5. **Code Checker** và **Code Validator** (xem mục 2.4 và 2.5)
6. Bấm `💾 Lưu` để lưu bài tập vào database

### 2.2. Sửa bài tập

- Click vào một bài trong bảng bên trái → thông tin tự động điền vào form bên phải
- Chỉnh sửa nội dung cần thay đổi
- Bấm `💾 Lưu` để cập nhật

### 2.3. Xóa bài tập

- Chọn bài cần xóa trong bảng → Bấm `🗑 Xóa`
- Xác nhận xóa → **Toàn bộ testcase và solution liên quan cũng sẽ bị xóa theo** (cascade)

### 2.4. Custom Checker (Trọng tài) — `🤖 AI Checker`

Custom Checker dùng khi bài toán có **nhiều đáp án đúng** hoặc cần **so sánh số thực** (sai số epsilon).

#### Khi nào cần Checker?

| Trường hợp         | Ví dụ                                   | Cần Checker?                |
|--------------------|------------------------------------------|-----------------------------|
| Đáp án duy nhất    | Tính tổng mảng → in 1 số                | ❌ Không (so sánh chuỗi đủ) |
| Nhiều đáp án đúng  | Tìm đường đi ngắn nhất (có nhiều đường) | ✅ Cần                      |
| Số thực/thập phân  | Tính diện tích, sai số ≤ 10⁻⁶           | ✅ Cần                      |
| Output phức tạp    | Xây dựng cây, đồ thị                    | ✅ Cần                      |

#### Cách Checker hoạt động

- Nhận 3 file qua tham số dòng lệnh:
  - `argv[1]` → file input (dữ liệu đầu vào)
  - `argv[2]` → file output (kết quả của thí sinh)
  - `argv[3]` → file answer (đáp án chuẩn từ code mẫu)
- **Exit code 0** → Đúng (AC)
- **Exit code ≠ 0** → Sai (WA)

#### Cách sử dụng

- **Tự viết**: Nhập code C++ hoặc Python vào ô "Code Checker"
- **AI sinh**: Bấm `🤖 AI Checker` → AI đọc đề bài và tự viết checker phù hợp

#### Ví dụ Checker C++ (so sánh số thực)

```cpp
#include <bits/stdc++.h>
using namespace std;
int main(int argc, char* argv[]) {
    ifstream fin(argv[1]), fout(argv[2]), fans(argv[3]);
    double userAns, correctAns;
    fout >> userAns;
    fans >> correctAns;
    if (fabs(userAns - correctAns) < 1e-6) return 0; // AC
    return 1; // WA
}
```

### 2.5. Validator (Kiểm tra dữ liệu đầu vào) — `🛡️ AI Validator`

Validator kiểm tra xem input (do AI hoặc người dùng sinh ra) có **hợp lệ theo đúng ràng buộc đề bài** không.

#### Khi nào cần Validator?

- Khi dùng AI sinh testcase hàng loạt → Validator tự động lọc bỏ test không hợp lệ
- Đảm bảo input tuân thủ constraints (phạm vi biến, format, số lượng phần tử…)

#### Cách Validator hoạt động

- Đọc input từ **stdin** (không đọc file)
- **Exit code 0** → Input hợp lệ (VALID)
- **Exit code ≠ 0** → Input không hợp lệ (INVALID), in lý do ra **stderr**

#### Cách sử dụng

- **Tự viết**: Nhập code C++ hoặc Python vào ô "Code Validator"
- **AI sinh**: Bấm `🛡️ AI Validator` → AI đọc đề và tự viết validator

#### Ví dụ Validator C++ (kiểm tra N trong khoảng [1, 10⁵])

```cpp
#include <bits/stdc++.h>
using namespace std;
int main() {
    int n;
    if (!(cin >> n)) { cerr << "Không đọc được N"; return 1; }
    if (n < 1 || n > 100000) { cerr << "N ngoài phạm vi [1, 100000]"; return 1; }
    // Kiểm tra thêm các biến khác...
    return 0; // Hợp lệ
}
```

> 💡 **Mẹo**: Luôn viết Validator trước khi dùng AI sinh testcase hàng loạt — Validator sẽ tự động lọc bỏ các test không hợp lệ, tiết kiệm thời gian sửa tay.

---

## 3. Tab 2 — Quản lý Testcases (ICPC Pipeline)

Giao diện chia 2 phần:

- **Bên trái**: Bảng danh sách testcase (Input, Output, Hidden, AI?, Giải thích)
- **Bên phải**: Form thêm testcase

### 3.1. Tạo testcase thủ công

1. **Chọn bài tập** từ dropdown (hiển thị STT + Tên bài)
2. Nhập **Input Data** — dữ liệu đầu vào
3. Nhập **Expected Output** — kết quả đúng mong đợi
4. Nhập **Giải thích** (tuỳ chọn) — ghi chú về test này
5. Đánh dấu:
   - **Hidden**: Ẩn test này khỏi thí sinh (test ẩn)
   - **AI Generated**: Đánh dấu test do AI tạo
6. Bấm `💾 Lưu Testcase`

### 3.2. Sinh testcase bằng AI — `🤖 AI Sinh Testcase`

> ⚠️ **Điều kiện tiên quyết**: Phải có ít nhất **1 Code Chuẩn (verdict AC)** ở Tab 3 trước!

#### Quy trình tự động

```
1. AI đọc đề bài → viết Python Generator script
2. Generator chạy 50 lần, mỗi lần sinh 1 bộ input
   - Loại test: edge (biên), max (cực đại), random (ngẫu nhiên)
3. Validator kiểm tra từng input (nếu có) → loại bỏ input không hợp lệ
4. Code Chuẩn (AC) chạy trên input hợp lệ → tạo Expected Output
5. Cặp (Input, Expected Output) được lưu vào database
```

#### Cách dùng

1. Chọn bài tập từ dropdown
2. Bấm `🤖 AI Sinh Testcase`
3. Chờ quá trình hoàn tất (có thể mất 1-3 phút tùy số lượng)
4. Kết quả: Hiển thị popup với số test đã sinh thành công + các lỗi (nếu có)

### 3.3. Xem và xóa testcase

- **Xem**: Click vào testcase trong bảng → Input, Output, Giải thích hiển thị ở form bên phải
- **Xóa**: Chọn testcase → Bấm `🗑 Xóa`

---

## 4. Tab 3 — Chấm Điểm Code (ICPC Engine)

Giao diện chia 2 phần:

- **Bên trái**: Bảng các Solution (Ngôn ngữ, Kỳ vọng, Thực tế)
- **Bên phải**: Form nạp code mẫu

### 4.1. Nạp code mẫu

1. **Chọn bài tập** từ dropdown
2. **Chọn ngôn ngữ**: C++, Java, hoặc Python
3. **Chọn Verdict kỳ vọng**:

   | Kỳ vọng | Ý nghĩa | Khi nào dùng? |
   |---|---|---|
   | **AC** | Code đúng | Code chuẩn, thuật toán tối ưu |
   | **WA** | Code sai | Test code cố tình sai logic |
   | **TLE** | Code chậm | Test code brute-force, O(n²) |
   | **RE** | Lỗi runtime | Test code truy cập mảng sai, chia 0 |
   | **CE** | Lỗi biên dịch | Test code có lỗi cú pháp |

4. **Nhập/dán mã nguồn** vào ô "Mã nguồn"
5. Bấm `💾 Lưu`

### 4.2. Sinh code bằng AI — `🤖 AI Sinh Code`

1. Chọn bài tập, ngôn ngữ, và verdict kỳ vọng
2. Bấm `🤖 AI Sinh Code`
3. AI sẽ viết code phù hợp với verdict:
   - **AC**: Thuật toán đúng và tối ưu
   - **WA**: Cố tình viết sai logic
   - **TLE**: Thuật toán chậm, nguy cơ timeout
   - **RE**: Code gây runtime error
   - **CE**: Code có lỗi biên dịch
4. Code được tự động điền vào ô mã nguồn → Bấm `💾 Lưu`

### 4.3. Chấm điểm — `▶️ Chấm Điểm`

1. Chọn một solution trong bảng bên trái
2. Bấm `▶️ Chấm Điểm`
3. Hệ thống thực hiện:
   - **Biên dịch** mã nguồn (C++: g++17, Java: javac, Python: bỏ qua)
   - **Chạy** trên tất cả testcase của bài
   - **So khớp** output:
     - Nếu có Custom Checker → dùng Checker
     - Nếu không → so sánh token-by-token (bỏ qua khoảng trắng thừa)
4. **Cửa sổ kết quả** hiển thị:
   - Verdict tổng: AC, WA, TLE, RE, CE
   - Tổng thời gian chạy (ms)
   - Chi tiết từng test: ✅ AC (xanh) hoặc ❌ WA/TLE/RE (đỏ) kèm thời gian

### 4.4. Stress Test — `🚀 Stress Test`

Stress Test so sánh **code thí sinh** với **code chuẩn** trên hàng trăm/nghìn test ngẫu nhiên để phát hiện lỗi ẩn.

#### Điều kiện

- ✅ Phải có ít nhất 1 Code Chuẩn (AC) trong bảng
- ✅ Chọn code cần test (phải là code **khác** code chuẩn)

#### Cách dùng

1. Chọn code cần stress test trong bảng bên trái
2. Bấm `🚀 Stress Test`
3. Nhập số lượng test muốn chạy (mặc định: 100, có thể nhập 1000+)
4. Hệ thống tự động thực hiện:

```
┌─ AI viết Python Generator dựa trên đề bài
│
├─ Vòng lặp (N lần):
│   ├─ Generator sinh 1 bộ input
│   ├─ Validator kiểm tra input (nếu có) → bỏ qua nếu invalid
│   ├─ Code Chuẩn (ref) chạy → Expected Output
│   ├─ Code Thí Sinh (cand) chạy → Actual Output
│   ├─ So sánh (dùng Checker nếu có, hoặc so token)
│   └─ Nếu khác nhau → DỪNG NGAY LẬP TỨC (Chuẩn IOI/ICPC Fail-Fast)
│
├─ Dừng khi: hết N test HOẶC phát hiện 1 lỗi
│
└─ Kết quả:
    ├─ Không lỗi → "Mã nguồn hoàn hảo!"
    └─ Có lỗi → Hiển thị trực tiếp counter-example trên popup
```

5. **Kết quả**:
   - **Không phát hiện lỗi**: Popup "Mã nguồn hoàn hảo!"
   - **Phát hiện lỗi**: Popup hiển thị trực tiếp **Input**, **Output Chuẩn**, và **Output Thí Sinh** của testcase gây lỗi đầu tiên (Counter-example) + tùy chọn **lưu test lỗi vào DB** để thí sinh sửa
   - Báo cáo chi tiết được lưu tại `temp_judge/stress_reports/stress_report_<timestamp>.txt`

#### Nội dung báo cáo

```
=== STRESS TEST REPORT ===
Bài tập: Tổng 2 chỉ số
Đã chạy: 47 tests
Lỗi phát hiện: 1

--- TEST LỖI #1 ---
Input:
5
1 3 5 7 9
Output Chuẩn (Ref):
2
Output Thí sinh:
3
```

---

## 5. Pipeline làm việc hoàn chỉnh

Quy trình chuẩn để tạo và kiểm tra một bài tập từ đầu đến cuối:

```
╔══════════════════════════════════════════════════════════╗
║  Bước 1: Tạo bài tập (Tab 1)                             ║
║  ├── Nhập đề bài chi tiết (constraints, ví dụ)           ║
║  ├── AI sinh Checker (nếu bài có nhiều đáp án)           ║
║  └── AI sinh Validator (khuyến nghị luôn có)             ║
╠══════════════════════════════════════════════════════════╣
║  Bước 2: Tạo Code Chuẩn (Tab 3)                          ║
║  ├── Viết hoặc AI sinh code AC (đúng + tối ưu)           ║
║  └── Lưu vào database                                    ║
╠══════════════════════════════════════════════════════════╣
║  Bước 3: Sinh Testcases (Tab 2)                          ║
║  ├── Thêm test thủ công (edge cases quan trọng)          ║
║  └── AI sinh 50 test tự động (edge + max + random)       ║
╠══════════════════════════════════════════════════════════╣
║  Bước 4: Kiểm tra Code Chuẩn (Tab 3)                     ║
║  ├── Chấm điểm code AC → phải đạt AC 100%                ║
║  └── Nếu sai → sửa code hoặc sửa test                    ║
╠══════════════════════════════════════════════════════════╣
║  Bước 5: Kiểm tra bài hoàn chỉnh (Tab 3)                 ║
║  ├── AI sinh code WA/TLE/RE/CE                           ║
║  ├── Chấm điểm → kết quả phải khớp verdict kỳ vọng       ║
║  └── Stress Test để tìm thêm lỗi ẩn                      ║
╚══════════════════════════════════════════════════════════╝
```

### Mẹo thực hành

- 📝 **Đề bài càng chi tiết, AI sinh code/test càng chính xác** — ghi rõ constraints, format I/O
- 🛡️ **Luôn viết Validator** trước khi sinh test hàng loạt — tránh test rác
- 🔄 **Chạy lại AI sinh test** nếu lần đầu có quá nhiều lỗi — AI sẽ sinh generator khác
- 🚀 **Stress Test với 1000+ test** khi cần kiểm tra kỹ thuật toán

---

## 6. Giải thích các Verdict

| Verdict | Tên đầy đủ          | Ý nghĩa                             | Nguyên nhân thường gặp          |
|---------|---------------------|--------------------------------------|---------------------------------|
| **AC**  | Accepted            | ✅ Code chạy đúng trên tất cả test  | Thuật toán đúng                 |
| **WA**  | Wrong Answer        | ❌ Output sai so với đáp án          | Sai logic, thiếu case           |
| **TLE** | Time Limit Exceeded | ⏱️ Chạy quá thời gian cho phép      | Thuật toán chậm (O(n²), O(n³)…) |
| **RE**  | Runtime Error       | 💥 Lỗi khi chạy                     | Segfault, chia 0, stack overflow|
| **CE**  | Compile Error       | 🔧 Lỗi biên dịch                    | Syntax error, thiếu include     |
| **MLE** | Memory Limit Exceeded | 💾 Vượt quá giới hạn bộ nhớ       | Mảng quá lớn, đệ quy sâu       |


---

> 📝 *Tài liệu sử dụng cho phiên bản 1.0-SNAPSHOT — AI Online Judge System*
>
> Xem thêm: **[README.md](README.md)** — Hướng dẫn cài đặt và cấu hình
