package com.judge.tools;

import com.judge.dao.ModelSolutionDAO;
import com.judge.dao.ProblemDAO;
import com.judge.dao.TestcaseDAO;
import com.judge.models.ModelSolution;
import com.judge.models.Problem;
import com.judge.models.Testcase;
import com.judge.services.JudgeEngine;
import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class StressTestRunner {
    public static void main(String[] args) throws Exception {
        ProblemDAO problemDAO = new ProblemDAO();
        ModelSolutionDAO solutionDAO = new ModelSolutionDAO();
        TestcaseDAO testcaseDAO = new TestcaseDAO();
        List<Problem> all = problemDAO.getAllProblems();
        if (all.isEmpty()) {
            System.out.println("No problems in DB.");
            return;
        }
        Problem p = null;
        int testCount = 50;
        if (args != null && args.length > 0) {
            try {
                int pid = Integer.parseInt(args[0]);
                for (Problem pp : all)
                    if (pp.getId() == pid) {
                        p = pp;
                        break;
                    }
            } catch (Exception ex) {
            }
        }
        if (p == null)
            p = all.get(0);
        if (args != null && args.length > 1) {
            try {
                testCount = Math.max(1, Integer.parseInt(args[1]));
            } catch (Exception ex) {
                testCount = 50;
            }
        }
        System.out.println("Using problem: " + p.getTitle() + " (id=" + p.getId() + ")");
        List<ModelSolution> sols = solutionDAO.getSolutionsByProblemId(p.getId());
        if (sols.isEmpty()) {
            System.out.println("No solutions for problem.");
            return;
        }
        ModelSolution ref = null;
        ModelSolution cand = null;
        for (ModelSolution s : sols)
            if ("AC".equalsIgnoreCase(s.getExpectedVerdict())) {
                ref = s;
                break;
            }
        if (ref == null)
            ref = sols.get(0);
        for (ModelSolution s : sols) {
            if (s.getId() == ref.getId())
                continue;
            String ce = JudgeEngine.compileRefSolution(s.getSourceCode(), s.getLanguage(), "cand_check");
            if (ce == null) {
                cand = s;
                break;
            }
        }
        if (cand == null) {
            System.out.println("No candidate solution different from reference compiled cleanly; aborting.");
            return;
        }
        System.out.println("Ref id=" + ref.getId() + ", Cand id=" + cand.getId());
        JSONArray arr = generateTestsForProblem(p, Math.min(testCount, 200));
        String e1 = JudgeEngine.compileRefSolution(ref.getSourceCode(), ref.getLanguage(), "ref");
        if (e1 != null) {
            System.out.println("Reference compile error:\n" + e1);
            return;
        }
        String e2 = JudgeEngine.compileRefSolution(cand.getSourceCode(), cand.getLanguage(), "cand");
        if (e2 != null) {
            System.out.println("Candidate compile error:\n" + e2 + "\nTrying to continue by skipping candidate tests.");
            return;
        }
        String valCompileErr = JudgeEngine.compileValidator(p.getValidatorCode(), p.getValidatorLanguage());
        if (valCompileErr != null) {
            System.out.println("Validator compile error:\n" + valCompileErr);
            return;
        }
        List<JSONObject> failures = new ArrayList<>();
        StringBuilder detailedReport = new StringBuilder();
        detailedReport.append("Stress Test Detailed Report\n");
        detailedReport.append("Problem: ").append(p.getTitle()).append(" (id=").append(p.getId()).append(")\n");
        detailedReport.append("Ref id: ").append(ref.getId()).append(" | Cand id: ").append(cand.getId()).append("\n");
        detailedReport.append("Tests requested: ").append(arr.length()).append("\n\n");
        int ran = 0;
        int rejectedByValidator = 0;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject t = arr.getJSONObject(i);
            String inp = t.optString("input", "");
            if (!inp.endsWith("\n"))
                inp += "\n";
            String type = t.optString("type", "");
            String purpose = t.optString("purpose", "");
            ran++;
            detailedReport.append("--- Test #").append(ran).append(" ---\n");
            detailedReport.append("Type: ").append(type).append(" | Purpose: ").append(purpose).append("\n");
            detailedReport.append("Input:\n").append(inp).append("\n");
            String validatorMsg = null;
            if (p.getValidatorCode() != null && !p.getValidatorCode().trim().isEmpty()) {
                validatorMsg = JudgeEngine.executeValidator(p.getValidatorLanguage(), inp);
                if (validatorMsg != null) {
                    detailedReport.append("Validator REJECTED: ").append(validatorMsg).append("\n\n");
                    rejectedByValidator++;
                    continue;
                }
            }
            long sRef = System.nanoTime();
            String exp = JudgeEngine.executeRefSolution(ref.getLanguage(), inp, p.getTimeLimit(), "ref");
            long eRef = System.nanoTime();
            long refMs = (eRef - sRef) / 1_000_000;
            long sCand = System.nanoTime();
            String act = JudgeEngine.executeRefSolution(cand.getLanguage(), inp, p.getTimeLimit(), "cand");
            long eCand = System.nanoTime();
            long candMs = (eCand - sCand) / 1_000_000;
            detailedReport.append("Reference Output (" + refMs + " ms):\n").append(exp).append("\n");
            detailedReport.append("Candidate Output (" + candMs + " ms):\n").append(act).append("\n");
            boolean fail = false;
            if (exp.startsWith("ERROR:")) {
                detailedReport.append("Reference ERROR: ").append(exp).append("\n");
                fail = true;
            }
            if (act.startsWith("ERROR:")) {
                detailedReport.append("Candidate ERROR: ").append(act).append("\n");
                fail = true;
            }
            if (!exp.startsWith("ERROR:") && !act.startsWith("ERROR:") && !exp.trim().equals(act.trim())) {
                detailedReport.append("Mismatch detected.\n");
                fail = true;
            }
            detailedReport.append("\n");
            if (fail) {
                JSONObject failj = new JSONObject();
                failj.put("input", inp);
                failj.put("exp", exp);
                failj.put("act", act);
                failj.put("type", type);
                failj.put("purpose", purpose);
                failures.add(failj);
            }
        }
        System.out.println("Failures: " + failures.size());
        if (!failures.isEmpty()) {
            int added = 0;
            for (JSONObject f : failures) {
                String inp = f.getString("input");
                String exp = f.getString("exp");
                Testcase tc = new Testcase(0, p.getId(), inp, exp, true, true, "[StressRunner]");
                if (testcaseDAO.addTestcase(tc))
                    added++;
            }
            detailedReport.append("Saved ").append(added).append(" failing testcases to DB.\n");
            System.out.println("Saved " + added + " failing testcases to DB.");
        }
        String reportDir = System.getProperty("user.dir") + "/temp_judge/stress_reports";
        Files.createDirectories(Paths.get(reportDir));
        String path = reportDir + "/stress_runner_" + System.currentTimeMillis() + ".txt";
        detailedReport.append("Summary:\n");
        detailedReport.append("Total tests run: ").append(ran).append("\n");
        detailedReport.append("Rejected by validator: ").append(0).append("\n");
        detailedReport.append("Failures recorded: ").append(failures.size()).append("\n");
        Files.writeString(Paths.get(path), detailedReport.toString());
        System.out.println("Report written to: " + path);
        com.judge.database.Database.close();
    }

    private static JSONArray generateTestsForProblem(Problem p, int count) {
        JSONArray arr = new JSONArray();
        java.util.Random rnd = new java.util.Random();
        String text = p == null ? "" : (p.getContentText() == null ? "" : p.getContentText());
        int maxN = 100;
        int maxVal = 1000;
        int maxStr = 100;
        boolean isArray = false, isMatrix = false, isFloat = false, isPair = false, isString = false;
        String lower = text.toLowerCase();
        if (lower.contains("array") || lower.contains("sequence") || lower.contains("elements"))
            isArray = true;
        if (lower.contains("matrix") || (lower.contains("rows") && lower.contains("columns"))
                || lower.contains("m x n"))
            isMatrix = true;
        if (lower.contains("float") || lower.contains("double") || lower.contains("precision") || lower.contains("eps"))
            isFloat = true;
        if (lower.contains("two integers") || lower.contains("two numbers"))
            isPair = true;
        if (lower.contains("string") || lower.contains("chuỗi") || lower.contains("chuoi") || lower.contains("xâu"))
            isString = true;
        boolean needTwoStrings = false;
        if (lower.contains("s and t") || lower.contains("s,t") || lower.contains("two strings")
                || (lower.contains("string s") && lower.contains("string t")) || lower.contains("read two strings")
                || (lower.contains("two lines") && lower.contains("string"))
                || lower.contains("s và t") || lower.contains("hai chuỗi") || lower.contains("chuỗi s")
                || lower.contains("chuỗi t") || (lower.contains("chuỗi") && lower.contains(" t"))) {
            needTwoStrings = true;
        }
        try {
            java.util.regex.Pattern p1 = java.util.regex.Pattern.compile("n\\s*(<=|<|≤)\\s*([0-9eE\\^\\+\\-]+)");
            java.util.regex.Matcher m1 = p1.matcher(text);
            if (m1.find())
                maxN = Math.min(parseNumApprox(m1.group(2)), 1000000);
            java.util.regex.Pattern p2 = java.util.regex.Pattern.compile("(<=|≤)\\s*([0-9eE\\^\\+\\-]+)");
            java.util.regex.Matcher m2 = p2.matcher(text);
            if (m2.find())
                maxVal = Math.min(parseNumApprox(m2.group(2)), 1000000000);
            java.util.regex.Pattern p3 = java.util.regex.Pattern
                    .compile("(len\\(|length|\\|s\\|)\\s*[^\\)]*?(<=|≤)\\s*([0-9]+)");
            java.util.regex.Matcher m3 = p3.matcher(text);
            if (m3.find())
                maxStr = Math.min(Integer.parseInt(m3.group(3)), 100000);
        } catch (Exception ex) {
        }
        int smallN = Math.max(1, Math.min(20, maxN));
        int bigN = Math.min(maxN, Math.max(50, Math.min(1000, maxN)));
        for (int i = 0; i < count; i++) {
            JSONObject o = new JSONObject();
            String inp = "";
            String type = "auto";
            String purpose = "fallback";
            if (isMatrix) {
                int r = 1 + rnd.nextInt(Math.min(5, smallN));
                int c = 1 + rnd.nextInt(Math.min(5, smallN));
                if (i == count - 1)
                    c = Math.min(bigN, c + 20);
                StringBuilder sb = new StringBuilder();
                sb.append(r).append(' ').append(c).append('\n');
                for (int rr = 0; rr < r; rr++) {
                    for (int cc = 0; cc < c; cc++)
                        sb.append(rnd.nextInt(Math.min(maxVal, 1000))).append(cc == c - 1 ? '\n' : ' ');
                }
                inp = sb.toString();
                type = "matrix";
                purpose = "matrix fallback";
            } else if (isArray) {
                int n = 1 + rnd.nextInt(smallN);
                if (i == count - 1)
                    n = Math.min(bigN, Math.max(n, smallN * 5));
                StringBuilder sb = new StringBuilder();
                sb.append(n).append('\n');
                for (int j = 0; j < n; j++)
                    sb.append(rnd.nextInt(2 * Math.max(1, maxVal)) - maxVal).append(j == n - 1 ? '\n' : ' ');
                inp = sb.toString();
                type = "array";
                purpose = "array fallback";
            } else if (isFloat) {
                int n = 1 + rnd.nextInt(Math.min(8, smallN));
                StringBuilder sb = new StringBuilder();
                sb.append(n).append('\n');
                for (int j = 0; j < n; j++)
                    sb.append(String.format("%.6f", rnd.nextDouble() * maxVal - maxVal / 2.0))
                            .append(j == n - 1 ? '\n' : ' ');
                inp = sb.toString();
                type = "float";
                purpose = "float fallback";
            } else if (isPair) {
                int a = rnd.nextInt(Math.min(1000, maxVal)) - maxVal / 2;
                int b = rnd.nextInt(Math.min(1000, maxVal)) - maxVal / 2;
                inp = a + " " + b + "\n";
                type = "pair";
                purpose = "pair fallback";
            } else if (isString) {
                int len = 1 + rnd.nextInt(Math.min(maxStr, Math.max(1, smallN * 5)));
                if (len > 2000)
                    len = 2000;
                StringBuilder sb = new StringBuilder();
                if (needTwoStrings) {
                    int len2 = Math.max(1, Math.min(len, Math.max(1, len - rnd.nextInt(Math.min(10, len)))));
                    for (int j = 0; j < len; j++)
                        sb.append((char) ('a' + rnd.nextInt(26)));
                    sb.append('\n');
                    for (int j = 0; j < len2; j++)
                        sb.append((char) ('a' + rnd.nextInt(26)));
                    sb.append('\n');
                    inp = sb.toString();
                    type = "string_pair";
                    purpose = "string fallback";
                } else {
                    for (int j = 0; j < len; j++)
                        sb.append((char) ('a' + rnd.nextInt(26)));
                    sb.append('\n');
                    inp = sb.toString();
                    type = "string";
                    purpose = "string fallback";
                }
            } else {
                int pick = rnd.nextInt(3);
                if (pick == 0)
                    inp = (1 + rnd.nextInt(smallN)) + "\n";
                else {
                    int n = 1 + rnd.nextInt(Math.min(8, smallN));
                    StringBuilder sb = new StringBuilder();
                    sb.append(n).append('\n');
                    for (int j = 0; j < n; j++)
                        sb.append(rnd.nextInt(Math.min(1000, maxVal))).append(j == n - 1 ? '\n' : ' ');
                    inp = sb.toString();
                }
            }
            o.put("input", inp);
            o.put("type", type);
            o.put("purpose", purpose);
            arr.put(o);
        }
        return arr;
    }

    private static int parseNumApprox(String s) {
        if (s == null)
            return 100;
        s = s.replaceAll("\\s+", "");
        try {
            if (s.contains("^")) {
                String[] parts = s.split("\\^");
                long base = Long.parseLong(parts[0]);
                long exp = Long.parseLong(parts[1]);
                double v = Math.pow(base, exp);
                if (v > Integer.MAX_VALUE)
                    return Integer.MAX_VALUE;
                return (int) v;
            }
            if (s.toLowerCase().contains("e"))
                return (int) Double.parseDouble(s);
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception ex) {
            return 100;
        }
    }
}
