#include <iostream>
#include <fstream>
#include <vector>
#include <string>
#include <cctype>

using namespace std;

string normalize(string s) {
    for (char &c : s) c = (char)toupper(c);
    return s;
}

int main(int argc, char* argv[]) {
    if (argc < 4) return 1;

    ifstream inp(argv[1]);
    ifstream out(argv[2]);
    ifstream ans(argv[3]);

    if (!inp.is_open() || !out.is_open() || !ans.is_open()) {
        return 1;
    }

    int n;
    if (!(inp >> n)) return 1;
    vector<int> a(n + 1);
    long long total_sum = 0;
    for (int i = 1; i <= n; i++) {
        inp >> a[i];
        total_sum += a[i];
    }

    string user_v, ans_v;
    if (!(out >> user_v)) {
        cout << "WA";
        return 0;
    }
    ans >> ans_v;

    user_v = normalize(user_v);
    ans_v = normalize(ans_v);

    if (user_v != ans_v) {
        cout << "WA";
        return 0;
    }

    if (ans_v == "NO") {
        cout << "AC";
        return 0;
    }

    int k;
    if (!(out >> k)) {
        cout << "WA";
        return 0;
    }

    if (k < 1 || k > n) {
        cout << "WA";
        return 0;
    }

    long long current_sum = 0;
    vector<bool> used(n + 1, false);
    for (int i = 0; i < k; i++) {
        int idx;
        if (!(out >> idx)) {
            cout << "WA";
            return 0;
        }
        if (idx < 1 || idx > n || used[idx]) {
            cout << "WA";
            return 0;
        }
        used[idx] = true;
        current_sum += a[idx];
    }

    if (total_sum % 2 == 0 && current_sum * 2 == total_sum) {
        cout << "AC";
    } else {
        cout << "WA";
    }

    return 0;
}