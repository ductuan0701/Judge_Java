import sys
import random

# Define constraints
MIN_N = 1
MAX_N = 100000
MIN_A = -1000000000
MAX_A = 1000000000

# Helper functions for generating specific edge cases
def generate_mixed_with_dominant_positive():
    """Generates an array with N close to MAX_N, mostly small values, but a strong positive sequence."""
    n_val = random.randint(MAX_N // 2, MAX_N) # N close to max
    arr = [random.randint(MIN_A // 1000, MAX_A // 1000) for _ in range(n_val)] # Most values are small to moderate
    
    if n_val == 0:
        return 0, []
    
    # Insert a strong positive sequence
    start_idx = random.randint(0, n_val - 1)
    # Ensure length doesn't go out of bounds
    length = random.randint(1, min(20, n_val - start_idx)) 
    for i in range(start_idx, start_idx + length):
        arr[i] = random.randint(MAX_A // 2, MAX_A)
    return n_val, arr

def generate_mixed_small_values_with_extremes():
    """Generates an array with N close to MAX_N, mostly small values, but a few extreme min/max values."""
    n_val = random.randint(MAX_N // 2, MAX_N)
    arr = [random.randint(-1000, 1000) for _ in range(n_val)] # A slightly wider small range
    
    # Sprinkle a few very large magnitude values
    num_extremes = random.randint(1, 10) # 1 to 10 extreme values
    for _ in range(num_extremes):
        if n_val == 0: break
        idx = random.randint(0, n_val - 1)
        arr[idx] = random.choice([MIN_A, MAX_A, MIN_A // 2, MAX_A // 2])
    return n_val, arr

def generate_mixed_with_large_negative_block():
    """Generates an array with N close to MAX_N, mostly small values, but a large negative block."""
    n_val = random.randint(MAX_N // 2, MAX_N)
    arr = [random.randint(-1000, 1000) for _ in range(n_val)]
    
    if n_val > 0:
        # Insert a strong negative sequence
        start_idx = random.randint(0, n_val - 1)
        length = random.randint(1, min(20, n_val - start_idx))
        for i in range(start_idx, start_idx + length):
            arr[i] = random.randint(MIN_A, MIN_A // 2) # Very negative
    
    # Ensure there's at least one positive value if the problem statement implies it might be relevant,
    # or to provide a case where the max subarray is NOT the large negative block.
    # Kadane's algorithm typically finds the maximum single element if all numbers are negative.
    if n_val > 0:
        if all(x <= 0 for x in arr): # If it ended up all non-positive, add a positive for diversity
            arr[random.randint(0, n_val - 1)] = random.randint(1, MAX_A)

    return n_val, arr

# Determine test type
test_type = 'random'
if len(sys.argv) > 1:
    test_type = sys.argv[1]

N = 0
A = []

if test_type == 'max':
    # Max constraints: N = MAX_N, values in full range
    N = MAX_N
    A = [random.randint(MIN_A, MAX_A) for _ in range(N)]
elif test_type == 'edge':
    # List of functions to generate different edge cases
    edge_cases_list = [
        # N=1, any value
        lambda: (1, [random.randint(MIN_A, MAX_A)]),
        
        # N=MAX_N, all positive values (large sum)
        lambda: (MAX_N, [random.randint(1, MAX_A) for _ in range(MAX_N)]),
        # N=MAX_N, all negative values (max subarray is single largest negative)
        lambda: (MAX_N, [random.randint(MIN_A, -1) for _ in range(MAX_N)]),
        # N=MAX_N, all zeros
        lambda: (MAX_N, [0] * MAX_N),

        # N random between MIN_N and MAX_N, all positive values
        lambda: (lambda n_val=random.randint(MIN_N, MAX_N): (n_val, [random.randint(1, MAX_A) for _ in range(n_val)]))(),
        # N random between MIN_N and MAX_N, all negative values
        lambda: (lambda n_val=random.randint(MIN_N, MAX_N): (n_val, [random.randint(MIN_A, -1) for _ in range(n_val)]))(),
        # N random between MIN_N and MAX_N, all zeros
        lambda: (lambda n_val=random.randint(MIN_N, MAX_N): (n_val, [0] * n_val))(),

        # Mixed, with dominant positive sequence (N close to MAX_N)
        generate_mixed_with_dominant_positive,
        # Mixed, with small values, few extreme (N close to MAX_N)
        generate_mixed_small_values_with_extremes,
        # Mixed, many small values, single large negative block (N close to MAX_N)
        generate_mixed_with_large_negative_block,
    ]

    # Randomly pick one edge case generator and call it
    N, A = random.choice(edge_cases_list)()

else: # 'random' type or any other unrecognized type, default to general random
    N = random.randint(MIN_N, MAX_N)
    A = [random.randint(MIN_A, MAX_A) for _ in range(N)]

# Output the generated data
print(N)
print(*(A))