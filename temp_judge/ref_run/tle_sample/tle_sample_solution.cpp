#include <iostream>
#include <vector>
using namespace std;
int main(){
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n; long long x; if(!(cin>>n>>x)) return 0;
    vector<long long>a(n);
    for(int i=0;i<n;i++) cin>>a[i];
    for(int i=0;i<n;i++){
        for(int j=i+1;j<n;j++){
            if(a[i]+a[j]==x){ cout<<"YES\n"; return 0; }
        }
    }
    cout<<"NO\n";
    return 0;
}
