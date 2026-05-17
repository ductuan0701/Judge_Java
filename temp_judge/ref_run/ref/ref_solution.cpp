#include <iostream>

int main() {
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    long long N, S;
    if (!(std::cin >> N >> S)) return 0;

    // Nếu S nhỏ hơn N, không thể chia thành N số nguyên dương (vì tối thiểu phải là N số 1)
    if (S < N) {
        std::cout << -1 << "\n";
    } else {
        for (int i = 0; i < N - 1; ++i) {
            std::cout << 1 << " ";
        }
        std::cout << S - (N - 1) << "\n";
    }

    return 0;
}
