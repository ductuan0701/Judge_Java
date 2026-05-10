import sys
try:
    n = int(sys.stdin.read().strip())
    if 1 <= n <= 10:
        sys.exit(0)
    sys.exit(1)
except:
    sys.exit(1)
