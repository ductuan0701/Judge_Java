#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;
int main(){
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n; long long x; if(!(cin>>n>>x)) return 0;
    vector<long long>a(n);
    for(int i=0;i<n;i++) cin>>a[i];
    sort(a.begin(), a.end());
    for(int i=0;i+1<n;i++){
        if(a[i]+a[i+1]==x){ cout<<"YES\n"; return 0; }
    }
    cout<<"NO\n";
    return 0;
}
