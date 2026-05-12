package com.judge.services;

import com.judge.models.ModelSolution;
import com.judge.models.Problem;
import com.judge.models.SolutionResult;
import com.judge.models.Testcase;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

public class JudgeEngine {

    // Sử dụng đường dẫn tuyệt đối trong thư mục user home để tránh lỗi relative path
    private static final String TEMP_DIR = System.getProperty("user.dir") + File.separator + "temp_judge";
    private static boolean USE_DOCKER = false;

    static {
        try (InputStream is = JudgeEngine.class.getResourceAsStream("/config.properties")) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                USE_DOCKER = "true".equalsIgnoreCase(props.getProperty("judge.use_docker_sandbox", "false"));
            }
        } catch (Exception e) {
            System.err.println("⚠ Failed to load JudgeEngine config.");
        }
    }

    public static List<SolutionResult> evaluate(Problem problem, ModelSolution solution, List<Testcase> testcases) {
        List<SolutionResult> results = new ArrayList<>();
        File dir = new File(TEMP_DIR);
        if (!dir.exists()) dir.mkdirs();

        String lang = solution.getLanguage().toLowerCase();
        String srcFileName = "";
        String exeName = "solution";
        
        // 1. Ghi mã nguồn ra file
        if (lang.equals("c++")) {
            srcFileName = "solution.cpp";
        } else if (lang.equals("python")) {
            srcFileName = "solution.py";
        } else if (lang.equals("java")) {
            // If the Java source declares a public class, use that as filename
            String src = solution.getSourceCode();
            String className = "Main";
            try {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("public\\s+class\\s+(\\w+)").matcher(src);
                if (m.find()) className = m.group(1);
            } catch (Exception e) { }
            srcFileName = className + ".java";
        }

        File srcFile = new File(dir, srcFileName);
        try {
            Files.writeString(srcFile.toPath(), solution.getSourceCode());
        } catch (IOException e) {
            results.add(createErrorResult(solution.getId(), "Lỗi hệ thống: Không thể tạo file mã nguồn."));
            return results;
        }

        // 2. Biên dịch (nếu cần)
        String compileError = compile(lang, srcFileName, exeName, dir);
        if (compileError != null) {
            results.add(createErrorResult(solution.getId(), compileError));
            return results;
        }

        // 3. Chuẩn bị Checker (Nếu bài toán có Custom Checker)
        boolean hasChecker = problem.getCheckerCode() != null && !problem.getCheckerCode().trim().isEmpty();
        String checkerExeName = "checker";
        if (hasChecker) {
            String checkerError = prepareChecker(problem, checkerExeName, dir);
            if (checkerError != null) {
                results.add(createErrorResult(solution.getId(), checkerError));
                return results;
            }
        }

        // 4. Chạy từng Testcase
        for (Testcase tc : testcases) {
            SolutionResult result = runSingleTestcase(tc, solution, problem, lang, srcFileName, exeName, 
                                                       hasChecker, checkerExeName, dir);
            results.add(result);
        }

        return results;
    }

    /**
     * Biên dịch mã nguồn. Trả về null nếu thành công, chuỗi lỗi nếu thất bại.
     */
    private static String compile(String lang, String srcFileName, String exeName, File dir) {
        if (lang.equals("c++")) {
            return runCompiler(new String[]{"g++", srcFileName, "-o", exeName, "-std=c++17"}, dir, "g++");
        } else if (lang.equals("java")) {
            return runCompiler(new String[]{"javac", srcFileName}, dir, "javac");
        }
        // Python không cần biên dịch
        return null;
    }

    private static String runCompiler(String[] command, File dir, String compilerName) {
        try {
            Process p = new ProcessBuilder(command)
                    .directory(dir)
                    .redirectErrorStream(true)
                    .start();
            if (!p.waitFor(15, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return "Compile Error: Trình biên dịch " + compilerName + " bị treo (timeout).";
            }
            if (p.exitValue() != 0) {
                String error = new String(p.getInputStream().readAllBytes());
                return "Compile Error:\n" + error;
            }
        } catch (Exception e) {
            return "Compile Error: Không tìm thấy " + compilerName + ". Hãy chắc chắn đã cài đặt và thêm vào PATH.";
        }
        return null;
    }

    /**
     * Chuẩn bị Custom Checker: ghi file và biên dịch nếu cần.
     */
    private static String prepareChecker(Problem problem, String checkerExeName, File dir) {
        String checkerLang = problem.getCheckerLanguage().toLowerCase();
        String checkerSrcName = checkerLang.equals("c++") ? "checker.cpp" : "checker.py";
        File checkerFile = new File(dir, checkerSrcName);
        try {
            Files.writeString(checkerFile.toPath(), problem.getCheckerCode());
            if (checkerLang.equals("c++")) {
                String err = runCompiler(new String[]{"g++", checkerSrcName, "-o", checkerExeName, "-std=c++17"}, dir, "g++ (checker)");
                if (err != null) return err;
            }
        } catch (Exception e) {
            return "Lỗi hệ thống: Không thể tạo file Checker.";
        }
        return null;
    }

    /**
     * Chạy một testcase và trả về kết quả.
     */
    private static SolutionResult runSingleTestcase(Testcase tc, ModelSolution solution, Problem problem,
                                                     String lang, String srcFileName, String exeName,
                                                     boolean hasChecker, String checkerExeName, File dir) {
        File inFile = new File(dir, "input.txt");
        File outFile = new File(dir, "output.txt");
        File expFile = new File(dir, "expected.txt");
        File errFile = new File(dir, "error.txt");

        // Xoá output cũ để tránh đọc nhầm nếu code mới crash
        if (outFile.exists()) outFile.delete();
        if (errFile.exists()) errFile.delete();

        try {
            Files.writeString(inFile.toPath(), tc.getInputData() == null ? "" : tc.getInputData());
            Files.writeString(expFile.toPath(), tc.getExpectedOutput() == null ? "" : tc.getExpectedOutput());
        } catch (IOException e) {
            return new SolutionResult(0, solution.getId(), tc.getId(), "RE", 0, 0, "Lỗi hệ thống: Không thể ghi file input/expected.");
        }

        ProcessBuilder pb = new ProcessBuilder();
        pb.directory(dir);
        pb.redirectInput(inFile);
        pb.redirectOutput(outFile);
        pb.redirectError(errFile); // Tách stderr ra riêng để phân biệt RE vs WA chính xác

        if (USE_DOCKER) {
            String absDir = dir.getAbsolutePath();
            if (lang.equals("c++")) {
                pb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "gcc:latest", "./" + exeName);
            } else if (lang.equals("python")) {
                pb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "python:3.9-slim", "python3", srcFileName);
            } else if (lang.equals("java")) {
                // when running in docker, try to detect class to run by scanning .class files
                String classToRun = detectClassToRun(dir);
                pb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "openjdk:17-slim", "java", "-cp", ".", classToRun);
            }
        } else {
            if (lang.equals("c++")) {
                pb.command("./" + exeName);
            } else if (lang.equals("python")) {
                pb.command("python3", srcFileName);
            } else if (lang.equals("java")) {
                String classToRun = detectClassToRun(dir);
                pb.command("java", "-cp", ".", classToRun);
            }
        }

        long startTime = System.currentTimeMillis();
        try {
            Process process = pb.start();
            boolean finished = process.waitFor(problem.getTimeLimit(), TimeUnit.MILLISECONDS);
            long execTime = System.currentTimeMillis() - startTime;

            if (!finished) {
                process.destroyForcibly();
                process.waitFor(500, TimeUnit.MILLISECONDS); // Chờ process thực sự tắt
                return new SolutionResult(0, solution.getId(), tc.getId(), "TLE", problem.getTimeLimit(), 0, "Quá giới hạn thời gian.");
            }

            if (process.exitValue() != 0) {
                String errorOutput = "";
                // Đọc stderr (chứa thông báo lỗi thực sự)
                if (errFile.exists()) {
                    errorOutput = Files.readString(errFile.toPath()).trim();
                    if (errorOutput.length() > 500) errorOutput = errorOutput.substring(0, 500) + "...";
                }
                return new SolutionResult(0, solution.getId(), tc.getId(), "RE", (int)execTime, 0, 
                    "Runtime Error (exit code " + process.exitValue() + "): " + errorOutput);
            }

            // Kiểm tra đáp án
            String status = judgeOutput(outFile, tc, problem, hasChecker, checkerExeName, dir);

            // Nếu WA: lưu actual vs expected output để debug
            String errorMsg = "";
            if (status.equals("WA")) {
                String actualOut = outFile.exists() ? Files.readString(outFile.toPath()).trim() : "(trống)";
                String expectedOut = (tc.getExpectedOutput() == null ? "" : tc.getExpectedOutput()).trim();
                if (actualOut.length() > 200) actualOut = actualOut.substring(0, 200) + "...";
                if (expectedOut.length() > 200) expectedOut = expectedOut.substring(0, 200) + "...";
                errorMsg = "Expected: " + expectedOut + "\nActual: " + actualOut;
            }
            return new SolutionResult(0, solution.getId(), tc.getId(), status, (int)execTime, 0, errorMsg);

        } catch (Exception e) {
            return new SolutionResult(0, solution.getId(), tc.getId(), "RE", 0, 0, "Lỗi hệ thống khi chạy code: " + e.getMessage());
        }
    }

    /**
     * Đánh giá output: sử dụng Custom Checker hoặc so sánh chuỗi.
     */
    private static String judgeOutput(File outFile, Testcase tc, Problem problem,
                                       boolean hasChecker, String checkerExeName, File dir) {
        try {
            if (hasChecker) {
                ProcessBuilder checkerPb = new ProcessBuilder();
                checkerPb.directory(dir);
                checkerPb.redirectErrorStream(true);
                String checkerLang = problem.getCheckerLanguage().toLowerCase();
                if (USE_DOCKER) {
                    String absDir = dir.getAbsolutePath();
                    if (checkerLang.equals("c++")) {
                        checkerPb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "gcc:latest", "./" + checkerExeName, "input.txt", "output.txt", "expected.txt");
                    } else {
                        checkerPb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "python:3.9-slim", "python3", "checker.py", "input.txt", "output.txt", "expected.txt");
                    }
                } else {
                    if (checkerLang.equals("c++")) {
                        checkerPb.command("./" + checkerExeName, "input.txt", "output.txt", "expected.txt");
                    } else {
                        checkerPb.command("python3", "checker.py", "input.txt", "output.txt", "expected.txt");
                    }
                }
                Process checkerProc = checkerPb.start();
                boolean checkerFinished = checkerProc.waitFor(5, TimeUnit.SECONDS);
                if (!checkerFinished) {
                    checkerProc.destroyForcibly();
                    return "WA"; // Checker bị treo -> coi như sai
                }
                return checkerProc.exitValue() == 0 ? "AC" : "WA";
            } else {
                // So sánh chuỗi (Standard Judge)
                if (!outFile.exists()) return "WA";
                String userOut = Files.readString(outFile.toPath()).trim();
                String expOut = (tc.getExpectedOutput() == null ? "" : tc.getExpectedOutput()).trim();
                
                if (userOut.isEmpty() && expOut.isEmpty()) return "AC";
                if (userOut.isEmpty() || expOut.isEmpty()) return "WA";
                
                String[] userTokens = userOut.split("\\s+");
                String[] expTokens = expOut.split("\\s+");
                
                if (userTokens.length != expTokens.length) return "WA";
                for (int i = 0; i < userTokens.length; i++) {
                    if (!userTokens[i].equals(expTokens[i])) return "WA";
                }
                return "AC";
            }
        } catch (Exception e) {
            return "WA";
        }
    }

    /**
     * ICPC/IOI Pipeline: Biên dịch Reference Solution MỘT LẦN DUY NHẤT.
     * Trả về null nếu thành công, chuỗi lỗi nếu thất bại.
     */
    public static String compileRefSolution(String sourceCode, String language) {
        File dir = new File(TEMP_DIR + File.separator + "ref_run");
        if (!dir.exists()) dir.mkdirs();

        String lang = language.toLowerCase();

        // --- SANITIZE SOURCE CODE ---
        if (lang.equals("c++") || lang.equals("java")) {
            String[] lines = sourceCode.split("\n");
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                String t = line.trim();
                if (t.startsWith("```")) continue;
                if (lang.equals("c++") && t.startsWith("#") && !t.matches("^#(include|define|pragma|if|ifdef|ifndef|else|elif|endif|undef|error|line).*")) {
                    continue;
                }
                if (lang.equals("java") && t.startsWith("#")) continue;
                sb.append(line).append("\n");
            }
            sourceCode = sb.toString();
        }
        // ----------------------------

        String srcFileName;
        String exeName = "ref_solution";

        if (lang.equals("c++")) {
            srcFileName = "ref_solution.cpp";
        } else if (lang.equals("python")) {
            srcFileName = "ref_solution.py";
        } else if (lang.equals("java")) {
            // detect public class name in reference source
            String className = "RefMain";
            try {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("public\\s+class\\s+(\\w+)").matcher(sourceCode);
                if (m.find()) className = m.group(1);
            } catch (Exception e) { }
            srcFileName = className + ".java";
        } else {
            return "Ngôn ngữ không được hỗ trợ: " + language;
        }

        // Ghi mã nguồn ra file
        File srcFile = new File(dir, srcFileName);
        try {
            Files.writeString(srcFile.toPath(), sourceCode);
        } catch (IOException e) {
            return "Không thể ghi file mã nguồn Reference Solution.";
        }

        // Biên dịch (Python không cần)
        if (lang.equals("c++")) {
            return runCompiler(new String[]{"g++", srcFileName, "-o", exeName, "-std=c++17"}, dir, "g++");
        } else if (lang.equals("java")) {
            return runCompiler(new String[]{"javac", srcFileName}, dir, "javac");
        }
        return null; // Thành công
    }

    /**
     * ICPC/IOI Pipeline: Chạy Reference Solution (đã biên dịch sẵn) trên input cho trước.
     * Phải gọi compileRefSolution() trước.
     *
     * @return Output nếu thành công, hoặc chuỗi bắt đầu bằng "ERROR:" nếu thất bại
     */
    public static String executeRefSolution(String language, String inputData, int timeLimit) {
        File dir = new File(TEMP_DIR + File.separator + "ref_run");
        String lang = language.toLowerCase();
        String srcFileName = lang.equals("c++") ? "ref_solution.cpp" : lang.equals("python") ? "ref_solution.py" : null;
        String exeName = "ref_solution";

        File inFile = new File(dir, "ref_input.txt");
        File outFile = new File(dir, "ref_output.txt");
        if (outFile.exists()) outFile.delete();

        try {
            Files.writeString(inFile.toPath(), inputData);
        } catch (IOException e) {
            return "ERROR: Không thể ghi file input.";
        }

        ProcessBuilder pb = new ProcessBuilder();
        pb.directory(dir);
        pb.redirectInput(inFile);
        pb.redirectOutput(outFile);
        pb.redirectErrorStream(true);

        if (USE_DOCKER) {
            String absDir = dir.getAbsolutePath();
            if (lang.equals("c++")) {
                pb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "gcc:latest", "./" + exeName);
            } else if (lang.equals("python")) {
                pb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "python:3.9-slim", "python3", srcFileName);
            } else if (lang.equals("java")) {
                String classToRun = detectClassToRun(dir);
                pb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "openjdk:17-slim", "java", "-cp", ".", classToRun);
            }
        } else {
            if (lang.equals("c++")) {
                pb.command("./" + exeName);
            } else if (lang.equals("python")) {
                pb.command("python3", srcFileName);
            } else if (lang.equals("java")) {
                String classToRun = detectClassToRun(dir);
                pb.command("java", "-cp", ".", classToRun);
            }
        }

        try {
            Process process = pb.start();
            boolean finished = process.waitFor(timeLimit + 5000, TimeUnit.MILLISECONDS);

            if (!finished) {
                process.destroyForcibly();
                return "ERROR: Reference Solution bị TLE (vượt quá " + timeLimit + "ms).";
            }

            if (process.exitValue() != 0) {
                String errorOut = "";
                if (outFile.exists()) {
                    errorOut = Files.readString(outFile.toPath()).trim();
                    if (errorOut.length() > 300) errorOut = errorOut.substring(0, 300) + "...";
                }
                return "ERROR: Reference Solution bị Runtime Error (exit code " + process.exitValue() + "): " + errorOut;
            }

            if (!outFile.exists()) {
                return "ERROR: Reference Solution không tạo ra output.";
            }

            return Files.readString(outFile.toPath());

        } catch (Exception e) {
            return "ERROR: Lỗi hệ thống khi chạy Reference Solution: " + e.getMessage();
        }
    }

    /**
     * Chạy Validator trên input để kiểm tra tính hợp lệ.
     * @return null nếu hợp lệ (exit code 0), hoặc thông báo lỗi nếu không hợp lệ.
     */
    public static String runValidator(String validatorCode, String language, String inputData) {
        if (validatorCode == null || validatorCode.trim().isEmpty()) {
            return null; // Không có validator -> mặc định hợp lệ
        }

        File dir = new File(TEMP_DIR + File.separator + "validator_run");
        if (!dir.exists()) dir.mkdirs();

        String lang = language.toLowerCase();
        String srcFileName = lang.equals("c++") ? "validator.cpp" : "validator.py";
        String exeName = "validator_exe";

        File srcFile = new File(dir, srcFileName);
        try {
            Files.writeString(srcFile.toPath(), validatorCode);
        } catch (IOException e) {
            return "Không thể ghi file mã nguồn Validator.";
        }

        if (lang.equals("c++")) {
            String err = runCompiler(new String[]{"g++", srcFileName, "-o", exeName, "-std=c++17"}, dir, "g++");
            if (err != null) return "Lỗi biên dịch Validator: " + err;
        }

        File inFile = new File(dir, "val_input.txt");
        File outFile = new File(dir, "val_output.txt");
        File errFile = new File(dir, "val_error.txt");
        if (outFile.exists()) outFile.delete();
        if (errFile.exists()) errFile.delete();

        try {
            Files.writeString(inFile.toPath(), inputData);
        } catch (IOException e) {
            return "Không thể ghi file input cho Validator.";
        }

        ProcessBuilder pb = new ProcessBuilder();
        pb.directory(dir);
        pb.redirectInput(inFile);
        pb.redirectOutput(outFile);
        pb.redirectError(errFile);

        if (USE_DOCKER) {
            String absDir = dir.getAbsolutePath();
            if (lang.equals("c++")) {
                pb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "gcc:latest", "./" + exeName);
            } else if (lang.equals("python")) {
                pb.command("docker", "run", "--rm", "-i", "-v", absDir + ":/app", "-w", "/app", "python:3.9-slim", "python3", srcFileName);
            } else {
                return "Validator không hỗ trợ ngôn ngữ: " + language;
            }
        } else {
            if (lang.equals("c++")) {
                pb.command("./" + exeName);
            } else if (lang.equals("python")) {
                pb.command("python3", srcFileName);
            } else {
                return "Validator không hỗ trợ ngôn ngữ: " + language;
            }
        }

        try {
            Process process = pb.start();
            boolean finished = process.waitFor(5, TimeUnit.SECONDS);

            if (!finished) {
                process.destroyForcibly();
                return "Validator chạy quá thời gian (TLE).";
            }

            if (process.exitValue() != 0) {
                String errorOutput = errFile.exists() ? Files.readString(errFile.toPath()).trim() : "";
                if (errorOutput.length() > 200) errorOutput = errorOutput.substring(0, 200) + "...";
                return "Input không hợp lệ (exit code " + process.exitValue() + "): " + errorOutput;
            }

            return null; // Hợp lệ

        } catch (Exception e) {
            return "Lỗi hệ thống khi chạy Validator: " + e.getMessage();
        }
    }

    // Detect class name to run by looking for .class files in the directory.
    private static String detectClassToRun(File dir) {
        try {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".class") && !name.contains("$"));
            if (files != null && files.length > 0) {
                // take the first class file's base name
                String fname = files[0].getName();
                return fname.substring(0, fname.length() - 6);
            }
            // fallback: try to detect from any .java file
            File[] jfiles = dir.listFiles((d, name) -> name.endsWith(".java"));
            if (jfiles != null && jfiles.length > 0) {
                String jname = jfiles[0].getName();
                return jname.substring(0, jname.length() - 5);
            }
        } catch (Exception e) { }
        return "Main";
    }

    /**
     * Convenience method: Biên dịch + chạy trong 1 lần gọi (dùng khi chỉ cần chạy 1 input).
     */
    public static String runSolution(String sourceCode, String language, String inputData, int timeLimit) {
        String compileError = compileRefSolution(sourceCode, language);
        if (compileError != null) return "ERROR: " + compileError;
        return executeRefSolution(language, inputData, timeLimit);
    }

    private static SolutionResult createErrorResult(int solId, String errorMsg) {
        return new SolutionResult(0, solId, 0, "CE", 0, 0, errorMsg);
    }
}
