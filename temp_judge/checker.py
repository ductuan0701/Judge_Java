import sys

def main():
    if len(sys.argv) != 4:
        # In competitive programming environments, sys.argv is usually guaranteed to have 3 arguments plus script name.
        # This check is for robustness in a general Python environment.
        # For checker purposes, we typically just proceed assuming correct arguments.
        # print("Usage: python checker.py <input_file> <output_file> <answer_file>")
        sys.exit(1)

    # input_file_path = sys.argv[1] # The checker for this specific problem does not need to read the input file.
    output_file_path = sys.argv[2]
    answer_file_path = sys.argv[3]

    contestant_answer = None
    try:
        with open(output_file_path, 'r') as f_out:
            contestant_output_str = f_out.read().strip()
            contestant_answer = int(contestant_output_str)
    except FileNotFoundError:
        print("WA") # Contestant's output file not found.
        sys.exit(0)
    except ValueError:
        print("WA") # Contestant's output is not a valid integer.
        sys.exit(0)
    except Exception:
        print("WA") # Other unexpected errors when reading contestant's output.
        sys.exit(0)

    correct_answer = None
    try:
        with open(answer_file_path, 'r') as f_ans:
            correct_answer_str = f_ans.read().strip()
            correct_answer = int(correct_answer_str)
    except FileNotFoundError:
        # This usually indicates an issue with the judge system's setup, not the contestant.
        # For competitive programming, reporting "WA" is a common fallback if such an error occurs.
        print("WA")
        sys.exit(0)
    except ValueError:
        # This indicates an issue with the judge's provided answer file.
        print("WA")
        sys.exit(0)
    except Exception:
        print("WA")
        sys.exit(0)

    if contestant_answer == correct_answer:
        print("AC")
    else:
        print("WA")

if __name__ == '__main__':
    main()