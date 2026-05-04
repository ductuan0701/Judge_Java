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

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import org.json.JSONArray;
import org.json.JSONObject;

import java.sql.Connection;
import java.util.List;
import java.util.Random;

public class MainController {

    @FXML private Button btnConnectDb;

    private ProblemDAO problemDAO = new ProblemDAO();
    private TestcaseDAO testcaseDAO = new TestcaseDAO();
    private ModelSolutionDAO solutionDAO = new ModelSolutionDAO();

    // --- TAB 1: PROBLEMS ---
    @FXML private TextField txtProblemTitle;
    @FXML private TextArea txtProblemContent;
    @FXML private TextField txtImageUrl;
    @FXML private TextField txtTimeLimit;
    @FXML private TextField txtMemoryLimit;
    @FXML private TextArea txtCheckerCode;
    
    @FXML private TableView<Problem> tableProblems;
    @FXML private TableColumn<Problem, Integer> colProblemId;
    @FXML private TableColumn<Problem, String> colProblemTitle;
    @FXML private TableColumn<Problem, Integer> colTimeLimit;
    @FXML private TableColumn<Problem, Integer> colMemoryLimit;

    private ObservableList<Problem> problemList = FXCollections.observableArrayList();

    // --- TAB 2: TESTCASES ---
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

    // --- TAB 3: MODEL SOLUTIONS ---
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
        System.out.println("MainController initialized.");
        setupProblemTable();
        setupTestcaseTable();
        setupSolutionTable();
        setupComboBoxes();
        
