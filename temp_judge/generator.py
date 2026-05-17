import sys
import random

# Định nghĩa các ràng buộc của đề bài
MAX_N = 10**5
MIN_A = -10**9
MAX_A = 10**9

# Xác định kiểu test case từ tham số dòng lệnh
test_type = 'random'
if len(sys.argv) > 1:
    test_type = sys.argv[1]

N = 0
A = []

if test_type == 'max':
    # Test case với N tối đa
    N = MAX_N
    A = [random.randint(MIN_A, MAX_A) for _ in range(N)]
elif test_type == 'edge':
    # Các trường hợp biên, chọn ngẫu nhiên một trong số đó
    edge_scenario = random.randint(0, 8) # Tổng cộng 9 kịch bản biên (0 đến 8)

    if edge_scenario == 0:
        # N = 1
        N = 1
        A = [random.randint(MIN_A, MAX_A)]
    elif edge_scenario == 1:
        # N nhỏ, dãy tăng nghiêm ngặt
        N = random.randint(2, 100)
        # Đảm bảo các giá trị không vượt quá MAX_A
        start_val = random.randint(MIN_A, MAX_A - N + 1)
        A = [start_val + i for i in range(N)]
    elif edge_scenario == 2:
        # N nhỏ, dãy giảm nghiêm ngặt
        N = random.randint(2, 100)
        # Đảm bảo các giá trị không nhỏ hơn MIN_A
        start_val = random.randint(MIN_A + N - 1, MAX_A)
        A = [start_val - i for i in range(N)]
    elif edge_scenario == 3:
        # N nhỏ, tất cả phần tử bằng nhau
        N = random.randint(2, 100)
        val = random.randint(MIN_A, MAX_A)
        A = [val] * N
    elif edge_scenario == 4:
        # N tối đa, tất cả phần tử bằng nhau (LIS = 1)
        N = MAX_N
        val = random.randint(MIN_A, MAX_A)
        A = [val] * N
    elif edge_scenario == 5:
        # N tối đa, dãy tăng nghiêm ngặt (LIS = N)
        N = MAX_N
        start_val = random.randint(MIN_A, MAX_A - N + 1)
        A = [start_val + i for i in range(N)]
    elif edge_scenario == 6:
        # N tối đa, dãy giảm nghiêm ngặt (LIS = 1)
        N = MAX_N
        start_val = random.randint(MIN_A + N - 1, MAX_A)
        A = [start_val - i for i in range(N)]
    elif edge_scenario == 7:
        # N tối đa, các giá trị trong một khoảng nhỏ (nhiều giá trị trùng lặp)
        N = MAX_N
        small_range_size = random.randint(10, 1000) # Kích thước khoảng giá trị
        # Đảm bảo offset + small_range_size không vượt quá MAX_A
        offset = random.randint(MIN_A, MAX_A - small_range_size)
        A = [random.randint(offset, offset + small_range_size) for _ in range(N)]
    elif edge_scenario == 8:
        # N tối đa, các giá trị chỉ nằm ở biên (-10^9, 0, 10^9)
        N = MAX_N
        boundary_values = [MIN_A, 0, MAX_A]
        A = [random.choice(boundary_values) for _ in range(N)]
else: # 'random' hoặc bất kỳ kiểu nào khác không xác định
    # Test case ngẫu nhiên
    N = random.randint(1, MAX_N)
    A = [random.randint(MIN_A, MAX_A) for _ in range(N)]

# In kết quả ra stdout
print(N)
print(*(A)) # In các phần tử của dãy A cách nhau bởi dấu cách trên một dòng