import sys

def read_ints(f):
    """Reads a line from the file and returns a list of integers."""
    line = f.readline().strip()
    if not line:
        return []
    try:
        return list(map(int, line.split()))
    except ValueError:
        return None # Indicate parsing error

def main():
    if len(sys.argv) != 4:
        sys.stderr.write("Usage: python checker.py <input_file> <output_file> <answer_file>\n")
        sys.exit(1)

    input_filename = sys.argv[1]
    output_filename = sys.argv[2]
    answer_filename = sys.argv[3]

    try:
        with open(input_filename, 'r') as f_in:
            N_str = f_in.readline().strip()
            N = int(N_str)
            A_list = read_ints(f_in)
            if A_list is None: # Check for parsing error in A
                sys.stderr.write("WA: Malformed A values in input file.\n")
                print("WA")
                return
            if len(A_list) != N:
                sys.stderr.write("WA: Mismatch between N and actual count of A[i] in input file.\n")
                print("WA")
                return
            A = A_list # A is stored as a list for 0-based access

        with open(output_filename, 'r') as f_out:
            L_contestant_str = f_out.readline().strip()
            indices_contestant_str = f_out.readline().strip()

        with open(answer_filename, 'r') as f_ans:
            L_answer_str = f_ans.readline().strip()
            f_ans.readline() # Consume the indices line from the standard answer, not strictly needed for logic

    except FileNotFoundError as e:
        sys.stderr.write(f"Error: {e}\n")
        print("WA") # Or "JE" (Judge Error) in some systems
        sys.exit(0)
    except ValueError as e: # Catch errors during int conversion for N or L values
        sys.stderr.write(f"WA: Error parsing integer from file: {e}\n")
        print("WA")
        sys.exit(0)
    except Exception as e: # Catch other unexpected errors during file processing
        sys.stderr.write(f"WA: An unexpected error occurred: {e}\n")
        print("WA")
        sys.exit(0)

    # Parse contestant's output length
    L_contestant = int(L_contestant_str)

    # Parse contestant's output indices
    indices_contestant = []
    if L_contestant > 0:
        indices_contestant = read_ints(open_file_helper(output_filename, L_contestant_str, indices_contestant_str)) # Simulate reading from the string after L
        if indices_contestant is None: # read_ints returns None on parsing error
            sys.stderr.write("WA: Malformed indices in contestant output.\n")
            print("WA")
            return
        if len(indices_contestant) != L_contestant:
            sys.stderr.write(f"WA: Declared length L ({L_contestant}) does not match actual count of indices ({len(indices_contestant)}).\n")
            print("WA")
            return
    elif L_contestant == 0:
        if indices_contestant_str: # If L=0, second line should be empty or just newline
            sys.stderr.write("WA: Declared length L is 0 but indices are provided.\n")
            print("WA")
            return
    else: # L_contestant < 0
        sys.stderr.write("WA: Contestant output length is negative.\n")
        print("WA")
        return

    # Parse standard answer (primarily for the correct L)
    L_answer = int(L_answer_str)

    # --- Start checking logic ---

    # 1. Check if the found length is the maximum length
    if L_contestant != L_answer:
        sys.stderr.write(f"WA: Contestant output length ({L_contestant}) does not match optimal length ({L_answer}).\n")
        print("WA")
        return

    # 2. For N >= 1, L_answer will always be >= 1. So L_contestant == 0 is already caught by mismatch.
    #    If L_contestant == 0 here, it implies L_answer was also 0, which is not possible under problem constraints.
    #    This branch will only be reached if L_contestant == 0 and previous L_contestant != L_answer check passed
    #    which means L_answer was also 0.
    if L_contestant == 0:
        print("AC") # Should not be reachable for N>=1 problem
        return

    # 3. Check indices validity and sequence properties
    
    # a. Check 1-based indexing and range, and increasing order of indices
    prev_idx = 0 # Using 0 as a sentinel, as actual indices start from 1
    for i, idx in enumerate(indices_contestant):
        if not (1 <= idx <= N):
            sys.stderr.write(f"WA: Index {idx} is out of bounds (1 to {N}).\n")
            print("WA")
            return
        if idx <= prev_idx: # Check strictly increasing order of indices
            sys.stderr.write(f"WA: Indices are not strictly increasing: {prev_idx} followed by {idx}.\n")
            print("WA")
            return
        prev_idx = idx

    # b. Check strictly increasing ages
    for i in range(L_contestant - 1):
        val1 = A[indices_contestant[i] - 1] # Convert 1-based index to 0-based for A array
        val2 = A[indices_contestant[i+1] - 1]
        if not (val1 < val2):
            sys.stderr.write(f"WA: Ages are not strictly increasing: A[{indices_contestant[i]}] ({val1}) >= A[{indices_contestant[i+1]}] ({val2}).\n")
            print("WA")
            return

    # All checks passed
    print("AC")

# Helper to provide a file-like object for read_ints from a string
# This is a bit of a hack because read_ints expects a file object.
# A better design would be to have a `parse_int_list` function.
class StringFileLike:
    def __init__(self, s):
        self._s = s
        self._consumed = False

    def readline(self):
        if not self._consumed:
            self._consumed = True
            return self._s
        return ""

def open_file_helper(filename, L_str, indices_str):
    """
    A temporary hack to pass a string as a file-like object to read_ints,
    mimicking `f_out.readline()` after L_str was read.
    """
    return StringFileLike(indices_str)


if __name__ == "__main__":
    main()