        loadProblems();
    }

    @FXML
    void handleConnectDb(ActionEvent event) {
        Connection conn = Database.getConnection();
        if (conn != null) {
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã kết nối cơ sở dữ liệu thành công!");
            btnConnectDb.setText("Đã kết nối");
            btnConnectDb.setStyle("-fx-background-color: #4CAF50;");
            btnConnectDb.setDisable(true);
            loadProblems();
        } else {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể kết nối cơ sở dữ liệu. Vui lòng kiểm tra cấu hình.");
        }
    }

    // ==========================================
    // TAB 1 LOGIC
    // ==========================================
    private void setupProblemTable() {
        colProblemId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProblemTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colTimeLimit.setCellValueFactory(new PropertyValueFactory<>("timeLimit"));
        colMemoryLimit.setCellValueFactory(new PropertyValueFactory<>("memoryLimit"));
        tableProblems.setItems(problemList);
        
        // Khi click vào 1 row, load dữ liệu vào form (mô phỏng Edit nhưng chưa làm nút update riêng)
        tableProblems.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtProblemTitle.setText(newSel.getTitle());
                txtProblemContent.setText(newSel.getContentText());
                txtImageUrl.setText(newSel.getImageUrl());
                txtTimeLimit.setText(String.valueOf(newSel.getTimeLimit()));
                txtMemoryLimit.setText(String.valueOf(newSel.getMemoryLimit()));
                txtCheckerCode.setText(newSel.getCheckerCode());
            }
        });
    }

    private void loadProblems() {
        if (Database.getConnection() == null) return;
        problemList.clear();
        problemList.addAll(problemDAO.getAllProblems());
        
        // Cập nhật ComboBox ở Tab 2, 3
        cbProblemForTestcase.setItems(problemList);
        cbProblemForSolution.setItems(problemList);
    }

    @FXML
    void handleSaveProblem(ActionEvent event) {
        if (txtProblemTitle.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng nhập tên bài tập.");
            return;
        }
        
        int timeLimit = txtTimeLimit.getText().isEmpty() ? 1000 : Integer.parseInt(txtTimeLimit.getText());
        int memoryLimit = txtMemoryLimit.getText().isEmpty() ? 256 : Integer.parseInt(txtMemoryLimit.getText());

        Problem p = new Problem(
                0, txtProblemTitle.getText(), txtProblemContent.getText(), txtImageUrl.getText(),
                timeLimit, memoryLimit, txtCheckerCode.getText(), "C++" // Default
        );

        if (problemDAO.addProblem(p)) {
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm bài tập mới!");
            loadProblems();
            clearProblemForm();
        } else {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể lưu bài tập vào CSDL.");
        }
    }

    private void clearProblemForm() {
        txtProblemTitle.clear();
        txtProblemContent.clear();
        txtImageUrl.clear();
        txtTimeLimit.clear();
        txtMemoryLimit.clear();
        txtCheckerCode.clear();
    }

    // ==========================================
    // TAB 2 LOGIC
    // ==========================================
    private void setupTestcaseTable() {
        colTestcaseId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colInput.setCellValueFactory(new PropertyValueFactory<>("inputData"));
        colOutput.setCellValueFactory(new PropertyValueFactory<>("expectedOutput"));
        colIsAi.setCellValueFactory(new PropertyValueFactory<>("isAiGenerated"));
        colExplanation.setCellValueFactory(new PropertyValueFactory<>("aiExplanation"));
        tableTestcases.setItems(testcaseList);

        cbProblemForTestcase.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) loadTestcases(newSel.getId());
        });
    }

    private void loadTestcases(int problemId) {
        testcaseList.clear();
        testcaseList.addAll(testcaseDAO.getTestcasesByProblemId(problemId));
    }

    @FXML
    void handleSaveTestcase(ActionEvent event) {
        Problem p = cbProblemForTestcase.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn bài tập trước.");
            return;
        }

        Testcase tc = new Testcase(0, p.getId(), txtInputData.getText(), txtExpectedOutput.getText(),
                chkIsHidden.isSelected(), chkIsAiGenerated.isSelected(), txtAiExplanation.getText());

        if (testcaseDAO.addTestcase(tc)) {
            loadTestcases(p.getId());
            txtInputData.clear(); txtExpectedOutput.clear(); txtAiExplanation.clear();
        }
    }

    @FXML
    void handleGenerateAiTestcase(ActionEvent event) {
        Problem p = cbProblemForTestcase.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn bài tập trước khi gọi AI.");
            return;
        }
        
        Button btn = (Button) event.getSource();
        String originalText = btn.getText();
        btn.setText("Đang xử lý...");
        btn.setDisable(true);
        
        new Thread(() -> {
            String prompt = "Đề bài:\n" + p.getContentText() + 
                "\n\nĐóng vai trò là một chuyên gia ra đề thi lập trình. Hãy sinh ra một bộ TỐI THIỂU 5 TESTCASE CHUẨN để kiểm tra toàn diện bài toán trên. Bộ testcase cần bao phủ các loại sau:\n" +
                "1. Test cơ bản: Input nhỏ, dễ kiểm tra logic cơ bản.\n" +
                "2. Test biên (Edge cases): Giá trị min/max, mảng rỗng, dữ liệu trùng lặp, n = 0, 1.\n" +
                "3. Test ngẫu nhiên: Input ngẫu nhiên để kiểm tra độ ổn định.\n" +
                "4. Test stress: Các giá trị input phải CỰC LỚN (ví dụ 10^9) ĐỂ ÉP TIME LIMIT. Lưu ý: TUYỆT ĐỐI KHÔNG sinh ra mảng hoặc danh sách có quá 50 phần tử vì sẽ làm tràn bộ nhớ phản hồi.\n" +
                "5. Test bẫy: Các trường hợp dễ sai thuật toán (Greedy sai, tràn số Integer overflow, sai số thập phân).\n\n" +
                "Trả về KẾT QUẢ ĐÚNG CHUẨN JSON ARRAY gồm các object: [{\"input\": \"...\", \"output\": \"...\", \"explanation\": \"...\"}]. " +
                "Trong phần explanation, hãy giải thích rõ testcase này thuộc loại nào trong 5 loại trên và mục đích là gì. Chỉ trả về JSON, không kèm bất kỳ markdown hay text nào khác.";
                
            String responseText = AiService.generateContent(prompt);
            
            Platform.runLater(() -> {
                try {
                    if (responseText.startsWith("Lỗi")) {
                        throw new Exception(responseText);
                    }
                    String cleanJson = responseText;
                    int start = cleanJson.indexOf('[');
                    int end = cleanJson.lastIndexOf(']');
                    if (start >= 0 && end > start) {
                        cleanJson = cleanJson.substring(start, end + 1);
                    } else {
                        throw new Exception("AI không trả về JSON Array hợp lệ. Phản hồi: " + responseText);
                    }
                    JSONArray arr = new JSONArray(cleanJson);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        String inp = obj.optString("input", "") + "\n";
                        String out = obj.optString("output", "") + "\n";
                        String exp = obj.optString("explanation", "");
                        
                        Testcase aiTc = new Testcase(0, p.getId(), inp, out, true, true, "AI: " + exp);
                        testcaseDAO.addTestcase(aiTc);
                    }
                    showAlert(Alert.AlertType.INFORMATION, "Thành công", "AI đã sinh thành công " + arr.length() + " testcases!");
                    loadTestcases(p.getId());
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi phân tích AI", "Không thể đọc dữ liệu JSON từ AI:\n" + responseText);
                } finally {
                    btn.setText(originalText);
                    btn.setDisable(false);
                }
            });
        }).start();
    }

    // ==========================================
    // TAB 3 LOGIC
    // ==========================================
    private void setupComboBoxes() {
        cbLanguage.setItems(FXCollections.observableArrayList("C++", "Java", "Python"));
        cbLanguage.getSelectionModel().selectFirst();

        cbExpectedVerdict.setItems(FXCollections.observableArrayList("AC", "WA", "TLE", "RE"));
        cbExpectedVerdict.getSelectionModel().selectFirst();
        
        // Định dạng hiển thị Tên Bài Tập trên ComboBox
        StringConverter<Problem> converter = new StringConverter<>() {
            @Override
            public String toString(Problem object) {
                return object == null ? "" : object.getId() + " - " + object.getTitle();
            }
            @Override
            public Problem fromString(String string) { return null; }
        };
        cbProblemForTestcase.setConverter(converter);
        cbProblemForSolution.setConverter(converter);
    }

    private void setupSolutionTable() {
        colSolId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSolLang.setCellValueFactory(new PropertyValueFactory<>("language"));
        colSolExpected.setCellValueFactory(new PropertyValueFactory<>("expectedVerdict"));
        colSolActual.setCellValueFactory(new PropertyValueFactory<>("actualVerdict"));
        tableSolutions.setItems(solutionList);

        cbProblemForSolution.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) loadSolutions(newSel.getId());
        });
    }

    private void loadSolutions(int problemId) {
        solutionList.clear();
        solutionList.addAll(solutionDAO.getSolutionsByProblemId(problemId));
    }

    @FXML
    void handleSaveSolution(ActionEvent event) {
        Problem p = cbProblemForSolution.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn bài tập.");
            return;
        }

        ModelSolution sol = new ModelSolution(0, p.getId(), txtSourceCode.getText(),
                cbLanguage.getValue(), cbExpectedVerdict.getValue(), "Pending", false, 0);

        if (solutionDAO.addSolution(sol)) {
            loadSolutions(p.getId());
            txtSourceCode.clear();
        }
    }

    @FXML
    void handleGenerateAiCode(ActionEvent event) {
        Problem p = cbProblemForSolution.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn bài tập.");
            return;
        }

        String lang = cbLanguage.getValue();
        String expected = cbExpectedVerdict.getValue();

        Button btn = (Button) event.getSource();
        String originalText = btn.getText();
        btn.setText("Đang sinh code...");
        btn.setDisable(true);

        new Thread(() -> {
            String prompt = "Đề bài:\n" + p.getContentText() + 
                "\n\nHãy viết một đoạn code bằng ngôn ngữ " + lang + " giải bài toán này. " +
                "QUAN TRỌNG: Đoạn code này phải có kết quả chấm điểm mong muốn là " + expected + ".\n" +
                (expected.equals("WA") ? "Hãy cố tình viết sai logic một chút để kết quả ra Wrong Answer." : 
                 expected.equals("TLE") ? "Hãy cố tình viết một vòng lặp vô hạn hoặc thuật toán chậm (O(N^2) hoặc O(2^N)) để bị Time Limit Exceeded." :
                 "Hãy viết thuật toán đúng đắn và tối ưu nhất để được Accepted.") +
                "\nChỉ trả về MÃ NGUỒN (không kèm giải thích, không dùng markdown ```" + lang + " hay ```).";
                
            String responseText = AiService.generateContent(prompt);
            
            Platform.runLater(() -> {
                if (responseText.startsWith("Lỗi")) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi AI", responseText);
                } else {
                    String cleanCode = responseText;
                    int startCode = cleanCode.indexOf("```");
                    if (startCode >= 0) {
                        int endCode = cleanCode.lastIndexOf("```");
                        if (endCode > startCode) {
                            cleanCode = cleanCode.substring(startCode + 3, endCode);
                            // Xóa tên ngôn ngữ (ví dụ: cpp, python) ở đầu nếu có
                            int firstNewLine = cleanCode.indexOf('\n');
                            if (firstNewLine >= 0 && firstNewLine < 15) {
                                cleanCode = cleanCode.substring(firstNewLine + 1);
                            }
                        }
                    }
                    txtSourceCode.setText(cleanCode.trim());
                    showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã sinh code " + expected + " thành công!");
                }
                btn.setText(originalText);
                btn.setDisable(false);
            });
        }).start();
    }

    @FXML
    void handleRunEvaluation(ActionEvent event) {
        ModelSolution selectedSol = tableSolutions.getSelectionModel().getSelectedItem();
        if (selectedSol == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn một Code Mẫu trong bảng để chạy chấm điểm.");
            return;
        }

        // MOCK EVALUATION: Lấy toàn bộ testcase của bài tập này và giả vờ chạy
        List<Testcase> testcases = testcaseDAO.getTestcasesByProblemId(selectedSol.getProblemId());
        if (testcases.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Bài tập này chưa có testcase nào!");
            return;
        }

        Random rand = new Random();
        boolean isAllPassed = true;
        
        for (Testcase tc : testcases) {
            String status = "AC";
            if (selectedSol.getExpectedVerdict().equals("WA") && rand.nextInt(100) < 80) status = "WA";
            if (selectedSol.getExpectedVerdict().equals("TLE")) status = "TLE";
            
            SolutionResult res = new SolutionResult(0, selectedSol.getId(), tc.getId(), status, rand.nextInt(1000), rand.nextInt(50000), "");
            solutionDAO.addSolutionResult(res);
            
            if (!status.equals("AC")) isAllPassed = false;
        }
        
        String finalVerdict = isAllPassed ? "AC" : selectedSol.getExpectedVerdict().equals("TLE") ? "TLE" : "WA";
        solutionDAO.updateActualVerdict(selectedSol.getId(), finalVerdict);
        
        showAlert(Alert.AlertType.INFORMATION, "Hoàn thành", "Đã chạy chấm điểm xong! Kết quả cuối: " + finalVerdict + 
                "\n(Đây là kết quả giả lập mô phỏng hệ thống biên dịch)");
        
        loadSolutions(selectedSol.getProblemId());
    }

    // ==========================================
    // UTILS
    // ==========================================
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
