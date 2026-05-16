import random
import sys

def generate_test_case():
    # Ràng buộc đầu bài
    MAX_N = 100000
    MAX_M = 200000
    MAX_W = 10**9

    # Sinh ngẫu nhiên số lượng đỉnh và cạnh gần với giới hạn tối đa để kiểm tra hiệu năng
    n = random.randint(MAX_N // 2, MAX_N)
    m = random.randint(MAX_M // 2, MAX_M)
    s = random.randint(1, n)

    # In ra dòng đầu tiên: N M S
    sys.stdout.write(f"{n} {m} {s}\n")

    # Sinh M cạnh
    # Để đồ thị có tính kết nối tốt hơn, có thể sinh một số cạnh nối tiếp nhau
    # Tuy nhiên, đề bài yêu cầu sinh ngẫu nhiên hợp lệ nên ta sinh u, v, w bất kỳ
    for _ in range(m):
        u = random.randint(1, n)
        v = random.randint(1, n)
        w = random.randint(0, MAX_W)
        sys.stdout.write(f"{u} {v} {w}\n")

if __name__ == "__main__":
    generate_test_case()