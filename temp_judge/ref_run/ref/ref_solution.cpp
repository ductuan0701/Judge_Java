#include <iostream>
#include <algorithm>

using namespace std;

int main() {
    ios_base::sync_with_stdio(false);
    cin.tie(NULL);

    int n;
    if (!(cin >> n) || n == 0) return 0;

    long long current_val;
    cin >> current_val;
    
    long long max_so_far = current_val;
    long long current_max = current_val;

    for (int i = 1; i < n; ++i) {
        cin >> current_val;
        current_max = max(current_val, current_max + current_val);
        max_so_far = max(max_so_far, current_max);
    }

    cout << max_so_far << "\n";
    return 0;
}
