#include <iostream>   // For std::cout, std::cerr, std::endl
#include <fstream>    // For std::ifstream
#include <vector>     // For std::vector
#include <string>     // For std::string, std::getline, std::stoll
#include <algorithm>  // For std::max
#include <stdexcept>  // For std::exception from stoll

// Function to trim leading/trailing whitespace from a string
std::string trim(const std::string& str) {
    size_t first = str.find_first_not_of(" \t\n\r");
    if (std::string::npos == first) {
        return ""; // If all whitespace, return empty string
    }
    size_t last = str.find_last_not_of(" \t\n\r");
    return str.substr(first, (last - first + 1));
}

int main(int argc, char* argv[]) {
    // Check if correct number of arguments are provided
    if (argc != 4) {
        std::cerr << "Usage: " << argv[0] << " <input_file> <output_file> <answer_file>" << std::endl;
        return 1; // Indicate checker internal error
    }

    // Open input, contestant's output, and judge's answer files
    std::ifstream inputFile(argv[1]);
    std::ifstream outputFile(argv[2]);
    std::ifstream answerFile(argv[3]);

    // Check if files were opened successfully
    if (!inputFile.is_open()) {
        std::cerr << "Error: Could not open input file " << argv[1] << std::endl;
        std::cout << "WA" << std::endl; // Report WA if input file missing, as contestant cannot run.
        return 1;
    }
    if (!outputFile.is_open()) {
        std::cerr << "Error: Could not open output file " << argv[2] << std::endl;
        std::cout << "WA" << std::endl; // Report WA if output file missing.
        return 1;
    }
    // Although we calculate the answer, checking the answer file ensures environment completeness.
    if (!answerFile.is_open()) {
        std::cerr << "Error: Could not open answer file " << argv[3] << std::endl;
        std::cout << "WA" << std::endl; // Report WA if answer file missing.
        return 1;
    }

    // --- 1. Read input and calculate the correct answer using Kadane's Algorithm ---
    int N;
    if (!(inputFile >> N)) {
        // Failed to read N from input file (e.g., empty or malformed)
        std::cerr << "Error: Failed to read N from input file." << std::endl;
        std::cout << "WA" << std::endl; // Treat as WA as input format is incorrect.
        return 0; // Exit with 0 for contestant WA.
    }

    std::vector<long long> A(N);
    for (int i = 0; i < N; ++i) {
        if (!(inputFile >> A[i])) {
            // Failed to read an element of A
            std::cerr << "Error: Failed to read A[" << i << "] from input file." << std::endl;
            std::cout << "WA" << std::endl;
            return 0;
        }
    }
    inputFile.close(); // Close input file after reading

    // Kadane's Algorithm to find the maximum subarray sum
    // Constraints: 1 <= N <= 100000, so A[0] always exists.
    long long max_so_far = A[0];
    long long current_max_ending_here = A[0];

    for (int i = 1; i < N; ++i) {
        current_max_ending_here = std::max(A[i], current_max_ending_here + A[i]);
        max_so_far = std::max(max_so_far, current_max_ending_here);
    }
    long long correct_answer = max_so_far;

    // --- 2. Read contestant's output ---
    std::string contestantOutputLine;
    // Read the entire line to handle potential extra whitespace
    if (!std::getline(outputFile, contestantOutputLine)) {
        // Output file is empty or cannot be read
        std::cout << "WA" << std::endl;
        return 0;
    }
    outputFile.close(); // Close contestant's output file

    contestantOutputLine = trim(contestantOutputLine); // Trim whitespace

    long long contestant_output_val;
    try {
        contestant_output_val = std::stoll(contestantOutputLine);
    } catch (const std::exception& e) {
        // Contestant's output is not a valid number (e.g., "abc", empty string after trim)
        std::cerr << "Error: Contestant's output is not a valid number: '" << contestantOutputLine << "'" << std::endl;
        std::cout << "WA" << std::endl;
        return 0;
    }

    // --- 3. Read judge's answer file (for consistency check) ---
    // This step is primarily for verifying the judge's test data integrity
    // rather than directly for grading the contestant.
    std::string judgeAnswerLine;
    if (!std::getline(answerFile, judgeAnswerLine)) {
        std::cerr << "Error: Failed to read from judge's answer file " << argv[3] << "." << std::endl;
        std::cout << "WA" << std::endl; // Treat as system error leading to WA.
        return 1;
    }
    answerFile.close(); // Close judge's answer file

    judgeAnswerLine = trim(judgeAnswerLine);

    long long judge_answer_val;
    try {
        judge_answer_val = std::stoll(judgeAnswerLine);
    } catch (const std::exception& e) {
        std::cerr << "Error: Judge's answer file contains invalid number: '" << judgeAnswerLine << "'" << std::endl;
        std::cout << "WA" << std::endl; // Treat as system error leading to WA.
        return 1;
    }

    // Consistency check: The answer calculated by the checker should match the provided answer file.
    // If they don't, it indicates an issue with the checker's logic or the test case generation.
    if (correct_answer != judge_answer_val) {
        std::cerr << "Internal Checker Error: Computed answer (" << correct_answer
                  << ") does not match judge's answer file (" << judge_answer_val << ")." << std::endl;
        std::cout << "WA" << std::endl; // Report as WA, as this is an internal failure that impacts scoring.
        return 1;
    }

    // --- 4. Compare contestant's output with the correct answer ---
    if (contestant_output_val == correct_answer) {
        std::cout << "AC" << std::endl;
    } else {
        std::cout << "WA" << std::endl;
    }

    return 0; // Successful execution of checker (regardless of AC/WA for contestant)
}