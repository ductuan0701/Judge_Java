#include <iostream>
#include <string>

using namespace std;

int main() {
    // Tối ưu hóa I/O
    ios_base::sync_with_stdio(false);
    cin.tie(NULL);

    long long N, L;
    // 1. Đọc và kiểm tra N, L
    if (!(cin >> N >> L)) {
        cerr << "Validator Error: Khong the doc N va L. File bi trong hoac sai dinh dang.\n";
        return 1; 
    }
    if (N < 1 || N > 100000) {
        cerr << "Validator Error: N nam ngoai khoang cho phep (1..100000).\n";
        return 1;
    }
    if (L < 1 || L > 1000000000) {
        cerr << "Validator Error: L nam ngoai khoang cho phep (1..10^9).\n";
        return 1;
    }

    // 2. Đọc và kiểm tra N dòng tiếp theo (x_i, r_i)
    for (long long i = 0; i < N; ++i) {
        long long x, r;
        if (!(cin >> x >> r)) {
            cerr << "Validator Error: Thieu du lieu hoac sai dinh dang tai dong " << i + 2 << ".\n";
            return 1;
        }
        if (x < 0 || x > L) {
            cerr << "Validator Error: Toa do x_i nam ngoai khoang cho phep (0..L) tai dong " << i + 2 << ".\n";
            return 1;
        }
        if (r < 1 || r > 1000000000) {
            cerr << "Validator Error: Ban kinh r_i nam ngoai khoang cho phep (1..10^9) tai dong " << i + 2 << ".\n";
            return 1;
        }
    }

    // 3. Đảm bảo không có rác ở cuối file
    string extra;
    if (cin >> extra) {
        cerr << "Validator Error: Co du lieu rac o cuoi file testcase.\n";
        return 1;
    }

    // Return 0 nghĩa là file Testcase hoàn toàn chuẩn xác
    return 0; 
}