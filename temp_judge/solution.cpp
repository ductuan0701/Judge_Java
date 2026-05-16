#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n;
    if (!(cin >> n)) return 0;
    vector<int> a(n);
    for(int i=0; i<n; i++) cin >> a[i];

    // Bắt buộc C++ phải ném Exception Out_of_Range
    a.at(n + 1000) = 99; 

    return 0;
}