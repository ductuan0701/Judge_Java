#include <iostream>
#include <vector>
#include <unordered_set>
using namespace std;
int main(){
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n; long long x; if(!(cin>>n>>x)) return 0;
    vector<long long> a(n);
    for(int i=0;i<n;i++) cin>>a[i];
    unordered_set<long long> s;
    for(int i=0;i<n;i++){
        if(s.count(x - a[i])) { cout<<"YES\n"; return 0; }
        s.insert(a[i]);
    }
    cout<<"NO\n";
    return 0;
}
#include <bits/stdc++.h>
using namespace std;
int main(){
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n; long long x; if(!(cin>>n>>x)) return 0;
    vector<long long>a(n);
    for(int i=0;i<n;i++) cin>>a[i];
    unordered_set<long long> s;
    for(int i=0;i<n;i++){
        if(s.count(x - a[i])) { cout<<"YES\n"; return 0; }
        s.insert(a[i]);
    }
    cout<<"NO\n";
    return 0;
}
