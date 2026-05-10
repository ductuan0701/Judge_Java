#include <iostream>
#include <vector>
#include <queue>
#include <string>

using namespace std;

struct State {
    int r, c, dist;
    string path;
};

int main() {
    ios_base::sync_with_stdio(false);
    cin.tie(NULL);

    int n, m;
    if (!(cin >> n >> m)) return 0;

    vector<vector<int>> grid(n, vector<int>(m));
    for (int i = 0; i < n; ++i) {
        for (int j = 0; j < m; ++j) {
            cin >> grid[i][j];
        }
    }

    if (grid[0][0] == 1 || grid[n - 1][m - 1] == 1) {
        cout << -1 << "\n";
        return 0;
    }

    queue<State> q;
    vector<vector<bool>> visited(n, vector<bool>(m, false));

    q.push({0, 0, 0, ""});
    visited[0][0] = true;

    int dx[] = {0, 1, 0, -1};
    int dy[] = {1, 0, -1, 0};
    char dirChar[] = {'R', 'D', 'L', 'U'};

    while (!q.empty()) {
        State curr = q.front();
        q.pop();

        if (curr.r == n - 1 && curr.c == m - 1) {
            cout << curr.path << "\n";
            return 0;
        }

        for (int i = 0; i < 4; ++i) {
            int nr = curr.r + dx[i];
            int nc = curr.c + dy[i];

            if (nr >= 0 && nr < n && nc >= 0 && nc < m && grid[nr][nc] == 0 && !visited[nr][nc]) {
                visited[nr][nc] = true;
                q.push({nr, nc, curr.dist + 1, curr.path + dirChar[i]});
            }
        }
    }

    cout << -1 << "\n";
    return 0;
}
