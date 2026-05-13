#include <iostream>
#include <vector>

using namespace std;

int main() {
    int n;
    if (!(cin >> n)) return 0;
    
    vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    
    // Cố tình tạo lỗi Runtime Error: 
    // Truy cập phần tử n+1000 (không tồn tại) và chia cho 0
    int x = 0;
    cout << a[n + 1000] / x << "\n";
    
    return 0;
}
