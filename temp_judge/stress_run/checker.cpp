#include <iostream>
#include <fstream>
#include <string>
#include <vector>
#include <numeric> // Not strictly needed, manual sum is easy

// Function to signal Accepted (AC)
void accept() {
    std::exit(0);
}

// Function to signal Wrong Answer (WA)
void wrong_answer() {
    std::exit(1);
}

int main(int argc, char* argv[]) {
    // Optimize C++ standard streams for competitive programming
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    // Ensure correct number of command-line arguments (input, participant_output, standard_answer)
    if (argc != 4) {
        std::cerr << "Usage: " << argv[0] << " <input_file> <output_file> <answer_file>" << std::endl;
        wrong_answer(); // This indicates an error in calling the checker itself.
    }

    // Open input file
    std::ifstream fin(argv[1]);
    if (!fin.is_open()) {
        std::cerr << "Error: Could not open input file '" << argv[1] << "'" << std::endl;
        wrong_answer(); // Checker configuration error
    }

    // Open participant's output file
    std::ifstream fout(argv[2]);
    if (!fout.is_open()) {
        std::cerr << "Error: Could not open participant's output file '" << argv[2] << "'" << std::endl;
        wrong_answer(); // Participant's output file is missing or unreadable.
    }

    // Read N and S from the input file
    long long N, S;
    if (!(fin >> N >> S)) {
        std::cerr << "Error: Failed to read N and S from input file." << std::endl;
        wrong_answer(); // Malformed input file, checker configuration error
    }
    fin.close();

    // Case 1: It's impossible to form a sequence of N positive integers that sum to S.
    // The minimum sum for N positive integers is N * 1 = N.
    if (S < N) {
        std::string token;
        // Try to read the first token from participant's output
        if (!(fout >> token)) {
            // Output is empty or malformed when it should contain "-1"
            std::cerr << "WA: Expected -1, but output is empty or malformed." << std::endl;
            wrong_answer();
        }

        // Check if the token is exactly "-1"
        if (token == "-1") {
            // Check for any extra output after "-1"
            std::string extra_token;
            if (fout >> extra_token) {
                std::cerr << "WA: Expected only -1, but found extra output." << std::endl;
                wrong_answer();
            }
            accept(); // Correctly printed -1
        } else {
            // Output is not -1 when it should be
            std::cerr << "WA: Expected -1, but received '" << token << "'." << std::endl;
            wrong_answer();
        }
    }

    // Case 2: A solution should exist (S >= N).
    // The participant's output must contain N positive integers that sum to S.
    long long current_sum = 0;
    long long count_elements = 0;
    long long val;

    for (long long i = 0; i < N; ++i) {
        // Try to read a number
        if (!(fout >> val)) {
            // Not enough numbers, or non-numeric input encountered before N elements are read
            std::cerr << "WA: Not enough numbers provided, or non-numeric input at element " << i + 1 << "." << std::endl;
            wrong_answer();
        }

        // Check if the number is positive
        if (val <= 0) {
            std::cerr << "WA: Element " << i + 1 << " is " << val << ", but must be a positive integer." << std::endl;
            wrong_answer();
        }

        current_sum += val;
        count_elements++;
    }

    // After reading N numbers, check for any extra output
    std::string extra_token;
    if (fout >> extra_token) {
        std::cerr << "WA: Too many numbers printed. Expected " << N << " numbers." << std::endl;
        wrong_answer();
    }

    // Final checks
    if (count_elements != N) {
        // This case should ideally be caught by the loop's `fout >> val` check,
        // but included for robustness.
        std::cerr << "WA: Incorrect number of elements. Expected " << N << ", found " << count_elements << "." << std::endl;
        wrong_answer();
    }
    if (current_sum != S) {
        std::cerr << "WA: Sum of elements is " << current_sum << ", but expected " << S << "." << std::endl;
        wrong_answer();
    }

    // All checks passed
    accept();

    return 0; // Should not be reached due to std::exit calls.
}