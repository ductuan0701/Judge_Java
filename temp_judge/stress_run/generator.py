import random

def generate_testcase():
    # Ràng buộc: 1 <= N <= 100,000
    n = random.randint(1, 100000)
    
    # Ràng buộc: -1,000,000,000 <= A[i] <= 1,000,000,000
    lower_bound = -1000000000
    upper_bound = 1000000000
    
    # Sinh mảng A gồm N phần tử
    a = [random.randint(lower_bound, upper_bound) for _ in range(n)]
    
    # In ra N
    print(n)
    
    # In ra các phần tử của mảng A cách nhau bởi dấu cách
    print(*(a))

if __name__ == "__main__":
    generate_testcase()