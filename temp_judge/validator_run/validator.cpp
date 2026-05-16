#include <iostream>  // For std::cin, std::cerr, std::endl
#include <string>    // For std::string, std::getline, std::to_string
#include <limits>    // For std::numeric_limits
#include <cctype>    // For std::isspace
#include <cstdlib>   // For exit

// Helper function to report error message to stderr and exit with non-zero code
void error(const std::string& msg) {
    std::cerr << "Validator Error: " << msg << std::endl;
    exit(1);
}

// Function to check for extra non-whitespace characters on the current line.
// If extra data is found, it reports an error.
// Otherwise, it consumes the rest of the line (including the newline character if present).
void check_line_end(const std::string& line_description) {
    // Peek at the next character in the input stream
    int next_char_peeked = std::cin.peek();

    // If EOF is immediately after the expected values, it's considered valid for the line end.
    if (next_char_peeked == EOF) {
        return;
    }

    // If the next character is not a newline, there might be extra data or trailing whitespace.
    if (next_char_peeked != '\n') {
        std::string line_remainder;
        // Read the rest of the current line into line_remainder
        std::getline(std::cin, line_remainder);

        // Check if line_remainder contains any non-whitespace characters.
        // std::string::npos indicates no such character was found.
        if (line_remainder.find_first_not_of(" \t\r") != std::string::npos) {
            error("Extra data found on " + line_description + " after expected values.");
        }
        // If it's only whitespace, it's considered valid. `getline` already consumed the newline.
    } else {
        // If the next character is a newline, consume it to move to the next line.
        std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
    }
}


int main() {
    // Optimize C++ standard streams for competitive programming (faster I/O)
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    long long N_ll, M_ll, S_ll; // Use long long for reading to safely check against integer limits

    // --- Read and validate N, M, S on the first line ---
    if (!(std::cin >> N_ll >> M_ll >> S_ll)) {
        // Check if the failure was due to unexpected EOF or format error
        if (std::cin.eof()) {
            error("Unexpected end of file while reading N, M, S. Input is empty or incomplete.");
        } else {
            error("Failed to read N, M, S from the first line. Incorrect format or non-integer input.");
        }
    }

    // Validate ranges for N, M, S as per problem statement
    if (N_ll < 1 || N_ll > 100000) {
        error("N (" + std::to_string(N_ll) + ") is out of range [1, 10^5].");
    }
    int N = static_cast<int>(N_ll); // Cast to int after validation, as per problem's implied type

    if (M_ll < 1 || M_ll > 200000) {
        error("M (" + std::to_string(M_ll) + ") is out of range [1, 2*10^5].");
    }
    int M = static_cast<int>(M_ll); // Cast to int

    if (S_ll < 1 || S_ll > N) {
        error("S (" + std::to_string(S_ll) + ") is out of range [1, N (" + std::to_string(N) + ")].");
    }
    // S is not explicitly needed later, so no need to store as int.

    // Check for any extraneous data on the first line after N, M, S
    check_line_end("the first line (N M S)");

    // --- Read and validate M edge lines ---
    for (int i = 0; i < M; ++i) {
        long long u_ll, v_ll, w_ll;

        if (!(std::cin >> u_ll >> v_ll >> w_ll)) {
            // If we failed to read an edge, determine if it's EOF or a format error
            if (std::cin.eof()) {
                error("Unexpected end of file while reading edge " + std::to_string(i + 1) + ". Expected " + std::to_string(M) + " edges.");
            } else {
                error("Failed to read u, v, w for edge " + std::to_string(i + 1) + ". Incorrect format or non-integer input.");
            }
        }

        // Validate ranges for u, v, w as per problem statement
        if (u_ll < 1 || u_ll > N) {
            error("u (" + std::to_string(u_ll) + ") for edge " + std::to_string(i + 1) + " is out of range [1, N (" + std::to_string(N) + ")].");
        }

        if (v_ll < 1 || v_ll > N) {
            error("v (" + std::to_string(v_ll) + ") for edge " + std::to_string(i + 1) + " is out of range [1, N (" + std::to_string(N) + ")].");
        }

        if (w_ll < 0 || w_ll > 1000000000) { // 10^9
            error("w (" + std::to_string(w_ll) + ") for edge " + std::to_string(i + 1) + " is out of range [0, 10^9].");
        }

        // Check for any extraneous data on the current edge line
        check_line_end("edge line " + std::to_string(i + 1));
    }

    // --- Final EOF check ---
    // After all N, M, S and M edges have been successfully read and validated,
    // there should be no more non-whitespace data left in the input stream.
    // Loop through any remaining lines; if any non-whitespace character is found, it's an error.
    std::string remaining_line;
    while (std::getline(std::cin, remaining_line)) {
        if (remaining_line.find_first_not_of(" \t\r") != std::string::npos) {
            error("Extra data found at the end of the file after all expected input lines.");
        }
    }

    // If all checks pass and program reaches here, the input is valid.
    // Exit with code 0 as required for a valid input.
    return 0;
}