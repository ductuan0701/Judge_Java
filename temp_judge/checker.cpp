#include <iostream>
#include <fstream>
#include <string>

using namespace std;

int main(int argc, char* argv[]) {
    if (argc < 4) return 1;

    ifstream f_user(argv[2]);
    ifstream f_ans(argv[3]);

    if (!f_user.is_open() || !f_ans.is_open()) {
        return 1;
    }

    string s_user, s_ans;
    
    // Read the first token from user output and correct answer
    bool has_user = (f_user >> s_user);
    bool has_ans = (f_ans >> s_ans);

    if (!has_user) {
        cout << "WA" << endl;
        return 0;
    }

    if (has_ans && s_user == s_ans) {
        // Optional: Check if there's any extra significant output
        string extra;
        if (f_user >> extra) {
            // Depending on strictness, extra content might be WA. 
            // In most CP systems, as long as the first answer is correct, it's AC.
            cout << "AC" << endl;
        } else {
            cout << "AC" << endl;
        }
    } else {
        cout << "WA" << endl;
    }

    f_user.close();
    f_ans.close();
    return 0;
}