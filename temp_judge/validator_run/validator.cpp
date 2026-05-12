#include <iostream> // For std::cin, std::cerr, std::endl
#include <string>   // For std::string, std::getline
#include <sstream>  // For std::stringstream
#include <cstdlib>  // For exit() if preferred, but return is also fine for main

int main() {
    // Tối ưu hóa I/O cho C++
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    std::string line;

    // --- 1. Đọc và kiểm tra N ---
    // Đảm bảo dòng đầu tiên có thể đọc được
    if (!std::getline(std::cin, line)) {
        std::cerr << "Error: Input is empty or the line for N is missing." << std::endl;
        return 1;
    }

    std::stringstream ss_n(line);
    long long n_val; // Sử dụng long long để đọc N, đề phòng giá trị lớn hơn int có thể xảy ra trong các ràng buộc khác, sau đó kiểm tra giới hạn
    char extra_char; // Dùng để kiểm tra có ký tự thừa sau số N không

    // Cố gắng đọc N
    if (!(ss_n >> n_val)) {
        std::cerr << "Error: First line must contain a single integer N. Failed to parse N." << std::endl;
        return 1;
    }
    // Kiểm tra xem có ký tự nào khác sau N trên cùng dòng không
    if (ss_n >> extra_char) {
        std::cerr << "Error: First line must contain a single integer N. Found extra characters after N." << std::endl;
        return 1;
    }

    // Kiểm tra ràng buộc của N
    if (n_val < 1 || n_val > 100000) {
        std::cerr << "Error: N is out of range [1, 100000]. Found N=" << n_val << std::endl;
        return 1;
    }
    int N = static_cast<int>(n_val); // N hợp lệ, có thể lưu vào int

    // --- 2. Đọc và kiểm tra dãy A ---
    // Đảm bảo dòng thứ hai có thể đọc được
    if (!std::getline(std::cin, line)) {
        std::cerr << "Error: Second line (array A) is missing." << std::endl;
        return 1;
    }

    std::stringstream ss_a(line);
    for (int i = 0; i < N; ++i) {
        long long a_val; // Sử dụng long long để đọc A[i], đề phòng giá trị lớn hơn int
        if (!(ss_a >> a_val)) {
            // Nếu không đọc được số, có thể do không đủ phần tử hoặc định dạng sai
            std::cerr << "Error: Not enough elements in array A, or invalid number format at position " << i + 1 << ". Expected " << N << " elements." << std::endl;
            return 1;
        }
        // Kiểm tra ràng buộc của A[i]
        if (a_val < 1 || a_val > 1000000000) {
            std::cerr << "Error: A[" << i + 1 << "] is out of range [1, 1000000000]. Found A[" << i + 1 << "]=" << a_val << std::endl;
            return 1;
        }
    }

    // Sau khi đọc N phần tử, kiểm tra xem có phần tử thừa nào trên dòng không
    if (ss_a >> extra_char) {
        std::cerr << "Error: Too many elements in array A. Expected " << N << " elements." << std::endl;
        return 1;
    }

    // --- 3. Kiểm tra không còn dòng nào khác ---
    // Nếu có thể đọc thêm một dòng sau khi đã đọc N và A, tức là có dữ liệu thừa
    if (std::getline(std::cin, line)) {
        std::cerr << "Error: Extra lines found after input. Content of first extra line: \"" << line << "\"" << std::endl;
        return 1;
    }

    // Nếu tất cả các kiểm tra đều vượt qua, input hợp lệ
    return 0;
}