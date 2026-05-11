#include <iostream>
#include <vector>
#include <algorithm>

using namespace std;

// Cấu trúc lưu trữ đoạn phủ sóng của mỗi ăng-ten
struct Interval {
    long long start;
    long long end;
};

// Hàm so sánh để sắp xếp: Ưu tiên điểm bắt đầu nhỏ nhất. 
// Nếu điểm bắt đầu bằng nhau, ưu tiên điểm kết thúc lớn nhất.
bool compareIntervals(const Interval& a, const Interval& b) {
    if (a.start != b.start) {
        return a.start < b.start;
    }
    return a.end > b.end;
}

int main() {
    // Tối ưu hóa tốc độ đọc ghi I/O
    ios_base::sync_with_stdio(false);
    cin.tie(NULL);

    long long N, L;
    if (!(cin >> N >> L)) return 0;

    vector<Interval> intervals(N);
    for (int i = 0; i < N; ++i) {
        long long x, r;
        cin >> x >> r;
        // Chuyển đổi tọa độ và bán kính thành đoạn [start, end]
        intervals[i].start = x - r;
        intervals[i].end = x + r;
    }

    // Sắp xếp các đoạn phủ sóng
    sort(intervals.begin(), intervals.end(), compareIntervals);

    long long current_end = 0; // Điểm xa nhất hiện tại đã được phủ sóng
    int ans = 0;               // Số lượng ăng-ten cần dùng
    int i = 0;

    // Lặp cho đến khi phủ hết chiều dài L
    while (current_end < L) {
        long long max_end = current_end;
        
        // Tìm ăng-ten có thể nối tiếp vùng hiện tại và vươn xa nhất
        while (i < N && intervals[i].start <= current_end) {
            if (intervals[i].end > max_end) {
                max_end = intervals[i].end;
            }
            i++;
        }

        // Nếu không tìm được ăng-ten nào nối tiếp (bị đứt quãng)
        if (max_end == current_end) {
            cout << -1 << "\n";
            return 0;
        }

        // Cập nhật điểm xa nhất đã phủ và tăng số lượng ăng-ten
        current_end = max_end;
        ans++;
    }

    // In ra số lượng ăng-ten tối thiểu
    cout << ans << "\n";
    return 0;
}
