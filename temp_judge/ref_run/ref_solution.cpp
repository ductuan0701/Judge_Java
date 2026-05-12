#include <iostream>
#include <vector>
#include <string>
#include <algorithm>

using namespace std;

int main() {
    // Toi uu toc do nhap xuat
    ios_base::sync_with_stdio(false);
    cin.tie(NULL);

    string s, t;
    // Doc hai chuoi s va t tu input
    if (!(cin >> s >> t)) {
        // Neu khong doc duoc du lieu, thoat chuong trinh
    }

    int n = s.size();
    int m = t.size();

    // Bang phuong an dp co kich thuoc (n+1) x (m+1)
    // dp[i][j] luu tru khoang cach edit nho nhat giua xau con s[0...i-1] va t[0...j-1]
    vector<vector<int>> dp(n + 1, vector<int>(m + 1));

    // Truong hop co so: bien mot chuoi thanh chuoi rong
    for (int i = 0; i <= n; ++i) {
        dp[i][0] = i; // Xoa tat ca ky tu cua s
    }
    for (int j = 0; j <= m; ++j) {
        dp[0][j] = j; // Chen tat ca ky tu cua t
    }

    // Xay dung bang dp bang cach duyet qua tung ky tu cua hai chuoi
    for (int i = 1; i <= n; ++i) {
        for (int j = 1; j <= m; ++j) {
            if (s[i - 1] == t[j - 1]) {
                // Neu hai ky tu giong nhau, khong ton chi phi
                dp[i][j] = dp[i - 1][j - 1];
            } else {
                // Neu hai ky tu khac nhau, ta chon gia tri nho nhat cua 3 phep thao tac:
                // 1. dp[i-1][j]: Thao tac Xoa (Delete)
                // 2. dp[i][j-1]: Thao tac Chen (Insert)
                // 3. dp[i-1][j-1]: Thao tac Thay the (Replace)
                dp[i][j] = 1 + min({dp[i - 1][j], dp[i][j - 1], dp[i - 1][j - 1]});
            }
        }
    }

    // Ket qua cuoi cung nam tai vi tri dp[n][m]
    cout << dp[n][m] << endl;

    return 0;
}
