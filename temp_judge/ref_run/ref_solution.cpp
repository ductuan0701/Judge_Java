#include <iostream>
#include <vector>

using namespace std;

int main() {
    ios_base::sync_with_stdio(false);
    cin.tie(NULL);

    int n;
    if (!(cin >> n)) return 0;

    vector<long long> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];

    vector<int> result_indices;
    long long current_max = -1; // Vì A[i] luôn >= 1

    // Thuật toán Greedy sai: Cứ thấy số lớn hơn là nhặt
    for (int i = 0; i < n; i++) {
        if (a[i] > current_max) {
            result_indices.push_back(i + 1);
            current_max = a[i];
        }
    }

    cout << result_indices.size() << "\n";
    for (int i = 0; i < result_indices.size(); i++) {
        cout << result_indices[i] << (i == result_indices.size() - 1 ? "" : " ");
    }
    cout << "\n";

    return 0;
}
