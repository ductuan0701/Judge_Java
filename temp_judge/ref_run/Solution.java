import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Solution { // Class name can be Solution or Main

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt();
        scanner.close();

        List<Integer> result = new ArrayList<>();

        // Generate N/2 pairs of (i, -i)
        // These pairs sum to 0.
        for (int i = 1; i <= N / 2; i++) {
            result.add(i);
            result.add(-i);
        }

        // If N is odd, we need one more number to reach N elements.
        // Adding 0 maintains the sum of 0 and is distinct from positive/negative integers.
        if (N % 2 != 0) {
            result.add(0);
        }

        // Print the generated numbers, separated by spaces.
        for (int i = 0; i < result.size(); i++) {
            System.out.print(result.get(i) + (i == result.size() - 1 ? "" : " "));
        }
        System.out.println(); // Print a new line at the end
    }
}
