#include <iostream> // For input/output operations (std::cin, std::cout)
#include <unordered_set> // For std::unordered_set, providing average O(1) insertion and lookuph>
using namespace std;
int main(){
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n; long long x; if(!(cin>>n>>x)) return 0;
    vector<long long>a(n);
    for(int i=0;i<n;i++) cin>>a[i];
    // BUG cố ý: chia cho a[0] (nếu a[0]==0 sẽ RE)
    int crash = 100 / a[0];
    // sau đó thực hiện kiểm tra (không quan trọng vì chương trình thường crash trước)
    unordered_set<long long> s;
    for(int i=0;i<n;i++){
        if(s.count(x - a[i])) { cout<<"YES\n"; return 0; }
        s.insert(a[i]);
    }
    cout<<"NO\n";
    return 0;
}