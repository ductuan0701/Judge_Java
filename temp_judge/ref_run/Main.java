import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextLine()) return;
        String s = sc.nextLine();
        if (!sc.hasNextLine()) {
            System.out.println(s.length());
            return;
        }
        String t = sc.nextLine();

        int n = s.length();
        int m = t.length();

        // dp[i][j] represents the edit distance between s[0...i-1] and t[0...j-1]
        int[][] dp = new int[n + 1][m + 1];

        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= m; j++) {
                if (i == 0) {
                    dp[i][j] = j; // All characters of T are inserted
                } else if (j == 0) {
                    dp[i][j] = i; // All characters of S are deleted
                } else if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1]; // Characters match, no operation needed
                } else {
                    // Min of Replace, Insert, Delete
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], 
                                   Math.min(dp[i][j - 1], dp[i - 1][j]));
                }
            }
        }

        System.out.println(dp[n][m]);
        sc.close();
    }
}

// Thuat toan: Quy hoach dong (Levenshtein Distance)
// Do phuc tap thoi gian: O(N * M)
// Do phuc tap khong gian: O(N * M)
