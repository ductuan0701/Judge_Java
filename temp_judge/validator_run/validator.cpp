#include <iostream> // For std::cin, std::cout, std::cerr, std::endl
#include <string>   // For std::string, std::getline, std::to_string
#include <cstdlib>  // For exit

// Function to print an error message to stderr and exit with a non-zero status code.
void error_exit(const std::string& message) {
    std::cerr << message << std::endl;
    exit(1); // Indicate an error
}

int main() {
    // Optimize C++ standard streams for competitive programming by decoupling
    // C++ streams from C standard streams and untying cin from cout.
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    std::string S, T;

    // Attempt to read the first string, S.
    // std::getline returns a reference to std::cin, which evaluates to false
    // if the read operation fails (e.g., due to EOF before any input, or a stream error).
    if (!std::getline(std::cin, S)) {
        error_exit("Error: Failed to read string S. Input might be empty or malformed.");
    }

    // Check the length constraint for string S.
    // The problem states "do dai <= 2000".
    if (S.length() > 2000) {
        error_exit("Error: Length of string S (" + std::to_string(S.length()) + ") exceeds maximum allowed (2000).");
    }

    // Attempt to read the second string, T.
    if (!std::getline(std::cin, T)) {
        // If S was read successfully but T could not be, the input is incomplete.
        error_exit("Error: Failed to read string T. Input might be incomplete after string S.");
    }

    // Check the length constraint for string T.
    if (T.length() > 2000) {
        error_exit("Error: Length of string T (" + std::to_string(T.length()) + ") exceeds maximum allowed (2000).");
    }

    // Check for any unexpected extra lines in the input.
    // If std::getline successfully reads anything more, it indicates extra input.
    std::string extra_line;
    if (std::getline(std::cin, extra_line)) {
        error_exit("Error: Unexpected extra line(s) in input after string T. Please ensure only two lines are provided.");
    }

    // If all checks pass, the input is considered valid.
    // An exit code of 0 indicates successful execution.
    return 0;
}