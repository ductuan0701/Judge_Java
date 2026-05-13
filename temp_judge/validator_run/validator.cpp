#include <iostream>

/**
 * Problem: Maximum Subarray Sum (XYZ Technology Group)
 * Constraints:
 * 1 <= N <= 100000
 * -1000000000 <= A[i] <= 1000000000
 */

int main() {
    // Optimize I/O
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    long long n;
    // Check if N exists and is a valid integer
    if (!(std::cin >> n)) {
        std::cerr << "Validation Error: Could not read N or N is not an integer." << std::endl;
        return 1;
    }

    // Check constraints for N
    if (n < 1 || n > 100000) {
        std::cerr << "Validation Error: N (" << n << ") is out of bounds [1, 100000]." << std::endl;
        return 2;
    }

    // Check constraints for each A[i]
    for (int i = 1; i <= n; ++i) {
        long long a;
        if (!(std::cin >> a)) {
            std::cerr << "Validation Error: Failed to read element at position " << i << "." << std::endl;
            return 3;
        }
        if (a < -1000000000LL || a > 1000000000LL) {
            std::cerr << "Validation Error: A[" << i << "] (" << a << ") is out of bounds [-10^9, 10^9]." << std::endl;
            return 4;
        }
    }

    // Check if there is any trailing data after N elements
    char extra;
    if (std::cin >> extra) {
        std::cerr << "Validation Error: Extra characters found after the expected " << n << " elements." << std::endl;
        return 5;
    }

    // Input is valid
    return 0;
}