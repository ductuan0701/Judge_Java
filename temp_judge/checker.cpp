#include <iostream>
#include <fstream>
#include <string>
#include <algorithm>

using namespace std;

string normalize(string s) {
    while (!s.empty() && (s.back() == '\r' || s.back() == '\n' || s.back() == ' ')) s.pop_back();
    size_t start = s.find_first_not_of(" \t\n\r");
    if (start == string::npos) return "";
    s = s.substr(start);
    for (char &c : s) c = toupper(c);
    return s;
}

int main(int argc, char* argv[]) {
    if (argc < 4) return 1;

    ifstream user_file(argv[2]);
    ifstream ans_file(argv[3]);

    string user_out, ans_out;
    
    if (!(user_file >> user_out)) {
        cout << "WA" << endl;
        return 0;
    }

    ans_file >> ans_out;

    if (normalize(user_out) == normalize(ans_out)) {
        // Check for extra unexpected output
        string extra;
        if (user_file >> extra) {
            cout << "WA" << endl;
        } else {
            cout << "AC" << endl;
        }
    } else {
        cout << "WA" << endl;
    }

    return 0;
}