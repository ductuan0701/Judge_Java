package com.judge.tools;

import com.judge.services.JudgeEngine;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class PipelineTester {
    public static void main(String[] args) throws Exception {
        String base = System.getProperty("user.dir") + "/test_samples/";
        String[] names = new String[]{"ac.cpp","tle.cpp","re.cpp","wa.cpp"};
        String[] tags = new String[]{"ac_sample","tle_sample","re_sample","wa_sample"};

        List<String> inputs = new ArrayList<>();
        // small example
        inputs.add("5 9\n1 4 5 2 3\n");
        // RE trigger (a[0]=0)
        inputs.add("3 5\n0 2 3\n");
        // WA trigger
        inputs.add("4 9\n1 2 7 8\n");
        // big for TLE
        StringBuilder big = new StringBuilder();
        int N = 50000; // moderate large to test naive
        big.append(N).append(" 1000000000\n");
        for (int i = 0; i < N; i++) { big.append(1).append(i == N-1?"\n":" "); }
        inputs.add(big.toString());

        for (int i = 0; i < names.length; i++) {
            String path = base + names[i];
            System.out.println("--- Test file: " + names[i] + " tag=" + tags[i] + " ---");
            String src = Files.readString(Paths.get(path));
            String lang = "C++";
            String compErr = JudgeEngine.compileRefSolution(src, "C++", tags[i]);
            if (compErr != null) {
                System.out.println("Compile error:\n" + compErr);
                continue;
            }
            for (int j = 0; j < inputs.size(); j++) {
                String input = inputs.get(j);
                System.out.println("Input #" + (j+1) + ": len=" + input.length());
                String out = JudgeEngine.executeRefSolution("C++", input, 1000, tags[i]);
                System.out.println("Result: ");
                if (out == null) System.out.println("<null>"); else {
                    String s = out.replaceAll("\n$","\\n");
                    if (s.length() > 400) s = s.substring(0,400) + "...";
                    System.out.println(s);
                }
                System.out.println("----");
            }
        }

        System.out.println("PipelineTester finished.");
        com.judge.database.Database.close();
    }
}
