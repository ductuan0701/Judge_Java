#include <iostream> // For std::cin, std::cerr, std::endl
#include <string>   // For std::string, std::getline, std::to_string
#include <sstream>  // For std::stringstream
#include <cstdlib>  // For std::exit

// Helper function to report an error message to stderr and terminate the program with a non-zero exit code.
void error(const std::string& message) {
    std::cerr << "Error: " << message << std::endl;
    std::exit(1); // Terminate with a non-zero status indicating an error.
}

int main() {
    // Optimize C++ standard streams for competitive programming by untying cin from cout
    // and disabling synchronization with C stdio. This improves I/O performance.
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    std::string line;
    long long N_val, S_val; // Use long long to safely read potentially large numbers before range checking,
                            // preventing overflow if input values exceed int limits before validation.

    // 1. Read data from STDIN: Attempt to read the entire first line of input.
    //    If std::getline fails, it implies the input file is empty or unreadable.
    if (!std::getline(std::cin, line)) {
        error("Input file is empty or cannot read the first line.");
    }

    // Create a stringstream from the read line to parse the numbers.
    std::stringstream ss(line);

    // 2. Check for type and presence of N: Attempt to extract the first integer into N_val.
    //    If extraction fails, N is either missing or not a valid integer.
    if (!(ss >> N_val)) {
        error("Failed to read N or N is not a valid integer on the first line.");
    }

    // 2. Check for type and presence of S: Attempt to extract the second integer into S_val.
    //    If extraction fails, S is either missing or not a valid integer.
    if (!(ss >> S_val)) {
        error("Failed to read S or S is not a valid integer on the first line.");
    }

    // 2. Check for extra data on the first line: After reading N and S,
    //    attempt to extract any further character from the stringstream.
    //    If successful, it means there are additional non-whitespace characters/numbers on the line.
    char extra_char;
    if (ss >> extra_char) {
        error("Too many numbers or extra characters found on the first line after N and S.");
    }

    // 2. Check range constraints for N: N must be between 1 and 10^5, inclusive.
    //    The problem statement defines N as positive, and 1 is the minimum.
    if (N_val < 1 || N_val > 100000) { // 10^5
        error("N is out of range. Expected [1, 10^5], but got N = " + std::to_string(N_val) + ".");
    }

    // 2. Check range constraints for S: S must be between 1 and 10^9, inclusive.
    //    The problem statement defines S as positive, and 1 is the minimum.
    if (S_val < 1 || S_val > 1000000000) { // 10^9
        error("S is out of range. Expected [1, 10^9], but got S = " + std::to_string(S_val) + ".");
    }

    // 3. Check for End of File (EOF): Ensure no additional data exists after the first line.
    //    std::cin.peek() checks the next character in the input buffer without extracting it.
    //    If it's not EOF, it indicates there are more lines or characters present in the input.
    if (std::cin.peek() != EOF) {
        error("Extra data found after the first line. Input should contain only one line.");
    }

    // 4. If all checks pass, the input is valid. Terminate with exit code 0.
    //    According to rules, no output should be printed to stdout in this case.
    return 0;
}