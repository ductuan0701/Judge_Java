import sys

try:
    with open(sys.argv[1], "r") as f_in, open(sys.argv[2], "r") as f_user, open(sys.argv[3], "r") as f_exp:
        lines = f_in.read().strip().split('\n')
        N, M = map(int, lines[0].split())
        grid = [list(map(int, line.split())) for line in lines[1:]]
        
        user_moves = list(f_user.read().strip().replace(" ", ""))
        exp_len = int(f_exp.read().strip())
        
        if len(user_moves) != exp_len:
            sys.exit(1) # WA: Đường đi không phải ngắn nhất
            
        x, y = 0, 0
        for m in user_moves:
            if m == 'R': y += 1
            elif m == 'L': y -= 1
            elif m == 'D': x += 1
            elif m == 'U': x -= 1
            else: sys.exit(1) # WA: In ra kí tự lạ
            
            # Check ra ngoài lưới hoặc đâm vào tường
            if x < 0 or x >= N or y < 0 or y >= M: sys.exit(1)
            if grid[x][y] == 1: sys.exit(1) 
            
        if x == N - 1 and y == M - 1:
            sys.exit(0) # AC: Đi đến đích an toàn
        else:
            sys.exit(1) # WA: Đi hết các bước mà chưa tới đích
except Exception as e:
    sys.exit(1)
