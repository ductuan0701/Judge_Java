#include <iostream>

using namespace std;

int main() {
    long long n, s;
    cin >> n >> s;

    // SAI LẦM: Chia đều thuần túy, bỏ quên phần dư và điều kiện s < n
    for (int i = 0; i < n; ++i) {
        cout << s / n << " ";
    }
    cout << "\n";

    return 0;
}
