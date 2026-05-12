import sys

def solve():
    data = sys.stdin.read().splitlines()
    s = data[0] if len(data) > 0 else ""
    t = data[1] if len(data) > 1 else ""
    
    n, m = len(s), len(t)
    if n < m:
        s, t = t, s
        n, m = m, n
        
    dp = list(range(m + 1))
    
    for i in range(1, n + 1):
        prev = dp[0]
        dp[0] = i
        char_s = s[i-1]
        for j in range(1, m + 1):
            val_del = dp[j]
            if char_s == t[j-1]:
                dp[j] = prev
            else:
                val_ins = dp[j-1]
                if val_del < val_ins:
                    if val_del < prev:
                        dp[j] = val_del + 1
                    else:
                        dp[j] = prev + 1
                else:
                    if val_ins < prev:
                        dp[j] = val_ins + 1
                    else:
                        dp[j] = prev + 1
            prev = val_del
    
    sys.stdout.write(str(dp[m]) + '\n')

if __name__ == "__main__":
    solve()