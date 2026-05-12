package com.judge.controllers;

import com.judge.dao.ModelSolutionDAO;
import com.judge.dao.ProblemDAO;
import com.judge.dao.TestcaseDAO;
import com.judge.database.Database;
import com.judge.models.ModelSolution;
import com.judge.models.Problem;
import com.judge.models.SolutionResult;
import com.judge.models.Testcase;
import com.judge.services.AiService;
import com.judge.services.JudgeEngine;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.Set;
import java.util.HashSet;

public class MainController {

    @FXML private Button btnConnectDb;
    private ProblemDAO problemDAO = new ProblemDAO();
    private TestcaseDAO testcaseDAO = new TestcaseDAO();
    private ModelSolutionDAO solutionDAO = new ModelSolutionDAO();

    // --- TAB 1 ---
    @FXML private TextField txtProblemTitle;
    @FXML private TextArea txtProblemContent;
    @FXML private TextField txtImageUrl;
    @FXML private TextField txtTimeLimit;
    @FXML private TextField txtMemoryLimit;
    @FXML private TextArea txtCheckerCode;
    @FXML private TextArea txtValidatorCode;
    @FXML private TableView<Problem> tableProblems;
    @FXML private TableColumn<Problem, Integer> colProblemId;
    @FXML private TableColumn<Problem, String> colProblemTitle;
    @FXML private TableColumn<Problem, Integer> colTimeLimit;
    @FXML private TableColumn<Problem, Integer> colMemoryLimit;
    private ObservableList<Problem> problemList = FXCollections.observableArrayList();
    private byte[] selectedImageData; // Lưu ảnh đã chọn dạng byte[]
    private String selectedImageMimeType; // MIME type của ảnh đã chọn

    // --- TAB 2 ---
    @FXML private ComboBox<Problem> cbProblemForTestcase;
    @FXML private TextArea txtInputData;
    @FXML private TextArea txtExpectedOutput;
    @FXML private TextField txtAiExplanation;
    @FXML private CheckBox chkIsHidden;
    @FXML private CheckBox chkIsAiGenerated;
    @FXML private TableView<Testcase> tableTestcases;
    @FXML private TableColumn<Testcase, Integer> colTestcaseId;
    @FXML private TableColumn<Testcase, String> colInput;
    @FXML private TableColumn<Testcase, String> colOutput;
    @FXML private TableColumn<Testcase, Boolean> colIsAi;
    @FXML private TableColumn<Testcase, String> colExplanation;
    private ObservableList<Testcase> testcaseList = FXCollections.observableArrayList();

    // --- TAB 3 ---
    @FXML private ComboBox<Problem> cbProblemForSolution;
    @FXML private ComboBox<String> cbLanguage;
    @FXML private ComboBox<String> cbExpectedVerdict;
    @FXML private TextArea txtSourceCode;
    @FXML private TableView<ModelSolution> tableSolutions;
    @FXML private TableColumn<ModelSolution, Integer> colSolId;
    @FXML private TableColumn<ModelSolution, String> colSolLang;
    @FXML private TableColumn<ModelSolution, String> colSolExpected;
    @FXML private TableColumn<ModelSolution, String> colSolActual;
    private ObservableList<ModelSolution> solutionList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupProblemTable();
        setupTestcaseTable();
        setupSolutionTable();
        setupComboBoxes();

        // Tự động kết nối Database khi mở app
        Connection conn = Database.getConnection();
        if (conn != null) {
            btnConnectDb.setText("✅ Đã kết nối DB");
            btnConnectDb.setStyle("-fx-background-color: #4CAF50;");
            btnConnectDb.setDisable(true);
            loadProblems();
        } else {
            btnConnectDb.setText("❌ Lỗi kết nối DB");
            btnConnectDb.setStyle("-fx-background-color: #F44336;");
        }
    }

    // Improved offline fallback JSON generator when AI is unavailable.
    // It attempts to analyze the problem statement to produce more relevant testcases.
    private JSONArray fallbackGenerateJsonTests(Problem p, int count) {
        JSONArray arr = new JSONArray();
        Random rnd = new Random();
        String text = p == null ? "" : (p.getContentText() == null ? "" : p.getContentText());

        // Small helper class to hold parsed constraints
        class C {
            int maxN = 100;
            int maxVal = 1000;
            int maxStr = 100;
            boolean isArray = false;
            boolean isMatrix = false;
            boolean isFloat = false;
            boolean isPair = false;
        }
        C c = new C();

        String lower = text.toLowerCase();
        if (lower.contains("array") || lower.contains("sequence") || lower.contains("elements") || lower.contains("a[i]")) c.isArray = true;
        if (lower.contains("matrix") || (lower.contains("rows") && lower.contains("columns")) || lower.contains("m x n")) c.isMatrix = true;
        if (lower.contains("float") || lower.contains("double") || lower.contains("precision") || lower.contains("eps") || lower.contains("1e")) c.isFloat = true;
        if (lower.contains("two integers") || lower.contains("two numbers") || lower.matches(".*\\b[a|b]\\b.*")) c.isPair = true;
        // detect when problem expects two strings S and T (English + Vietnamese heuristics)
        boolean needTwoStrings = false;
        if (lower.contains("s and t") || lower.contains("s,t") || lower.contains("two strings") || (lower.contains("string s") && lower.contains("string t")) || lower.contains("read two strings") || (lower.contains("two lines") && lower.contains("string"))
                || lower.contains("s và t") || lower.contains("hai chuỗi") || lower.contains("chuỗi s") || lower.contains("chuỗi t") || lower.contains("chuỗi") && lower.contains("t")) {
            needTwoStrings = true;
        }

        // parse patterns like "1 <= n <= 10^5", "n <= 1000", "n ≤ 10^5"
        try {
            java.util.regex.Pattern p1 = java.util.regex.Pattern.compile("(\\d+)(\\s*(<=|≤)\\s*n\\s*(<=|≤)\\s*([0-9eE\\^\\+\\-]+))");
            java.util.regex.Matcher m1 = p1.matcher(text);
            if (m1.find()) {
                String right = m1.group(5);
                int parsed = parseNumberApprox(right);
                c.maxN = Math.min(parsed, 1000000);
            } else {
                java.util.regex.Pattern p2 = java.util.regex.Pattern.compile("n\\s*(<=|<|≤)\\s*([0-9eE\\^\\+\\-]+)");
                java.util.regex.Matcher m2 = p2.matcher(text);
                if (m2.find()) {
                    c.maxN = Math.min(parseNumberApprox(m2.group(2)), 1000000);
                }
            }

            // parse value limits like "ai <= 10^9" or "values <= 1000"
            java.util.regex.Pattern p3 = java.util.regex.Pattern.compile("(<=|≤)\\s*([0-9eE\\^\\+\\-]+)");
            java.util.regex.Matcher m3 = p3.matcher(text);
            if (m3.find()) {
                int v = parseNumberApprox(m3.group(2));
                if (v > 0) c.maxVal = Math.min(v, 1000000000);
            }

            // parse string length constraints like "length(S) <= 100" or "|s| <= 100"
            java.util.regex.Pattern p4 = java.util.regex.Pattern.compile("(len\\(|length|\\\\|s\\\\|)\\s*[^\\)]*?(<=|≤)\\s*([0-9]+)");
            java.util.regex.Matcher m4 = p4.matcher(text);
            if (m4.find()) {
                c.maxStr = Math.min(Integer.parseInt(m4.group(3)), 100000);
            }
        } catch (Exception ex) {
            // ignore parsing errors; use defaults
        }

        // cap sizes for fallback generation to avoid huge inputs
        int smallN = Math.max(1, Math.min(20, c.maxN));
        int bigN = Math.min(c.maxN, Math.max(50, Math.min(1000, c.maxN)));

        for (int i = 0; i < count; i++) {
            JSONObject o = new JSONObject();
            String inp = "";
            String type = "auto-basic";
            String purpose = "Generic fallback test";

            if (c.isMatrix) {
                int r = 1 + rnd.nextInt(Math.min(5, smallN));
                int cols = 1 + rnd.nextInt(Math.min(5, smallN));
                if (i == count - 1) { cols = Math.min(bigN, cols + 20); }
                StringBuilder sb = new StringBuilder(); sb.append(r).append(' ').append(cols).append('\n');
                for (int rr = 0; rr < r; rr++) {
                    for (int cc = 0; cc < cols; cc++) sb.append(rnd.nextInt(Math.min(c.maxVal, 1000))).append(cc==cols-1? '\n':' ');
                }
                inp = sb.toString(); type = "matrix"; purpose = "Matrix small/random";
            } else if (c.isArray) {
                int n = 1 + rnd.nextInt(smallN);
                if (i == count - 1) n = Math.min(bigN, Math.max(n, smallN * 5));
                StringBuilder sb = new StringBuilder(); sb.append(n).append('\n');
                for (int j = 0; j < n; j++) sb.append(rnd.nextInt(2 * Math.max(1, c.maxVal)) - c.maxVal).append(j==n-1? '\n':' ');
                inp = sb.toString(); type = "array"; purpose = "Array test including edge sizes";
            } else if (c.isFloat) {
                int n = 1 + rnd.nextInt(Math.min(8, smallN)); StringBuilder sb = new StringBuilder(); sb.append(n).append('\n');
                for (int j = 0; j < n; j++) sb.append(String.format("%.6f", rnd.nextDouble()*c.maxVal - c.maxVal/2.0)).append(j==n-1? '\n' : ' ');
                inp = sb.toString(); type = "float"; purpose = "Floating point values to test precision";
            } else if (c.isPair) {
                int a = rnd.nextInt(Math.min(1000, c.maxVal)) - c.maxVal/2; int b = rnd.nextInt(Math.min(1000, c.maxVal)) - c.maxVal/2;
                inp = a + " " + b + "\n"; type = "pair"; purpose = "Pair of ints";
            } else if (c.maxStr < Integer.MAX_VALUE && (lower.contains("string") || lower.contains("chuỗi") || lower.contains("chuoi") || lower.contains("xâu"))) {
                int len = Math.min(Math.max(1, c.maxStr), Math.min(2000, Math.max(1, 1 + rnd.nextInt(Math.min(50, c.maxStr)))));
                // if problem expects two strings, generate two lines (S and T)
                if (needTwoStrings) {
                    int len2 = Math.max(1, Math.min(len, Math.max(1, len - rnd.nextInt(Math.min(10, len)))));
                    StringBuilder sb = new StringBuilder();
                    for (int j = 0; j < len; j++) sb.append((char)('a' + rnd.nextInt(26)));
                    sb.append('\n');
                    for (int j = 0; j < len2; j++) sb.append((char)('a' + rnd.nextInt(26)));
                    sb.append('\n'); inp = sb.toString(); type = "string_pair"; purpose = "Random S and T";
                } else {
                    StringBuilder sb = new StringBuilder(); sb.append(len).append('\n');
                    for (int j = 0; j < len; j++) sb.append((char)('a' + rnd.nextInt(26)));
                    sb.append('\n'); inp = sb.toString(); type = "string"; purpose = "Random string";
                }
            } else {
                // fallback small integer or single-n
                int pick = rnd.nextInt(3);
                if (pick == 0) { inp = (1 + rnd.nextInt(smallN)) + "\n"; type = "single-int"; purpose = "Single integer"; }
                else { int n = 1 + rnd.nextInt(Math.min(8, smallN)); StringBuilder sb = new StringBuilder(); sb.append(n).append('\n'); for (int j=0;j<n;j++) sb.append(rnd.nextInt(Math.min(1000,c.maxVal))).append(j==n-1? '\n':' '); inp = sb.toString(); type = "array"; purpose = "Small array"; }
            }

            if (!inp.endsWith("\n")) inp += "\n";
            o.put("input", inp);
            o.put("type", type);
            o.put("purpose", purpose);
            o.put("auto_fallback", true);
            arr.put(o);
        }

        return arr;
    }

    // Approximate parsing of numbers like "1000", "10^5", "1e6"
    private static int parseNumberApprox(String s) {
        if (s == null) return 100;
        s = s.replaceAll("\\s+", "");
        try {
            if (s.contains("^")) {
                String[] parts = s.split("\\^");
                long base = Long.parseLong(parts[0]);
                long exp = Long.parseLong(parts[1]);
                double v = Math.pow(base, exp);
                if (v > Integer.MAX_VALUE) return Integer.MAX_VALUE;
                return (int)v;
            }
            if (s.toLowerCase().contains("e")) {
                return (int)Double.parseDouble(s);
            }
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception ex) {
            return 100;
        }
    }

    @FXML
    void handleConnectDb(ActionEvent event) {
        Connection conn = Database.getConnection();
        if (conn != null) {
            btnConnectDb.setText("✅ Đã kết nối DB");
            btnConnectDb.setStyle("-fx-background-color: #4CAF50;");
            btnConnectDb.setDisable(true);
            loadProblems();
        } else {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể kết nối CSDL.");
        }
    }

    // ==================== TAB 1 ====================
    private void setupProblemTable() {
        // Show STT (row number) instead of DB id so numbers don't jump on delete
        colProblemId.setCellFactory(column -> new TableCell<Problem, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(getIndex() + 1));
                }
            }
        });
        colProblemId.setSortable(false);
        colProblemTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colTimeLimit.setCellValueFactory(new PropertyValueFactory<>("timeLimit"));
        colMemoryLimit.setCellValueFactory(new PropertyValueFactory<>("memoryLimit"));
        tableProblems.setItems(problemList);
        tableProblems.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                txtProblemTitle.setText(n.getTitle());
                txtProblemContent.setText(n.getContentText());
                txtImageUrl.setText(n.getImageUrl());
                txtTimeLimit.setText(String.valueOf(n.getTimeLimit()));
                txtMemoryLimit.setText(String.valueOf(n.getMemoryLimit()));
                txtCheckerCode.setText(n.getCheckerCode() != null ? n.getCheckerCode() : "");
                txtValidatorCode.setText(n.getValidatorCode() != null ? n.getValidatorCode() : "");
                selectedImageData = n.getImageData();
                selectedImageMimeType = guessImageMimeType(n.getImageUrl());
            }
        });
    }

    private void loadProblems() {
        if (Database.getConnection() == null) return;
        problemList.clear();
        problemList.addAll(problemDAO.getAllProblems());
        cbProblemForTestcase.setItems(problemList);
        cbProblemForSolution.setItems(problemList);
    }

    @FXML
    void handleSaveProblem(ActionEvent event) {
        if (txtProblemTitle.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng nhập tên bài tập.");
            return;
        }
        int tl = txtTimeLimit.getText().isEmpty() ? 1000 : Integer.parseInt(txtTimeLimit.getText());
        int ml = txtMemoryLimit.getText().isEmpty() ? 256 : Integer.parseInt(txtMemoryLimit.getText());
        String cc = txtCheckerCode.getText();
        String cl = (cc != null && !cc.trim().isEmpty()) ? ((cc.contains("import ") || cc.contains("def ") || cc.contains("print(")) ? "Python" : "C++") : "";
        String vc = txtValidatorCode.getText();
        String vl = (vc != null && !vc.trim().isEmpty()) ? ((vc.contains("import ") || vc.contains("def ") || vc.contains("print(")) ? "Python" : "C++") : "";

        Problem selected = tableProblems.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selected.setTitle(txtProblemTitle.getText());
            selected.setContentText(txtProblemContent.getText());
            selected.setImageUrl(txtImageUrl.getText());
            selected.setImageData(selectedImageData);
            selected.setTimeLimit(tl); selected.setMemoryLimit(ml);
            selected.setCheckerCode(cc); selected.setCheckerLanguage(cl);
            selected.setValidatorCode(vc); selected.setValidatorLanguage(vl);
            if (problemDAO.updateProblem(selected)) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật!");
                loadProblems(); clearProblemForm();
            }
        } else {
            // Before creating, attempt to compile checker/validator if present to avoid saving broken code
            try {
                if (cc != null && !cc.trim().isEmpty() && ("c++".equalsIgnoreCase(cl) || "java".equalsIgnoreCase(cl))) {
                    String chkErr = JudgeEngine.compileRefSolution(cc, cl);
                    if (chkErr != null) {
                        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Checker có lỗi khi biên dịch:\n" + chkErr + "\n\nBạn có muốn lưu vẫn tiếp tục?", ButtonType.YES, ButtonType.NO);
                        a.setTitle("Lỗi biên dịch Checker");
                        java.util.Optional<ButtonType> och = a.showAndWait();
                        if (och.isPresent() && och.get() == ButtonType.NO) return;
                    }
                }
                if (vc != null && !vc.trim().isEmpty() && ("c++".equalsIgnoreCase(vl) || "java".equalsIgnoreCase(vl))) {
                    String valErr = JudgeEngine.compileRefSolution(vc, vl);
                    if (valErr != null) {
                        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Validator có lỗi khi biên dịch:\n" + valErr + "\n\nBạn có muốn lưu vẫn tiếp tục?", ButtonType.YES, ButtonType.NO);
                        a.setTitle("Lỗi biên dịch Validator");
                        java.util.Optional<ButtonType> ovr = a.showAndWait();
                        if (ovr.isPresent() && ovr.get() == ButtonType.NO) return;
                    }
                }
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể kiểm tra compile: " + ex.getMessage());
            }

            Problem p = new Problem(0, txtProblemTitle.getText(), txtProblemContent.getText(), txtImageUrl.getText(), selectedImageData, tl, ml, cc, cl, vc, vl);
            if (problemDAO.addProblem(p)) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm bài tập!");
                loadProblems(); clearProblemForm();
            }
        }
    }

    @FXML
    void handleDeleteProblem(ActionEvent event) {
        Problem selected = tableProblems.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn bài tập cần xóa.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Xóa bài \"" + selected.getTitle() + "\"? (Toàn bộ testcase và solution liên quan cũng sẽ bị xóa)", ButtonType.YES, ButtonType.NO);
        java.util.Optional<ButtonType> cres = confirm.showAndWait();
        if (cres.isPresent() && cres.get() == ButtonType.YES) {
            if (problemDAO.deleteProblem(selected.getId())) {
                showAlert(Alert.AlertType.INFORMATION, "Đã xóa", "Xóa thành công!");
                loadProblems(); clearProblemForm();
            }
        }
    }

    private void clearProblemForm() {
        txtProblemTitle.clear(); txtProblemContent.clear(); txtImageUrl.clear();
        txtTimeLimit.clear(); txtMemoryLimit.clear(); txtCheckerCode.clear();
        if (txtValidatorCode != null) txtValidatorCode.clear();
        selectedImageData = null;
        selectedImageMimeType = null;
        tableProblems.getSelectionModel().clearSelection();
    }

    @FXML
    void handleChooseImage(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn ảnh đề bài");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        File file = fileChooser.showOpenDialog(txtImageUrl.getScene().getWindow());
        if (file != null) {
            try {
                selectedImageData = Files.readAllBytes(file.toPath());
                selectedImageMimeType = guessImageMimeType(file.getName());
                txtImageUrl.setText(file.getAbsolutePath());
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã chọn ảnh: " + file.getName() + " (" + (selectedImageData.length / 1024) + " KB)");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể đọc file ảnh: " + e.getMessage());
            }
        }
    }

    @FXML
    void handleViewImage(ActionEvent event) {
        byte[] imgData = selectedImageData;
        // Nếu chưa có ảnh trong memory, thử đọc từ đường dẫn
        if (imgData == null || imgData.length == 0) {
            String path = txtImageUrl.getText();
            if (path != null && !path.trim().isEmpty()) {
                try {
                    File f = new File(path.trim());
                    if (f.exists()) {
                        imgData = Files.readAllBytes(f.toPath());
                    }
                } catch (Exception e) {
                    // ignore
                }
            }
        }
        if (imgData == null || imgData.length == 0) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chưa có ảnh nào được chọn hoặc lưu.");
            return;
        }
        try {
            Image image = new Image(new ByteArrayInputStream(imgData));
            ImageView imageView = new ImageView(image);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(600);
            imageView.setFitHeight(500);

            ScrollPane scrollPane = new ScrollPane(imageView);
            scrollPane.setFitToWidth(true);
            scrollPane.setPrefSize(620, 520);

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Xem ảnh đề bài");
            dialog.setHeaderText(txtImageUrl.getText());
            dialog.getDialogPane().setContent(scrollPane);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
            dialog.getDialogPane().setPrefSize(650, 580);
            dialog.showAndWait();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể hiển thị ảnh: " + e.getMessage());
        }
    }

    @FXML
    void handleAiGenerateChecker(ActionEvent event) {
        if (txtProblemContent.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng nhập nội dung bài tập trước.");
            return;
        }
        Button btn = (Button) event.getSource();
        String origText = btn.getText();
        btn.setText("Đang sinh..."); btn.setDisable(true);

        final byte[] imgData = selectedImageData;
        final String imgMime = selectedImageMimeType;

        new Thread(() -> {
            String prompt = "Đề bài:\n" + txtProblemContent.getText() +
                "\n\nBạn là chuyên gia viết checker cho các bài thi competitive programming (ICPC/IOI)." +
                "\n\nNHIỆM VỤ: Viết code checker cho bài toán trên." +
                "\nChecker nhận 3 file: input, output (của thí sinh), answer (đáp án chuẩn)." +
                "\nChecker trả về: AC nếu output đúng, WA nếu sai." +
                "\n\nQUY TẮC:" +
                "\n- Nếu bài chỉ có 1 đáp án duy nhất: so khớp chính xác (trim whitespace)." +
                "\n- Nếu bài có nhiều đáp án: checker phải kiểm tra tính hợp lệ." +
                "\n- Nếu bài có floating point: dùng epsilon (thường 1e-6 hoặc 1e-9)." +
                "\n- Viết bằng C++ hoặc Python." +
                "\n\nFORMAT CODE:" +
                "\n- C++: đọc từ 3 file argv[1], argv[2], argv[3]" +
                "\n- Python: đọc từ sys.argv[1], sys.argv[2], sys.argv[3]" +
                "\n- In ra stdout: AC hoặc WA" +
                "\n\nNếu có ảnh đính kèm, hãy phân tích ảnh để hiểu thêm đề bài." +
                "\n\nChỉ trả về MÃ NGUỒN, không markdown, không giải thích.";

            String resp;
            if (imgData != null && imgData.length > 0 && imgMime != null) {
                resp = AiService.generateContentWithImage(prompt, imgData, imgMime);
            } else {
                resp = AiService.generateContent(prompt);
            }
            Platform.runLater(() -> {
                if (resp.startsWith("Lỗi")) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi AI", resp);
                } else {
                    String code = resp;
                    int si = code.indexOf("```"); if (si >= 0) { int ei = code.lastIndexOf("```"); if (ei > si) { code = code.substring(si+3, ei); int nl = code.indexOf('\n'); if (nl >= 0 && nl < 15) code = code.substring(nl+1); } }
                    txtCheckerCode.setText(code.trim());
                }
                btn.setText(origText); btn.setDisable(false);
            });
        }).start();
    }

    @FXML
    void handleAiGenerateValidator(ActionEvent event) {
        if (txtProblemContent.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng nhập nội dung bài tập trước.");
            return;
        }
        Button btn = (Button) event.getSource();
        String origText = btn.getText();
        btn.setText("Đang sinh..."); btn.setDisable(true);

        final byte[] imgData = selectedImageData;
        final String imgMime = selectedImageMimeType;

        new Thread(() -> {
            String prompt = "Đề bài:\n" + txtProblemContent.getText() +
                "\n\nBạn là chuyên gia viết validator cho bài competitive programming.\n" +
                "NHIỆM VỤ: Viết program validator kiểm tra input có đúng định dạng theo yêu cầu đề bài.\n" +
                "YÊU CẦU:\n" +
                "- Chỉ trả về mã nguồn (không giải thích).\n" +
                "- Nếu input hợp lệ: exit code 0. Nếu input sai: in lỗi ra stderr và exit code != 0.\n" +
                "- Hỗ trợ C++ (ưu tiên) hoặc Python.\n" +
                "- Kiểm tra ràng buộc (ví dụ: số lượng dòng, độ dài chuỗi, range số).\n" +
                "- KHÔNG in ra stdout trừ khi là thông báo lỗi vào stderr.\n" +
                "- Trả về code sạch, có include/using cần thiết, compile được ngay.";

            String resp;
            if (imgData != null && imgData.length > 0 && imgMime != null) {
                resp = AiService.generateContentWithImage(prompt, imgData, imgMime);
            } else {
                resp = AiService.generateContent(prompt);
            }
            Platform.runLater(() -> {
                if (resp.startsWith("Lỗi")) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi AI", resp);
                } else {
                    String code = resp;
                    int si = code.indexOf("```"); if (si >= 0) { int ei = code.lastIndexOf("```"); if (ei > si) { code = code.substring(si+3, ei); int nl = code.indexOf('\n'); if (nl >= 0 && nl < 15) code = code.substring(nl+1); } }
                    txtValidatorCode.setText(code.trim());
                }
                btn.setText(origText); btn.setDisable(false);
            });
        }).start();
    }

    private String guessImageMimeType(String filename) {
        if (filename == null) return "image/png";
        String lower = filename.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".bmp")) return "image/bmp";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/png";
    }

    // ==================== TAB 2 ====================
    private void setupTestcaseTable() {
        // Show STT (row number) instead of DB id
        colTestcaseId.setCellFactory(column -> new TableCell<Testcase, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(getIndex() + 1));
                }
            }
        });
        colTestcaseId.setSortable(false);
        colInput.setCellValueFactory(new PropertyValueFactory<>("inputData"));
        colOutput.setCellValueFactory(new PropertyValueFactory<>("expectedOutput"));
        colIsAi.setCellValueFactory(new PropertyValueFactory<>("isAiGenerated"));
        colExplanation.setCellValueFactory(new PropertyValueFactory<>("aiExplanation"));
        tableTestcases.setItems(testcaseList);
        cbProblemForTestcase.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) loadTestcases(n.getId());
        });
        tableTestcases.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                txtInputData.setText(n.getInputData());
                txtExpectedOutput.setText(n.getExpectedOutput());
                txtAiExplanation.setText(n.getAiExplanation());
                chkIsHidden.setSelected(n.getIsHidden());
                chkIsAiGenerated.setSelected(n.getIsAiGenerated());
            }
        });
    }

    private void loadTestcases(int pid) {
        testcaseList.clear();
        testcaseList.addAll(testcaseDAO.getTestcasesByProblemId(pid));
    }

    @FXML
    void handleSaveTestcase(ActionEvent event) {
        Problem p = cbProblemForTestcase.getSelectionModel().getSelectedItem();
        if (p == null) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn bài tập trước."); return; }
        Testcase tc = new Testcase(0, p.getId(), txtInputData.getText(), txtExpectedOutput.getText(),
                chkIsHidden.isSelected(), chkIsAiGenerated.isSelected(), txtAiExplanation.getText());
        if (testcaseDAO.addTestcase(tc)) { loadTestcases(p.getId()); }
    }

    @FXML
    void handleDeleteTestcase(ActionEvent event) {
        Testcase sel = tableTestcases.getSelectionModel().getSelectedItem();
        if (sel == null) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn testcase cần xóa."); return; }
        if (testcaseDAO.deleteTestcase(sel.getId())) {
            Problem p = cbProblemForTestcase.getSelectionModel().getSelectedItem();
            if (p != null) loadTestcases(p.getId());
        }
    }

    @FXML
    void handleGenerateAiTestcase(ActionEvent event) {
        Problem p = cbProblemForTestcase.getSelectionModel().getSelectedItem();
        if (p == null) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn bài tập trước."); return; }
        ModelSolution refSol = solutionDAO.getACSolutionByProblemId(p.getId());
        if (refSol == null) { showAlert(Alert.AlertType.ERROR, "Lỗi", "Cần có ít nhất 1 Code Chuẩn (AC) ở Tab 3 trước khi sinh testcase."); return; }

        Button btn = (Button) event.getSource();
        String origText = btn.getText();
        btn.setText("Đang sinh..."); btn.setDisable(true);

        new Thread(() -> {
            String prompt =
                "Đề bài:\n" + p.getContentText() +

                "\n\nBạn là chuyên gia thiết kế testcase cho các kỳ thi ICPC/IOI." +

                "\n\nNHIỆM VỤ:" +
                "\nPhân tích đề và sinh một bộ testcase chất lượng cao để phát hiện WA/TLE/RE/overflow và lỗi logic." +

                "\n\nYÊU CẦU CHÍNH (BẮT BUỘC):" +
                "\n- Trả về DUY NHẤT một JSON array (không markdown, không văn bản mô tả)." +
                "\n- Mỗi phần tử là một object có các trường: \"input\" (string), \"type\" (edge/random/stress/adversarial), \"purpose\" (mục tiêu của test)." +
                "\n- Phải trả về TỐI THIỂU 50 testcase (nếu yêu cầu sinh ít hơn, vẫn sinh 50)." +
                "\n- Mỗi \"input\" phải là nội dung stdin cho một testcase, đúng định dạng đề (dòng, khoảng trắng), và kết thúc bằng ký tự newline (\n)." +
                "\n- Không trả về trường \"expected\"; đầu ra sẽ do reference solution tạo." +

                "\n\nRÀNG BUỘC VÀ TÍNH HỢP LỆ (RẤT QUAN TRỌNG):" +
                "\n- Nếu đề có ràng buộc (ví dụ 1 <= n <= 10^5 hoặc ai ∈ [-10^9,10^9]), PHẢI tuân thủ tuyệt đối: không sinh giá trị ngoài khoảng đó." +
                "\n- Nếu ràng buộc quá lớn để chạy trong môi trường test (vd n = 200000), vẫn bao gồm ít nhất một case lớn nhưng có kích thước thực thi hợp lý (ví dụ n khoảng 1000) để mô phỏng stress mà không gây crash môi trường; tuy nhiên ghi chú loại 'stress' trong \"type\"." +
                "\n- Không tạo dòng/space thừa, không thêm mô tả, không in chỉ dẫn trong input." +
                "\n- Nếu đề yêu cầu 2 chuỗi (S và T) hoặc nhiều dòng input, đảm bảo định dạng đúng (ví dụ hai dòng cho S và T)." +
                "\n- Tránh các giá trị mà validator hợp lệ sẽ từ chối; nếu không chắc, tạo giá trị an toàn trong phạm vi." +

                "\n\nPHÂN BỔ TEST (PHẢI CÓ ÍT NHẤT):" +
                "\n- Edge: nhỏ nhất, lớn nhất (ít nhất 2 case), giới hạn biên, tất cả phần tử giống nhau, sorted, reverse-sorted." +
                "\n- Random/typical: nhiều case ngẫu nhiên với kích thước nhỏ và trung bình." +
                "\n- Adversarial: thiết kế để phá greedy/binary-search/overflow/precision/recursion/hash." +
                "\n- Stress-ish: một vài case lớn (nhưng không vượt quá khả năng chạy, dùng n ~ 500..2000 tùy constraint)." +

                "\n\nĐỊNH DẠNG TRẢ VỀ JSON (BẮT BUỘC):" +
                "\n- Trả về CHÍNH XÁC một JSON array, ví dụ:" +
                "\n  [ {\"input\": \"...\", \"type\": \"edge\", \"purpose\": \"...\"}, ... ]" +
                "\n- Dùng ký tự quote thẳng (\"), không dùng dấu ngoặc kiểu smart quotes; không có trailing commas." +
                "\n- Không thêm text, chú thích, hoặc code fences ngoài JSON." +

                "\n\nLƯU Ý KỸ THUẬT:" +
                "\n- Nếu có thể, phân bố các testcase để bao phủ cả small/medium/large và các dạng adversarial nêu trên." +
                "\n- Nếu detect được constraints trong phần nội dung, tuân thủ chính xác các bounds đó." +
                "\n- Mỗi \"input\" phải mô tả chính xác stdin (dùng \n để xuống dòng)." +

                "\n\nCHỈ TRẢ VỀ JSON ARRAY (KHÔNG MARKDOWN, KHÔNG GIẢI THÍCH).";

            final int MIN_TESTS = 50;
            String trimmed = trimPrompt(prompt, 3000);
            if (!trimmed.equals(prompt)) System.out.println("[MainController] Prompt was trimmed from " + prompt.length() + " to " + trimmed.length() + " chars.");
            String resp = AiService.generateContent(trimmed);
            if (resp.startsWith("Lỗi")) {
                // AI failed (no key / quota / network). Notify user and use offline fallback generator for testcases.
                Platform.runLater(() -> showAlert(Alert.AlertType.WARNING, "AI Fallback", "AI không khả dụng; đang dùng bộ sinh offline để tiếp tục."));
                resp = fallbackGenerateJsonTests(p, MIN_TESTS).toString();
            }
            try {
                String cj = resp; int s = cj.indexOf('['); int e = cj.lastIndexOf(']');
                if (s < 0 || e <= s) throw new Exception("AI không trả về JSON hợp lệ");
                cj = cj.substring(s, e + 1);
                JSONArray arr = null;
                try {
                    arr = new JSONArray(cj);
                } catch (org.json.JSONException firstJe) {
                    System.err.println("[MainController] First JSON parse failed: " + firstJe.getMessage());
                    System.err.println("[MainController] Raw AI response before sanitize:\n" + cj);
                    // Attempt to sanitize common issues (markdown fences, smart quotes, trailing commas)
                    String cleaned = sanitizeJsonArray(cj);
                    System.err.println("[MainController] Sanitized JSON candidate:\n" + cleaned);
                    try {
                        arr = new JSONArray(cleaned);
                    } catch (org.json.JSONException secondJe) {
                        System.err.println("[MainController] Second JSON parse failed: " + secondJe.getMessage());
                        final String raw = resp;
                        final String sanit = cleaned;
                        Platform.runLater(() -> {
                            showAlert(Alert.AlertType.ERROR, "AI trả về JSON không hợp lệ:", secondJe.getMessage() + "\n\nRaw response (đã log ra console):\n" + (raw.length() > 2000 ? raw.substring(0,2000) + "..." : raw) + "\n\nSanitized candidate:\n" + (sanit.length() > 2000 ? sanit.substring(0,2000) + "..." : sanit));
                            btn.setText(origText); btn.setDisable(false);
                        });
                        return;
                    }
                }

                // If AI returned fewer than MIN_TESTS, generate additional tests via offline fallback and append
                try {
                    int current = (arr == null) ? 0 : arr.length();
                    if (current < MIN_TESTS) {
                        JSONArray extra = fallbackGenerateJsonTests(p, MIN_TESTS - current);
                        if (extra != null) {
                            for (int xi = 0; xi < extra.length(); xi++) arr.put(extra.getJSONObject(xi));
                        }
                    }
                } catch (Exception exx) {
                    System.err.println("[MainController] Failed to append fallback tests: " + exx.getMessage());
                }

                String compErr = JudgeEngine.compileRefSolution(refSol.getSourceCode(), refSol.getLanguage());
                if (compErr != null) { Platform.runLater(() -> { showAlert(Alert.AlertType.ERROR, "Compile Error", compErr); btn.setText(origText); btn.setDisable(false); }); return; }

                int ok = 0; StringBuilder errs = new StringBuilder();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject testObj = arr.getJSONObject(i);
                    String inp = testObj.optString("input", "");
                    // Clean AI-produced input: remove accidental labels like "Input:", "Output:", "Example:" and trim
                    inp = cleanAiInput(inp);
                    String type = testObj.optString("type", "unknown");
                    String purpose = testObj.optString("purpose", "");
                    if (inp.trim().isEmpty()) continue;
                    if (!inp.endsWith("\n")) inp += "\n";

                    if (p.getValidatorCode() != null && !p.getValidatorCode().trim().isEmpty()) {
                        String valErr = JudgeEngine.runValidator(p.getValidatorCode(), p.getValidatorLanguage(), inp);
                        if (valErr != null) { errs.append("Test ").append(i+1).append(" (Validator): ").append(valErr).append("\n"); continue; }
                    }

                    String expOut = JudgeEngine.executeRefSolution(refSol.getLanguage(), inp, p.getTimeLimit());
                    if (expOut.startsWith("ERROR:")) { errs.append("Test ").append(i+1).append(": ").append(expOut).append("\n"); continue; }

                    String explanation = "[" + type + "] " + purpose;
                    Testcase aiTc = new Testcase(0, p.getId(), inp, expOut, true, true, explanation);
                    testcaseDAO.addTestcase(aiTc);
                    ok++;
                }
                final int fOk = ok; final String fErr = errs.toString();
                Platform.runLater(() -> {
                    String msg = "Sinh thành công " + fOk + " testcases!";
                    if (!fErr.isEmpty()) msg += "\n\nLỗi:\n" + fErr;
                    showAlert(Alert.AlertType.INFORMATION, "Kết quả", msg);
                    loadTestcases(p.getId());
                    btn.setText(origText); btn.setDisable(false);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> { showAlert(Alert.AlertType.ERROR, "Lỗi", ex.getMessage()); btn.setText(origText); btn.setDisable(false); });
            }
        }).start();
    }

    // Trim prompt to a maximum number of characters, preserving JSON/output instructions if possible
    private String trimPrompt(String p, int maxChars) {
        if (p == null) return p;
        if (p.length() <= maxChars) return p;
        // Try to keep the important header and the final instructions by taking start and end slices
        int head = Math.max(1024, maxChars / 3);
        int tail = Math.max(1024, maxChars - head - 32);
        String start = p.substring(0, head);
        String end = p.substring(p.length() - tail);
        return start + "\n...\n" + end + "\n\n[TRUNCATED PROMPT]";
    }

    // Attempt to fix common JSON problems produced by LLMs before parsing
    private String sanitizeJsonArray(String s) {
        if (s == null) return null;
        String t = s;
        // Remove fenced code blocks (``` ... ```)
        t = t.replaceAll("(?s)```.*?``+?", "");
        // Replace smart quotes with straight quotes
        t = t.replace("“", "\"");
        t = t.replace("”", "\"");
        t = t.replace("‘", "'");
        t = t.replace("’", "'");
        // Remove any leading/trailing non-json characters (keep first '[' and last ']')
        int si = t.indexOf('[');
        int ei = t.lastIndexOf(']');
        if (si >= 0 && ei > si) t = t.substring(si, ei + 1);
        // Remove trailing commas before closing braces/brackets
        t = t.replaceAll(",\\s*([}\\]])", "$1");
        // Remove any occurrence of unescaped backticks
        t = t.replace("`", "");
        // Trim whitespace
        t = t.trim();

        // Replace single-quoted keys like 'key': with "key":
        try {
            t = t.replaceAll("'\\s*([a-zA-Z0-9_\\- ]+)\\s*'\\s*:", "\"$1\":");
        } catch (Exception ex) { }

        // Replace values in single quotes: : 'value'  -> : "value"
        try {
            t = t.replaceAll(":\\s*'([^']*)'(?=\\s*[,}])", ":\"$1\"");
        } catch (Exception ex) { }

        // Escape literal newlines inside double-quoted JSON string values
        try {
            Pattern strPat = Pattern.compile("\"((?:[^\\\"\\\\]|\\\\.)*)\"");
            Matcher m = strPat.matcher(t);
            StringBuffer sb = new StringBuffer();
            while (m.find()) {
                String inner = m.group(1);
                if (inner.indexOf('\n') >= 0 || inner.indexOf('\r') >= 0) {
                    String esc = inner.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
                    esc = esc.replace("\"", "\\\"");
                    m.appendReplacement(sb, "\"" + esc + "\"");
                } else {
                    // keep original match
                    m.appendReplacement(sb, "\"" + inner.replace("\\", "\\\\").replace("\"", "\\\"") + "\"");
                }
            }
            m.appendTail(sb);
            t = sb.toString();
        } catch (Exception ex) {
            System.err.println("[MainController] sanitize string-escape failed: " + ex.getMessage());
        }

        return t;
    }

        // Clean AI-produced input strings to remove accidental labels or example headers
        private String cleanAiInput(String inp) {
            if (inp == null) return "";
            String t = inp.replace("\r", "");
            // Remove lines that begin with Input:, Output:, Example: (case-insensitive)
            t = t.replaceAll("(?mi)^\\s*(input|output|example)\\s*[:.-].*$", "");
            // Remove fenced code blocks if any
            t = t.replaceAll("(?s)```.*?```", "");
            // Remove stray labels like "Input" or "Output" on their own line
            t = t.replaceAll("(?mi)^\\s*(input|output)\\s*$", "");
            // Collapse multiple blank lines to one
            t = t.replaceAll("(?m)^[ \t]*\r?\n", "\n");
            t = t.trim();
            return t;
        }

    // ==================== TAB 3 ====================
    private void setupComboBoxes() {
        cbLanguage.setItems(FXCollections.observableArrayList("C++", "Java", "Python"));
        cbLanguage.getSelectionModel().selectFirst();
        cbExpectedVerdict.setItems(FXCollections.observableArrayList("AC", "WA", "TLE", "RE"));
        cbExpectedVerdict.getSelectionModel().selectFirst();
        StringConverter<Problem> conv = new StringConverter<>() {
            public String toString(Problem o) {
                if (o == null) return "";
                int idx = problemList == null ? -1 : problemList.indexOf(o);
                String prefix = (idx >= 0) ? String.valueOf(idx + 1) : String.valueOf(o.getId());
                return prefix + " - " + o.getTitle();
            }
            public Problem fromString(String s) { return null; }
        };
        cbProblemForTestcase.setConverter(conv);
        cbProblemForSolution.setConverter(conv);
    }

    private void setupSolutionTable() {
        // Show STT (row number) instead of DB id
        colSolId.setCellFactory(column -> new TableCell<ModelSolution, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(getIndex() + 1));
                }
            }
        });
        colSolId.setSortable(false);
        colSolLang.setCellValueFactory(new PropertyValueFactory<>("language"));
        colSolExpected.setCellValueFactory(new PropertyValueFactory<>("expectedVerdict"));
        colSolActual.setCellValueFactory(new PropertyValueFactory<>("actualVerdict"));
        tableSolutions.setItems(solutionList);
        // When a solution row is selected, populate the editor fields on the right
        tableSolutions.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                txtSourceCode.setText(n.getSourceCode() != null ? n.getSourceCode() : "");
                if (n.getLanguage() != null) cbLanguage.getSelectionModel().select(n.getLanguage());
                if (n.getExpectedVerdict() != null) cbExpectedVerdict.getSelectionModel().select(n.getExpectedVerdict());
            } else {
                txtSourceCode.clear();
            }
        });

        cbProblemForSolution.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) loadSolutions(n.getId());
        });
    }

    private void loadSolutions(int pid) { solutionList.clear(); solutionList.addAll(solutionDAO.getSolutionsByProblemId(pid)); }

    @FXML
    void handleSaveSolution(ActionEvent event) {
        Problem p = cbProblemForSolution.getSelectionModel().getSelectedItem();
        if (p == null) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn bài tập."); return; }
        ModelSolution sol = new ModelSolution(0, p.getId(), txtSourceCode.getText(),
                cbLanguage.getValue(), cbExpectedVerdict.getValue(), "Pending", false, 0);
        if (solutionDAO.addSolution(sol)) { loadSolutions(p.getId()); txtSourceCode.clear(); }
    }

    @FXML
    void handleDeleteSolution(ActionEvent event) {
        ModelSolution sel = tableSolutions.getSelectionModel().getSelectedItem();
        if (sel == null) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn solution cần xóa."); return; }
        solutionDAO.deleteResultsBySolutionId(sel.getId());
        if (solutionDAO.deleteSolution(sel.getId())) loadSolutions(sel.getProblemId());
    }

    @FXML
    void handleGenerateAiCode(ActionEvent event) {
        Problem p = cbProblemForSolution.getSelectionModel().getSelectedItem();
        if (p == null) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn bài tập."); return; }
        String lang = cbLanguage.getValue(); String expected = cbExpectedVerdict.getValue();
        Button btn = (Button) event.getSource(); String origText = btn.getText();
        btn.setText("Đang sinh..."); btn.setDisable(true);
        new Thread(() -> {
            String prompt = "Đề bài:\n" + p.getContentText() +
                "\n\nViết code " + lang + " với kết quả mong muốn: " + expected + ".\n" +
                (expected.equals("WA") ? "Cố tình viết sai logic." : expected.equals("TLE") ? "Viết thuật toán chậm." : "Viết thuật toán đúng và tối ưu.") +
                "\nYÊU CẦU BẮT BUỘC:" +
                "\n- Chỉ trả về duy nhất MÃ NGUỒN, tuyệt đối không giải thích." +
                "\n- KHÔNG dùng markdown headers (như # ) bên trong code." +
                "\n- Nếu là C++ hoặc Java, PHẢI dùng // để comment, tuyệt đối không dùng #." +
                "\n- Code phải compile được ngay.";
            String resp = AiService.generateContent(prompt);
            Platform.runLater(() -> {
                if (resp.startsWith("Lỗi")) { showAlert(Alert.AlertType.ERROR, "Lỗi", resp); }
                else {
                    String code = resp;
                    int si = code.indexOf("```"); if (si >= 0) { int ei = code.lastIndexOf("```"); if (ei > si) { code = code.substring(si+3, ei); int nl = code.indexOf('\n'); if (nl >= 0 && nl < 15) code = code.substring(nl+1); } }
                    txtSourceCode.setText(code.trim());
                }
                btn.setText(origText); btn.setDisable(false);
            });
        }).start();
    }

    @FXML
    void handleRunEvaluation(ActionEvent event) {
        ModelSolution sel = tableSolutions.getSelectionModel().getSelectedItem();
        if (sel == null) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn code trong bảng."); return; }
        sel.setSourceCode(txtSourceCode.getText());
        sel.setLanguage(cbLanguage.getValue());
        Problem p = problemDAO.getProblemById(sel.getProblemId());
        List<Testcase> tcs = testcaseDAO.getTestcasesByProblemId(sel.getProblemId());
        if (tcs.isEmpty()) {showAlert(Alert.AlertType.ERROR, "Lỗi", "Chưa có testcase!"); return; }
        
        Button btn = (Button) event.getSource(); String origText = btn.getText();
        btn.setText("Đang chấm..."); btn.setDisable(true);

        new Thread(() -> {
            solutionDAO.deleteResultsBySolutionId(sel.getId());
            List<SolutionResult> results = JudgeEngine.evaluate(p, sel, tcs);
            boolean allAC = true; boolean hasCE = false; int totalTime = 0;
            for (SolutionResult r : results) {
                if (r.getStatus().equals("CE")) { hasCE = true; allAC = false; solutionDAO.addSolutionResult(r); break; }
                solutionDAO.addSolutionResult(r); totalTime += r.getExecutionTime();
                if (!r.getStatus().equals("AC")) allAC = false;
            }
            String verdict = hasCE ? "CE" : allAC ? "AC" : "WA";
            if (!hasCE && !allAC) { for (SolutionResult r : results) { if (r.getStatus().equals("TLE")) { verdict = "TLE"; break; } if (r.getStatus().equals("RE")) { verdict = "RE"; break; } } }
            solutionDAO.updateActualVerdict(sel.getId(), verdict);
            solutionDAO.updateExecutionTime(sel.getId(), totalTime);
            final String fv = verdict; final int ft = totalTime;

            Platform.runLater(() -> {
                Dialog<Void> dlg = new Dialog<>();
                dlg.setTitle("Kết quả chấm bài");
                dlg.setHeaderText("Verdict: " + fv + " (" + ft + "ms)");
                VBox vb = new VBox(6); vb.setStyle("-fx-padding: 10;");
                for (int i = 0; i < results.size(); i++) {
                    SolutionResult r = results.get(i);
                    String color = r.getStatus().equals("AC") ? "#4CAF50" : "#F44336";
                    Label lbl = new Label("Test " + (i+1) + ": " + r.getStatus() + " (" + r.getExecutionTime() + "ms)");
                    lbl.setStyle("-fx-font-weight:bold;-fx-text-fill:" + color + ";-fx-font-size:14px;");
                    vb.getChildren().add(lbl);
                    if (!r.getErrorMessage().isEmpty()) {
                        Label d = new Label("   " + r.getErrorMessage()); d.setStyle("-fx-text-fill:#999;-fx-font-size:11px;"); d.setWrapText(true);
                        vb.getChildren().add(d);
                    }
                }
                ScrollPane sp = new ScrollPane(vb); sp.setFitToWidth(true); sp.setPrefSize(450, 300);
                dlg.getDialogPane().setContent(sp);
                dlg.getDialogPane().getButtonTypes().add(ButtonType.OK);
                dlg.showAndWait();
                loadSolutions(sel.getProblemId());
                btn.setText(origText); btn.setDisable(false);
            });
        }).start();
    }

    @FXML
    void handleStressTest(ActionEvent event) {
        final ModelSolution cur = tableSolutions.getSelectionModel().getSelectedItem();
        if (cur == null) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn code cần stress test."); return; }
        final Problem p = problemDAO.getProblemById(cur.getProblemId());
        final ModelSolution ref = solutionDAO.getACSolutionByProblemId(p.getId());
        if (ref == null) { showAlert(Alert.AlertType.ERROR, "Lỗi", "Cần có Code Chuẩn (AC) để đối chiếu."); return; }
        if (cur.getId() == ref.getId()) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Đang chọn chính Code Chuẩn. Hãy chọn code khác."); return; }

        // Ask user how many random tests to generate
        TextInputDialog tid = new TextInputDialog("5");
        tid.setTitle("Stress Test Options");
        tid.setHeaderText("Số lượng test muốn sinh");
        tid.setContentText("Nhập số test:");
        String inputCountStr = tid.showAndWait().orElse(null);
        if (inputCountStr == null) return;
        int inputCount = 5;
        try { inputCount = Math.max(1, Integer.parseInt(inputCountStr.trim())); } catch (Exception ex) { inputCount = 5; }
        final int finalInputCount = inputCount;

        final Button btn = (Button) event.getSource(); final String origText = btn.getText();
        btn.setText("Stress Testing..."); btn.setDisable(true);

        new Thread(() -> {
            try {
                String e1 = JudgeEngine.compileRefSolution(ref.getSourceCode(), ref.getLanguage());
                if (e1 != null) {
                    final String msg = "Reference compile lỗi:\n" + e1;
                    Platform.runLater(() -> { showAlert(Alert.AlertType.ERROR, "Compile Error (Reference)", msg); btn.setText(origText); btn.setDisable(false); });
                    return;
                }
                String e2 = JudgeEngine.compileRefSolution(cur.getSourceCode(), cur.getLanguage());
                if (e2 != null) {
                    final String msg = "Candidate compile lỗi:\n" + e2;
                    Platform.runLater(() -> { showAlert(Alert.AlertType.ERROR, "Compile Error (Candidate)", msg); btn.setText(origText); btn.setDisable(false); });
                    return;
                }

                String prompt = "Sinh ngẫu nhiên " + finalInputCount + " inputs cho bài:\n" + p.getContentText() + "\nTRẢ VỀ JSON MẢNG CẤU TRÚC: [{\"input\": \"...\", \"type\": \"...\", \"purpose\": \"...\"}] CHỈ JSON.";
                String resp = AiService.generateContent(prompt);
                // If AI failed, use fallback and notify
                if (resp == null || resp.startsWith("Lỗi")) {
                    Platform.runLater(() -> showAlert(Alert.AlertType.WARNING, "AI Fallback", "AI không khả dụng; đang dùng bộ sinh offline để tiếp tục."));
                    JSONArray fall = fallbackGenerateJsonTests(p, finalInputCount);
                    resp = fall.toString();
                }

                // Try to extract JSON array; sanitize if necessary
                int s = resp.indexOf('['); int e = resp.lastIndexOf(']');
                JSONArray arr = null;
                if (s >= 0 && e > s) {
                    String candidate = resp.substring(s, e + 1);
                    try {
                        arr = new JSONArray(candidate);
                    } catch (org.json.JSONException je) {
                        String cleaned = sanitizeJsonArray(candidate);
                        try {
                            arr = new JSONArray(cleaned);
                        } catch (org.json.JSONException je2) {
                            // fallback to offline generator
                            JSONArray fall = fallbackGenerateJsonTests(p, finalInputCount);
                            arr = fall;
                        }
                    }
                } else {
                    // fallback to offline generator
                    JSONArray fall = fallbackGenerateJsonTests(p, finalInputCount);
                    arr = fall;
                }

                // If AI returned fewer cases than requested, append fallback-generated to reach count
                if (arr.length() < finalInputCount) {
                    JSONArray extra = fallbackGenerateJsonTests(p, finalInputCount - arr.length());
                    for (int ii = 0; ii < extra.length(); ii++) arr.put(extra.getJSONObject(ii));
                }

                // Deduplicate generated tests against existing testcases in DB and internally
                Set<String> seen = new HashSet<>();
                try {
                    List<Testcase> existing = testcaseDAO.getTestcasesByProblemId(p.getId());
                    for (Testcase t : existing) {
                        if (t.getInputData() != null) seen.add(t.getInputData().trim());
                    }
                } catch (Exception ex) {
                    // ignore DB read errors; continue with internal dedupe
                }

                JSONArray unique = new JSONArray();
                for (int ii = 0; ii < arr.length() && unique.length() < finalInputCount; ii++) {
                    JSONObject to = arr.getJSONObject(ii);
                    String inp = to.optString("input", "").trim();
                    if (inp.isEmpty()) continue;
                    if (seen.add(inp)) unique.put(to);
                }

                // If not enough unique tests, attempt to generate more (few attempts)
                int attempts = 0;
                while (unique.length() < finalInputCount && attempts < 5) {
                    JSONArray extra = fallbackGenerateJsonTests(p, finalInputCount - unique.length());
                    for (int ii = 0; ii < extra.length() && unique.length() < finalInputCount; ii++) {
                        JSONObject to = extra.getJSONObject(ii);
                        String inp = to.optString("input", "").trim();
                        if (inp.isEmpty()) continue;
                        if (seen.add(inp)) unique.put(to);
                    }
                    attempts++;
                }

                arr = unique;

                // Prepare report
                String reportDir = System.getProperty("user.dir") + File.separator + "temp_judge" + File.separator + "stress_reports";
                Files.createDirectories(Paths.get(reportDir));
                String reportPath = reportDir + File.separator + "stress_report_" + System.currentTimeMillis() + ".txt";
                StringBuilder reportSb = new StringBuilder();
                reportSb.append("Stress Test Report\n");
                reportSb.append("Problem: ").append(p.getTitle()).append(" (id=").append(p.getId()).append(")\n");
                reportSb.append("Reference solution id: ").append(ref.getId()).append(" | Candidate id: ").append(cur.getId()).append("\n");
                reportSb.append("Requested tests: ").append(finalInputCount).append("\n\n");

                List<JSONObject> failures = new ArrayList<>();

                int ran = 0;
                for (int i = 0; i < arr.length() && ran < finalInputCount; i++) {
                    JSONObject testObj = arr.getJSONObject(i);
                    String inp = testObj.optString("input", "");
                    String type = testObj.optString("type", "unknown");
                    String purpose = testObj.optString("purpose", "");
                    if (inp == null || inp.trim().isEmpty()) continue;
                    if (!inp.endsWith("\n")) inp += "\n";
                    ran++;

                    reportSb.append("--- Test #").append(ran).append(" ---\n");
                    reportSb.append("Type: ").append(type).append(" | Purpose: ").append(purpose).append("\n");
                    reportSb.append("Input:\n").append(inp).append("\n");

                    // Validate input
                    if (p.getValidatorCode() != null && !p.getValidatorCode().trim().isEmpty()) {
                        String valErr = JudgeEngine.runValidator(p.getValidatorCode(), p.getValidatorLanguage(), inp);
                        if (valErr != null) {
                            reportSb.append("Validator REJECTED: ").append(valErr).append("\n\n");
                            continue; // skip invalid inputs
                        }
                    }

                    String expO = JudgeEngine.executeRefSolution(ref.getLanguage(), inp, p.getTimeLimit());
                    String actO = JudgeEngine.executeRefSolution(cur.getLanguage(), inp, p.getTimeLimit());
                    reportSb.append("Reference Output:\n").append(expO).append("\n");
                    reportSb.append("Candidate Output:\n").append(actO).append("\n");

                    if (expO.startsWith("ERROR:")) {
                        reportSb.append("Reference ERROR: ").append(expO).append("\n\n");
                        // treat as failure
                        JSONObject fail = new JSONObject();
                        fail.put("input", inp);
                        fail.put("exp", expO);
                        fail.put("act", actO);
                        fail.put("type", type);
                        fail.put("purpose", purpose);
                        failures.add(fail);
                    } else if (actO.startsWith("ERROR:") || !expO.trim().equals(actO.trim())) {
                        reportSb.append("Mismatch detected\n\n");
                        JSONObject fail = new JSONObject();
                        fail.put("input", inp);
                        fail.put("exp", expO);
                        fail.put("act", actO);
                        fail.put("type", type);
                        fail.put("purpose", purpose);
                        failures.add(fail);
                    } else {
                        reportSb.append("Match\n\n");
                    }
                }

                // write report
                try { Files.writeString(Paths.get(reportPath), reportSb.toString()); } catch (Exception ex) { /* ignore */ }

                final String fReport = reportPath;
                final List<JSONObject> fFails = failures;
                final int tested = ran;
                Platform.runLater(() -> {
                    if (!fFails.isEmpty()) {
                        StringBuilder msg = new StringBuilder();
                        msg.append("Phát hiện ").append(fFails.size()).append(" failing cases trên ").append(tested).append(" tests.\n");
                        msg.append("Báo cáo đã lưu: ").append(fReport).append("\n\n");
                        msg.append("Bạn có muốn lưu tất cả failing inputs vào Testcases (hidden + AI Generated)?");
                        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg.toString(), ButtonType.YES, ButtonType.NO);
                        a.setTitle("Stress Test Results");
                        java.util.Optional<ButtonType> res = a.showAndWait();
                        if (res.isPresent() && res.get() == ButtonType.YES) {
                            int added = 0;
                            for (JSONObject fn : fFails) {
                                String inp = fn.optString("input", "");
                                String exp = fn.optString("exp", "");
                                String typ = fn.optString("type", "");
                                String pur = fn.optString("purpose", "");
                                if (!inp.endsWith("\n")) inp += "\n";
                                Testcase tc = new Testcase(0, p.getId(), inp, exp, true, true, "[StressFail] " + typ + " - " + pur);
                                if (testcaseDAO.addTestcase(tc)) added++;
                            }
                            showAlert(Alert.AlertType.INFORMATION, "Đã lưu", "Đã lưu " + added + " failing testcases.");
                            loadTestcases(p.getId());
                        }
                    } else {
                        showAlert(Alert.AlertType.INFORMATION, "OK", "Không tìm thấy failing cases trên " + tested + " tests. Báo cáo: " + fReport);
                    }
                    btn.setText(origText); btn.setDisable(false);
                });

            } catch (Exception ex) {
                Platform.runLater(() -> { showAlert(Alert.AlertType.ERROR, "Lỗi", ex.getMessage()); btn.setText(origText); btn.setDisable(false); });
            }
        }).start();
    }

    // ==================== UTILS ====================
    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type); a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
