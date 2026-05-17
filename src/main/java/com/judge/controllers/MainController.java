package com.judge.controllers;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;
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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

public class MainController {
    @FXML
    private Button btnConnectDb;
    private ProblemDAO problemDAO = new ProblemDAO();
    private TestcaseDAO testcaseDAO = new TestcaseDAO();
    private ModelSolutionDAO solutionDAO = new ModelSolutionDAO();
    @FXML
    private TextField txtProblemTitle;
    @FXML
    private TextArea txtProblemContent;
    @FXML
    private TextField txtImageUrl;
    @FXML
    private TextField txtTimeLimit;
    @FXML
    private TextField txtMemoryLimit;
    @FXML
    private TextArea txtCheckerCode;
    @FXML
    private TextArea txtValidatorCode;
    @FXML
    private TableView<Problem> tableProblems;
    @FXML
    private TableColumn<Problem, Integer> colProblemId;
    @FXML
    private TableColumn<Problem, String> colProblemTitle;
    @FXML
    private TableColumn<Problem, Integer> colTimeLimit;
    @FXML
    private TableColumn<Problem, Integer> colMemoryLimit;
    private ObservableList<Problem> problemList = FXCollections.observableArrayList();
    private byte[] selectedImageData;
    private String selectedImageMimeType;
    @FXML
    private ComboBox<Problem> cbProblemForTestcase;
    @FXML
    private TextArea txtInputData;
    @FXML
    private TextArea txtExpectedOutput;
    @FXML
    private TextField txtAiExplanation;
    @FXML
    private CheckBox chkIsHidden;
    @FXML
    private CheckBox chkIsAiGenerated;
    @FXML
    private TableView<Testcase> tableTestcases;
    @FXML
    private TableColumn<Testcase, Integer> colTestcaseId;
    @FXML
    private TableColumn<Testcase, String> colInput;
    @FXML
    private TableColumn<Testcase, String> colOutput;
    @FXML
    private TableColumn<Testcase, Boolean> colIsAi;
    @FXML
    private TableColumn<Testcase, String> colExplanation;
    private ObservableList<Testcase> testcaseList = FXCollections.observableArrayList();
    @FXML
    private ComboBox<Problem> cbProblemForSolution;
    @FXML
    private ComboBox<String> cbLanguage;
    @FXML
    private ComboBox<String> cbExpectedVerdict;
    @FXML
    private TextArea txtSourceCode;
    @FXML
    private TableView<ModelSolution> tableSolutions;
    @FXML
    private TableColumn<ModelSolution, Integer> colSolId;
    @FXML
    private TableColumn<ModelSolution, String> colSolLang;
    @FXML
    private TableColumn<ModelSolution, String> colSolExpected;
    @FXML
    private TableColumn<ModelSolution, String> colSolActual;
    private ObservableList<ModelSolution> solutionList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupProblemTable();
        setupTestcaseTable();
        setupSolutionTable();
        setupComboBoxes();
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

    private void setupProblemTable() {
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
        if (Database.getConnection() == null)
            return;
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
        String cl = (cc != null && !cc.trim().isEmpty())
                ? ((cc.contains("import ") || cc.contains("def ") || cc.contains("print(")) ? "Python" : "C++")
                : "";
        String vc = txtValidatorCode.getText();
        String vl = (vc != null && !vc.trim().isEmpty())
                ? ((vc.contains("import ") || vc.contains("def ") || vc.contains("print(")) ? "Python" : "C++")
                : "";
        Problem selected = tableProblems.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selected.setTitle(txtProblemTitle.getText());
            selected.setContentText(txtProblemContent.getText());
            selected.setImageUrl(txtImageUrl.getText());
            selected.setImageData(selectedImageData);
            selected.setTimeLimit(tl);
            selected.setMemoryLimit(ml);
            selected.setCheckerCode(cc);
            selected.setCheckerLanguage(cl);
            selected.setValidatorCode(vc);
            selected.setValidatorLanguage(vl);
            if (problemDAO.updateProblem(selected)) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật!");
                loadProblems();
                clearProblemForm();
            }
        } else {
            try {
                if (cc != null && !cc.trim().isEmpty() && ("c++".equalsIgnoreCase(cl) || "java".equalsIgnoreCase(cl))) {
                    String chkErr = JudgeEngine.compileRefSolution(cc, cl);
                    if (chkErr != null) {
                        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                                "Checker có lỗi khi biên dịch:\n" + chkErr + "\n\nBạn có muốn lưu vẫn tiếp tục?",
                                ButtonType.YES, ButtonType.NO);
                        a.setTitle("Lỗi biên dịch Checker");
                        java.util.Optional<ButtonType> och = a.showAndWait();
                        if (och.isPresent() && och.get() == ButtonType.NO)
                            return;
                    }
                }
                if (vc != null && !vc.trim().isEmpty() && ("c++".equalsIgnoreCase(vl) || "java".equalsIgnoreCase(vl))) {
                    String valErr = JudgeEngine.compileRefSolution(vc, vl);
                    if (valErr != null) {
                        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                                "Validator có lỗi khi biên dịch:\n" + valErr + "\n\nBạn có muốn lưu vẫn tiếp tục?",
                                ButtonType.YES, ButtonType.NO);
                        a.setTitle("Lỗi biên dịch Validator");
                        java.util.Optional<ButtonType> ovr = a.showAndWait();
                        if (ovr.isPresent() && ovr.get() == ButtonType.NO)
                            return;
                    }
                }
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể kiểm tra compile: " + ex.getMessage());
            }
            Problem p = new Problem(0, txtProblemTitle.getText(), txtProblemContent.getText(), txtImageUrl.getText(),
                    selectedImageData, tl, ml, cc, cl, vc, vl);
            if (problemDAO.addProblem(p)) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm bài tập!");
                loadProblems();
                clearProblemForm();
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
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Xóa bài \"" + selected.getTitle() + "\"? (Toàn bộ testcase và solution liên quan cũng sẽ bị xóa)",
                ButtonType.YES, ButtonType.NO);
        java.util.Optional<ButtonType> cres = confirm.showAndWait();
        if (cres.isPresent() && cres.get() == ButtonType.YES) {
            if (problemDAO.deleteProblem(selected.getId())) {
                showAlert(Alert.AlertType.INFORMATION, "Đã xóa", "Xóa thành công!");
                loadProblems();
                clearProblemForm();
            }
        }
    }

    private void clearProblemForm() {
        txtProblemTitle.clear();
        txtProblemContent.clear();
        txtImageUrl.clear();
        txtTimeLimit.clear();
        txtMemoryLimit.clear();
        txtCheckerCode.clear();
        if (txtValidatorCode != null)
            txtValidatorCode.clear();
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
                new FileChooser.ExtensionFilter("All Files", "*.*"));
        File file = fileChooser.showOpenDialog(txtImageUrl.getScene().getWindow());
        if (file != null) {
            try {
                selectedImageData = Files.readAllBytes(file.toPath());
                selectedImageMimeType = guessImageMimeType(file.getName());
                txtImageUrl.setText(file.getAbsolutePath());
                showAlert(Alert.AlertType.INFORMATION, "Thành công",
                        "Đã chọn ảnh: " + file.getName() + " (" + (selectedImageData.length / 1024) + " KB)");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể đọc file ảnh: " + e.getMessage());
            }
        }
    }

    @FXML
    void handleViewImage(ActionEvent event) {
        byte[] imgData = selectedImageData;
        if (imgData == null || imgData.length == 0) {
            String path = txtImageUrl.getText();
            if (path != null && !path.trim().isEmpty()) {
                try {
                    File f = new File(path.trim());
                    if (f.exists())
                        imgData = Files.readAllBytes(f.toPath());
                } catch (Exception e) {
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
        btn.setText("Đang sinh...");
        btn.setDisable(true);
        final byte[] imgData = selectedImageData;
        final String imgMime = selectedImageMimeType;
        new Thread(() -> {
            String prompt = "Đề bài:\n" + txtProblemContent.getText() +
                    "\n\nBạn là chuyên gia viết Custom Checker (Trọng tài) cho các bài thi competitive programming (ICPC/IOI)."
                    +
                    "\n\nNHIỆM VỤ: Viết code checker cho bài toán trên." +
                    "\nChecker sẽ nhận 3 file: input, output (kết quả của thí sinh), answer (đáp án chuẩn)." +
                    "\n\nQUY TẮC CHẤM:" +
                    "\n- Nếu bài chỉ có 1 đáp án duy nhất: so khớp chính xác (bỏ qua khoảng trắng, tab, dấu xuống dòng thừa)."
                    +
                    "\n- Nếu bài có nhiều đáp án đúng: checker phải đọc input và kiểm tra xem tính toán của thí sinh trong file output có hợp lệ không."
                    +
                    "\n- Nếu bài có số thập phân (floating point): cho phép sai số epsilon (thường 1e-6 hoặc 1e-9)." +
                    "\n- Nếu file output của thí sinh bị rỗng, thiếu dữ liệu, hoặc in ra chữ thay vì số: bắt buộc đánh rớt (WA)."
                    +
                    "\n\nFORMAT CODE (CỰC KỲ QUAN TRỌNG):" +
                    "\n- Ưu tiên viết bằng C++ (nếu không được thì dùng Python 3)." +
                    "\n- C++: Đọc từ 3 file được truyền qua tham số dòng lệnh: argv[1] (input), argv[2] (output thí sinh), argv[3] (đáp án chuẩn)."
                    +
                    "\n- Python: Đọc từ sys.argv[1], sys.argv[2], sys.argv[3]." +
                    "\n- QUYẾT ĐỊNH KẾT QUẢ DỰA VÀO EXIT CODE (Không quan trọng in ra màn hình):" +
                    "\n  + Để báo bài đúng (AC): Trả về exit code 0 (Ví dụ C++: return 0; Python: sys.exit(0))." +
                    "\n  + Để báo bài sai (WA): Trả về exit code khác 0 (Ví dụ C++: return 1; Python: sys.exit(1))." +
                    "\n\nNếu có ảnh đính kèm, hãy phân tích ảnh để hiểu thêm đề bài." +
                    "\n\nCHỈ TRẢ VỀ DUY NHẤT MÃ NGUỒN, không dùng markdown, không giải thích.";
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
                    int si = code.indexOf("```");
                    if (si >= 0) {
                        int ei = code.lastIndexOf("```");
                        if (ei > si) {
                            code = code.substring(si + 3, ei);
                            int nl = code.indexOf('\n');
                            if (nl >= 0 && nl < 15)
                                code = code.substring(nl + 1);
                        }
                    }
                    txtCheckerCode.setText(code.trim());
                }
                btn.setText(origText);
                btn.setDisable(false);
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
        btn.setText("Đang sinh...");
        btn.setDisable(true);
        final byte[] imgData = selectedImageData;
        final String imgMime = selectedImageMimeType;
        new Thread(() -> {
            String prompt = "Đề bài:\n" + txtProblemContent.getText() +
                    "\n\nBạn là chuyên gia viết Validator (Chương trình kiểm tra dữ liệu đầu vào) cho các kỳ thi ICPC/IOI."
                    +
                    "\n\nNHIỆM VỤ: Viết mã nguồn Validator để kiểm tra xem file Input do hệ thống (hoặc AI khác) sinh ra có tuân thủ TUYỆT ĐỐI các ràng buộc của đề bài hay không."
                    +
                    "\n\nQUY TẮC BẮT BUỘC:" +
                    "\n- 1. ĐỌC DỮ LIỆU TỪ STDIN: Đọc thẳng từ luồng chuẩn đầu vào (cin trong C++, sys.stdin trong Python), tuyệt đối KHÔNG đọc từ file vật lý hay argv."
                    +
                    "\n- 2. KIỂM TRA CHẶT CHẼ: Rà soát số lượng phần tử, kiểu dữ liệu, và giới hạn (range) của từng biến đúng như đề bài mô tả."
                    +
                    "\n- 3. KIỂM TRA EOF (End of File): Đảm bảo sau khi đọc đủ dữ liệu, không còn bất kỳ dữ liệu rác/số thừa nào ở cuối file."
                    +
                    "\n- 4. NẾU HỢP LỆ (VALID): Kết thúc chương trình với exit code 0 (Ví dụ: return 0;). TUYỆT ĐỐI KHÔNG in ra bất kỳ chữ gì (như 'AC' hay 'Valid') ra stdout."
                    +
                    "\n- 5. NẾU SAI PHẠM (INVALID): In chi tiết lý do lỗi ra luồng Standard Error (cerr trong C++, sys.stderr trong Python) và kết thúc với exit code khác 0 (Ví dụ: return 1;)."
                    +
                    "\n\nFORMAT CODE:" +
                    "\n- Ưu tiên viết bằng C++ (nếu không được thì dùng Python 3)." +
                    "\n- Code phải hoàn chỉnh, có include/import đầy đủ và compile/run được ngay." +
                    "\n\nNếu có ảnh đính kèm, hãy phân tích ảnh để hiểu thêm các giới hạn (constraints)." +
                    "\n\nCHỈ TRẢ VỀ DUY NHẤT MÃ NGUỒN, không dùng markdown, không giải thích.";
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
                    int si = code.indexOf("```");
                    if (si >= 0) {
                        int ei = code.lastIndexOf("```");
                        if (ei > si) {
                            code = code.substring(si + 3, ei);
                            int nl = code.indexOf('\n');
                            if (nl >= 0 && nl < 15)
                                code = code.substring(nl + 1);
                        }
                    }
                    txtValidatorCode.setText(code.trim());
                }
                btn.setText(origText);
                btn.setDisable(false);
            });
        }).start();
    }

    private String guessImageMimeType(String filename) {
        if (filename == null)
            return "image/png";
        String lower = filename.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg"))
            return "image/jpeg";
        if (lower.endsWith(".gif"))
            return "image/gif";
        if (lower.endsWith(".bmp"))
            return "image/bmp";
        if (lower.endsWith(".webp"))
            return "image/webp";
        return "image/png";
    }

    private void setupTestcaseTable() {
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
            if (n != null)
                loadTestcases(n.getId());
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
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn bài tập trước.");
            return;
        }
        Testcase tc = new Testcase(0, p.getId(), txtInputData.getText(), txtExpectedOutput.getText(),
                chkIsHidden.isSelected(), chkIsAiGenerated.isSelected(), txtAiExplanation.getText());
        if (testcaseDAO.addTestcase(tc)) {
            loadTestcases(p.getId());
        }
    }

    @FXML
    void handleDeleteTestcase(ActionEvent event) {
        Testcase sel = tableTestcases.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn testcase cần xóa.");
            return;
        }
        if (testcaseDAO.deleteTestcase(sel.getId())) {
            Problem p = cbProblemForTestcase.getSelectionModel().getSelectedItem();
            if (p != null)
                loadTestcases(p.getId());
        }
    }

    @FXML
    void handleGenerateAiTestcase(ActionEvent event) {
        Problem p = cbProblemForTestcase.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn bài tập trước.");
            return;
        }
        ModelSolution refSol = solutionDAO.getACSolutionByProblemId(p.getId());
        if (refSol == null) {
            showAlert(Alert.AlertType.ERROR, "Lỗi",
                    "Cần có ít nhất 1 Code Chuẩn (AC) ở Tab 3 trước khi sinh testcase.");
            return;
        }
        Button btn = (Button) event.getSource();
        String origText = btn.getText();
        btn.setText("Đang sinh...");
        btn.setDisable(true);
        new Thread(() -> {
            String prompt = "Đề bài:\n" + p.getContentText() +
                    "\n\nBạn là chuyên gia ra đề thi Competitive Programming (ICPC/IOI)." +
                    "\nNHIỆM VỤ: Viết MỘT SCRIPT PYTHON 3 duy nhất đóng vai trò là Testcase Generator." +
                    "\n\nYÊU CẦU CHO SCRIPT:" +
                    "\n- Sử dụng thư viện `random` để sinh dữ liệu hợp lệ tuyệt đối theo ràng buộc (constraints) của đề bài."
                    +
                    "\n- Script sẽ nhận một tham số dòng lệnh (sys.argv[1]) là kiểu test (ví dụ: 'random', 'edge', 'max'). Nếu không có, mặc định là 'random'."
                    +
                    "\n- Dựa vào tham số này, hãy điều chỉnh random range. Ví dụ: 'max' thì sinh data chạm trần constraints."
                    +
                    "\n- Script CHỈ in ra duy nhất input data ra chuẩn đầu ra (stdout), các giá trị cách nhau bằng khoảng trắng hoặc dấu xuống dòng theo đúng định dạng đề bài."
                    +
                    "\n- Không in thêm bất kỳ chuỗi văn bản, chú thích hay log nào khác ra stdout." +
                    "\n\nCHỈ TRẢ VỀ MÃ NGUỒN PYTHON (không dùng markdown code blocks, không giải thích).";
            String resp = AiService.generateContent(prompt);
            if (resp.startsWith("Lỗi")) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Lỗi AI", resp);
                    btn.setText(origText);
                    btn.setDisable(false);
                });
                return;
            }
            String genCode = resp;
            int si = genCode.indexOf("```");
            if (si >= 0) {
                int ei = genCode.lastIndexOf("```");
                if (ei > si) {
                    genCode = genCode.substring(si + 3, ei);
                    if (genCode.startsWith("python"))
                        genCode = genCode.substring(6);
                }
            }
            genCode = genCode.trim();
            String compErr = JudgeEngine.compileRefSolution(refSol.getSourceCode(), refSol.getLanguage());
            if (compErr != null) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Compile Error", "Lỗi compile Code Chuẩn:\n" + compErr);
                    btn.setText(origText);
                    btn.setDisable(false);
                });
                return;
            }
            String valCompileErr = JudgeEngine.compileValidator(p.getValidatorCode(), p.getValidatorLanguage());
            if (valCompileErr != null) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Compile Error", "Lỗi compile Validator:\n" + valCompileErr);
                    btn.setText(origText);
                    btn.setDisable(false);
                });
                return;
            }
            try {
                String tempDir = System.getProperty("user.dir") + File.separator + "temp_judge";
                File dir = new File(tempDir);
                if (!dir.exists())
                    dir.mkdirs();
                File genFile = new File(dir, "generator.py");
                Files.writeString(genFile.toPath(), genCode);
                int targetTests = 50;
                int ok = 0;
                StringBuilder errs = new StringBuilder();
                String[] testTypes = { "edge", "edge", "max", "max", "max", "random" };
                for (int i = 0; i < targetTests; i++) {
                    String type = testTypes[i % testTypes.length];
                    ProcessBuilder pb = new ProcessBuilder(JudgeEngine.getPythonCmd(), "generator.py", type);
                    pb.directory(dir);
                    Process pProc = pb.start();
                    String inp = new String(pProc.getInputStream().readAllBytes()).trim();
                    pProc.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
                    if (inp.isEmpty()) {
                        errs.append("Lần ").append(i + 1).append(": Generator trả về rỗng.\n");
                        continue;
                    }
                    if (!inp.endsWith("\n"))
                        inp += "\n";
                    if (p.getValidatorCode() != null && !p.getValidatorCode().trim().isEmpty()) {
                        String valErr = JudgeEngine.executeValidator(p.getValidatorLanguage(), inp);
                        if (valErr != null) {
                            errs.append("Lần ").append(i + 1).append(" (Validator chặn): ").append(valErr).append("\n");
                            continue;
                        }
                    }
                    String expOut = JudgeEngine.executeRefSolution(refSol.getLanguage(), inp, p.getTimeLimit());
                    if (expOut.startsWith("ERROR:")) {
                        errs.append("Lần ").append(i + 1).append(" (Ref Sol Error): ").append(expOut).append("\n");
                        continue;
                    }
                    String explanation = "[AI Generator] Type: " + type;
                    Testcase tc = new Testcase(0, p.getId(), inp, expOut, true, true, explanation);
                    if (testcaseDAO.addTestcase(tc)) {
                        ok++;
                    }
                }
                final int fOk = ok;
                final String fErr = errs.toString();
                Platform.runLater(() -> {
                    String msg = "Sinh thành công " + fOk + " testcases!";
                    if (!fErr.isEmpty())
                        msg += "\n\nMột số lỗi xảy ra trong quá trình sinh:\n"
                                + (fErr.length() > 500 ? fErr.substring(0, 500) + "..." : fErr);
                    showAlert(Alert.AlertType.INFORMATION, "Kết quả", msg);
                    loadTestcases(p.getId());
                    btn.setText(origText);
                    btn.setDisable(false);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Lỗi Hệ Thống", ex.getMessage());
                    btn.setText(origText);
                    btn.setDisable(false);
                });
            }
        }).start();
    }

    private void setupComboBoxes() {
        cbLanguage.setItems(FXCollections.observableArrayList("C++", "Java", "Python"));
        cbLanguage.getSelectionModel().selectFirst();
        cbExpectedVerdict.setItems(FXCollections.observableArrayList("AC", "WA", "TLE", "RE", "CE"));
        cbExpectedVerdict.getSelectionModel().selectFirst();
        StringConverter<Problem> conv = new StringConverter<>() {
            public String toString(Problem o) {
                if (o == null)
                    return "";
                int idx = problemList == null ? -1 : problemList.indexOf(o);
                String prefix = (idx >= 0) ? String.valueOf(idx + 1) : String.valueOf(o.getId());
                return prefix + " - " + o.getTitle();
            }

            public Problem fromString(String s) {
                return null;
            }
        };
        cbProblemForTestcase.setConverter(conv);
        cbProblemForSolution.setConverter(conv);
    }

    private void setupSolutionTable() {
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
        tableSolutions.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                txtSourceCode.setText(n.getSourceCode() != null ? n.getSourceCode() : "");
                if (n.getLanguage() != null)
                    cbLanguage.getSelectionModel().select(n.getLanguage());
                if (n.getExpectedVerdict() != null)
                    cbExpectedVerdict.getSelectionModel().select(n.getExpectedVerdict());
            } else {
                txtSourceCode.clear();
            }
        });
        cbProblemForSolution.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null)
                loadSolutions(n.getId());
        });
    }

    private void loadSolutions(int pid) {
        solutionList.clear();
        solutionList.addAll(solutionDAO.getSolutionsByProblemId(pid));
    }

    @FXML
    void handleSaveSolution(ActionEvent event) {
        Problem p = cbProblemForSolution.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn bài tập.");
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
    void handleDeleteSolution(ActionEvent event) {
        ModelSolution sel = tableSolutions.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn solution cần xóa.");
            return;
        }
        solutionDAO.deleteResultsBySolutionId(sel.getId());
        if (solutionDAO.deleteSolution(sel.getId()))
            loadSolutions(sel.getProblemId());
    }

    @FXML
    void handleGenerateAiCode(ActionEvent event) {
        Problem p = cbProblemForSolution.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn bài tập.");
            return;
        }
        String lang = cbLanguage.getValue();
        String expected = cbExpectedVerdict.getValue();
        Button btn = (Button) event.getSource();
        String origText = btn.getText();
        btn.setText("Đang sinh...");
        btn.setDisable(true);
        new Thread(() -> {
            String prompt = buildAiCodePrompt(p.getContentText(), lang, expected);
            String resp = AiService.generateContent(prompt);
            Platform.runLater(() -> {
                if (resp.startsWith("Lỗi")) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi", resp);
                } else {
                    String code = resp;
                    int si = code.indexOf("```");
                    if (si >= 0) {
                        int ei = code.lastIndexOf("```");
                        if (ei > si) {
                            code = code.substring(si + 3, ei);
                            int nl = code.indexOf('\n');
                            if (nl >= 0 && nl < 15)
                                code = code.substring(nl + 1);
                        }
                    }
                    txtSourceCode.setText(code.trim());
                }
                btn.setText(origText);
                btn.setDisable(false);
            });
        }).start();
    }

    private String buildAiCodePrompt(String problemText, String lang, String expected) {
        String behavior;
        if (expected.equals("WA")) {
            behavior = "Cố tình viết sai logic.";
        } else if (expected.equals("TLE")) {
            behavior = "Viết thuật toán chậm, có nguy cơ TLE.";
        } else if (expected.equals("RE")) {
            behavior = "Viết code gây runtime error khi chạy, ví dụ truy cập chỉ số ngoài, chia cho 0, hoặc null pointer.";
        } else if (expected.equals("CE")) {
            behavior = "Viết code có lỗi biên dịch ngay khi biên dịch, không cần code chạy đúng.";
        } else {
            behavior = "Viết thuật toán đúng và tối ưu.";
        }
        String compileReq = expected.equals("CE") ? "\n- Code phải gây lỗi biên dịch."
                : "\n- Code phải compile được ngay.";
        return "Đề bài:\n" + problemText +
                "\n\nViết code " + lang + " với kết quả mong muốn: " + expected + ".\n" +
                behavior +
                "\nYÊU CẦU BẮT BUỘC:" +
                "\n- Chỉ trả về duy nhất MÃ NGUỒN, tuyệt đối không giải thích." +
                "\n- KHÔNG dùng markdown headers (như # ) bên trong code." +
                "\n- Nếu là C++ hoặc Java, PHẢI dùng // để comment, tuyệt đối không dùng #." +
                compileReq;
    }

    @FXML
    void handleRunEvaluation(ActionEvent event) {
        ModelSolution sel = tableSolutions.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn code trong bảng.");
            return;
        }
        sel.setSourceCode(txtSourceCode.getText());
        sel.setLanguage(cbLanguage.getValue());
        Problem p = problemDAO.getProblemById(sel.getProblemId());
        List<Testcase> tcs = testcaseDAO.getTestcasesByProblemId(sel.getProblemId());
        if (tcs.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Chưa có testcase!");
            return;
        }
        Button btn = (Button) event.getSource();
        String origText = btn.getText();
        btn.setText("Đang chấm...");
        btn.setDisable(true);
        new Thread(() -> {
            solutionDAO.deleteResultsBySolutionId(sel.getId());
            List<SolutionResult> results = JudgeEngine.evaluate(p, sel, tcs);
            boolean allAC = true;
            boolean hasCE = false;
            int totalTime = 0;
            for (SolutionResult r : results) {
                if (r.getStatus().equals("CE")) {
                    hasCE = true;
                    allAC = false;
                    solutionDAO.addSolutionResult(r);
                    break;
                }
                solutionDAO.addSolutionResult(r);
                totalTime += r.getExecutionTime();
                if (!r.getStatus().equals("AC"))
                    allAC = false;
            }
            String verdict = hasCE ? "CE" : allAC ? "AC" : "WA";
            if (!hasCE && !allAC) {
                for (SolutionResult r : results) {
                    if (r.getStatus().equals("TLE")) {
                        verdict = "TLE";
                        break;
                    }
                    if (r.getStatus().equals("RE")) {
                        verdict = "RE";
                        break;
                    }
                }
            }
            solutionDAO.updateActualVerdict(sel.getId(), verdict);
            solutionDAO.updateExecutionTime(sel.getId(), totalTime);
            final String fv = verdict;
            final int ft = totalTime;
            Platform.runLater(() -> {
                Dialog<Void> dlg = new Dialog<>();
                dlg.setTitle("Kết quả chấm bài");
                dlg.setHeaderText("Verdict: " + fv + " (" + ft + "ms)");
                VBox vb = new VBox(6);
                vb.setStyle("-fx-padding: 10;");
                for (int i = 0; i < results.size(); i++) {
                    SolutionResult r = results.get(i);
                    String color = r.getStatus().equals("AC") ? "#4CAF50" : "#F44336";
                    Label lbl = new Label(
                            "Test " + (i + 1) + ": " + r.getStatus() + " (" + r.getExecutionTime() + "ms)");
                    lbl.setStyle("-fx-font-weight:bold;-fx-text-fill:" + color + ";-fx-font-size:14px;");
                    vb.getChildren().add(lbl);
                    if (!r.getErrorMessage().isEmpty()) {
                        Label d = new Label("   " + r.getErrorMessage());
                        d.setStyle("-fx-text-fill:#999;-fx-font-size:11px;");
                        d.setWrapText(true);
                        vb.getChildren().add(d);
                    }
                }
                ScrollPane sp = new ScrollPane(vb);
                sp.setFitToWidth(true);
                sp.setPrefSize(450, 300);
                dlg.getDialogPane().setContent(sp);
                dlg.getDialogPane().getButtonTypes().add(ButtonType.OK);
                dlg.showAndWait();
                loadSolutions(sel.getProblemId());
                btn.setText(origText);
                btn.setDisable(false);
            });
        }).start();
    }

    @FXML
    void handleStressTest(ActionEvent event) {
        final ModelSolution cur = tableSolutions.getSelectionModel().getSelectedItem();
        if (cur == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn code cần stress test.");
            return;
        }
        final Problem p = problemDAO.getProblemById(cur.getProblemId());
        final ModelSolution ref = solutionDAO.getACSolutionByProblemId(p.getId());
        if (ref == null) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Cần có Code Chuẩn (AC) ở Tab 3 để đối chiếu.");
            return;
        }
        if (cur.getId() == ref.getId()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Đang chọn chính Code Chuẩn. Hãy chọn code khác.");
            return;
        }
        TextInputDialog tid = new TextInputDialog("100");
        tid.setTitle("Cấu hình Stress Test");
        tid.setHeaderText("Hệ thống sẽ dùng AI viết kịch bản sinh dữ liệu (Generator script).");
        tid.setContentText("Nhập số lượng Testcase muốn chạy liên tục (VD: 100, 1000):");
        String inputCountStr = tid.showAndWait().orElse(null);
        if (inputCountStr == null)
            return;
        int inputCount = 100;
        try {
            inputCount = Math.max(1, Integer.parseInt(inputCountStr.trim()));
        } catch (Exception ex) {
            inputCount = 100;
        }
        final int finalInputCount = inputCount;
        final Button btn = (Button) event.getSource();
        final String origText = btn.getText();
        btn.setText("Đang khởi tạo...");
        btn.setDisable(true);
        new Thread(() -> {
            try {
                String e1 = JudgeEngine.compileRefSolution(ref.getSourceCode(), ref.getLanguage(), "ref");
                if (e1 != null) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Compile Error (Code Chuẩn)", e1);
                        btn.setText(origText);
                        btn.setDisable(false);
                    });
                    return;
                }
                String e2 = JudgeEngine.compileRefSolution(cur.getSourceCode(), cur.getLanguage(), "cand");
                if (e2 != null) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Compile Error (Code Thí Sinh)", e2);
                        btn.setText(origText);
                        btn.setDisable(false);
                    });
                    return;
                }
                String valCompileErr = JudgeEngine.compileValidator(p.getValidatorCode(), p.getValidatorLanguage());
                if (valCompileErr != null) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Compile Error (Validator)", valCompileErr);
                        btn.setText(origText);
                        btn.setDisable(false);
                    });
                    return;
                }
                String tempDir = System.getProperty("user.dir") + File.separator + "temp_judge" + File.separator
                        + "stress_run";
                File dir = new File(tempDir);
                if (!dir.exists())
                    dir.mkdirs();
                boolean hasChecker = p.getCheckerCode() != null && !p.getCheckerCode().trim().isEmpty();
                String checkerExeName = "checker";
                if (hasChecker) {
                    String cLang = p.getCheckerLanguage().toLowerCase();
                    String cSrc = cLang.equals("c++") ? "checker.cpp" : "checker.py";
                    Files.writeString(new File(dir, cSrc).toPath(), p.getCheckerCode());
                    if (cLang.equals("c++")) {
                        Process pCompile = new ProcessBuilder("g++", cSrc, "-o", checkerExeName, "-std=c++17")
                                .directory(dir).start();
                        pCompile.waitFor();
                    }
                }
                String prompt = "Đề bài:\n" + p.getContentText() +
                        "\n\nBạn là chuyên gia ra đề ICPC/IOI. Hãy viết MỘT SCRIPT PYTHON 3 duy nhất đóng vai trò là Testcase Generator cho bài toán trên."
                        +
                        "\nYÊU CẦU:" +
                        "\n- Dùng thư viện `random` để sinh ngẫu nhiên 1 bộ dữ liệu hợp lệ tuyệt đối theo ràng buộc của đề bài."
                        +
                        "\n- Script CHỈ IN RA DUY NHẤT nội dung Input ra stdout. Không in nhãn, không thêm giải thích."
                        +
                        "\n- Đảm bảo in đúng định dạng xuống dòng, khoảng trắng." +
                        "\n\nCHỈ TRẢ VỀ MÃ NGUỒN PYTHON.";
                String resp = AiService.generateContent(prompt);
                if (resp.startsWith("Lỗi")) {
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Lỗi AI", resp);
                        btn.setText(origText);
                        btn.setDisable(false);
                    });
                    return;
                }
                String genCode = resp;
                if (genCode.contains("```")) {
                    int si = genCode.indexOf("```");
                    int ei = genCode.lastIndexOf("```");
                    genCode = genCode.substring(si + 3, ei);
                    if (genCode.startsWith("python"))
                        genCode = genCode.substring(6);
                }
                Files.writeString(new File(dir, "generator.py").toPath(), genCode.trim());
                Platform.runLater(() -> btn.setText("Đang chạy Stress Test..."));
                List<JSONObject> failures = new ArrayList<>();
                int ran = 0;
                for (int i = 0; i < finalInputCount; i++) {
                    Process pGen = new ProcessBuilder(JudgeEngine.getPythonCmd(), "generator.py").directory(dir)
                            .start();
                    String inp = new String(pGen.getInputStream().readAllBytes());
                    pGen.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
                    if (inp.trim().isEmpty())
                        continue;
                    if (!inp.endsWith("\n"))
                        inp += "\n";
                    if (p.getValidatorCode() != null && !p.getValidatorCode().trim().isEmpty()) {
                        if (JudgeEngine.executeValidator(p.getValidatorLanguage(), inp) != null)
                            continue;
                    }
                    ran++;
                    String expO = JudgeEngine.executeRefSolution(ref.getLanguage(), inp, p.getTimeLimit(), "ref");
                    String actO = JudgeEngine.executeRefSolution(cur.getLanguage(), inp, p.getTimeLimit(), "cand");
                    boolean isMatch = true;
                    if (expO.startsWith("ERROR:") || actO.startsWith("ERROR:")) {
                        isMatch = false;
                    } else if (hasChecker) {
                        Files.writeString(new File(dir, "input.txt").toPath(), inp);
                        Files.writeString(new File(dir, "output.txt").toPath(), actO);
                        Files.writeString(new File(dir, "expected.txt").toPath(), expO);
                        ProcessBuilder checkerPb = new ProcessBuilder().directory(dir);
                        if (p.getCheckerLanguage().toLowerCase().equals("c++")) {
                            checkerPb.command(JudgeEngine.getExeCmd(checkerExeName), "input.txt", "output.txt",
                                    "expected.txt");
                        } else {
                            checkerPb.command(JudgeEngine.getPythonCmd(), "checker.py", "input.txt", "output.txt",
                                    "expected.txt");
                        }
                        Process checkerProc = checkerPb.start();
                        isMatch = (checkerProc.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)
                                && checkerProc.exitValue() == 0);
                    } else {
                        String[] userTokens = actO.trim().split("\\s+");
                        String[] expTokens = expO.trim().split("\\s+");
                        if (userTokens.length != expTokens.length) {
                            isMatch = false;
                        } else {
                            for (int k = 0; k < userTokens.length; k++) {
                                if (!userTokens[k].equals(expTokens[k])) {
                                    isMatch = false;
                                    break;
                                }
                            }
                        }
                    }
                    if (!isMatch) {
                        JSONObject fail = new JSONObject();
                        fail.put("input", inp);
                        fail.put("exp", expO);
                        fail.put("act", actO);
                        failures.add(fail);
                        break;
                    }
                }
                String reportDir = System.getProperty("user.dir") + File.separator + "temp_judge" + File.separator
                        + "stress_reports";
                Files.createDirectories(Paths.get(reportDir));
                String reportPath = reportDir + File.separator + "stress_report_" + System.currentTimeMillis() + ".txt";
                StringBuilder reportSb = new StringBuilder("=== STRESS TEST REPORT ===\nBài tập: " + p.getTitle()
                        + "\nĐã chạy: " + ran + " tests\nLỗi phát hiện: " + failures.size() + "\n\n");
                for (int i = 0; i < failures.size(); i++) {
                    JSONObject f = failures.get(i);
                    reportSb.append("--- TEST LỖI #").append(i + 1).append(" ---\nInput:\n")
                            .append(f.optString("input"))
                            .append("\nOutput Chuẩn (Ref):\n").append(f.optString("exp"))
                            .append("\nOutput Thí sinh:\n").append(f.optString("act")).append("\n\n");
                }
                Files.writeString(Paths.get(reportPath), reportSb.toString());
                final int fRan = ran;
                final List<JSONObject> fFails = failures;
                Platform.runLater(() -> {
                    if (fFails.isEmpty()) {
                        showAlert(Alert.AlertType.INFORMATION, "Tuyệt vời", "Mã nguồn hoàn hảo! Đã stress test " + fRan
                                + " testcases ngẫu nhiên và không phát hiện thuật toán chạy sai.");
                    } else {
                        JSONObject firstFail = fFails.get(0);
                        String inpStr = firstFail.optString("input");
                        if (inpStr.length() > 200)
                            inpStr = inpStr.substring(0, 200) + "...";
                        String expStr = firstFail.optString("exp");
                        if (expStr.length() > 200)
                            expStr = expStr.substring(0, 200) + "...";
                        String actStr = firstFail.optString("act");
                        if (actStr.length() > 200)
                            actStr = actStr.substring(0, 200) + "...";
                        String msg = "Phát hiện counter-example sau khi chạy " + fRan + "/" + finalInputCount
                                + " testcases!\n\n"
                                + "[Input]:\n" + inpStr + "\n\n"
                                + "[Output Chuẩn]:\n" + expStr + "\n\n"
                                + "[Output Thí Sinh]:\n" + actStr + "\n\n"
                                + "Bạn có muốn lưu testcase lỗi này vào DB để thí sinh tự fix không?";
                        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
                        a.setTitle("Kết quả Stress Test");
                        if (a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                            Testcase tc = new Testcase(0, p.getId(), firstFail.optString("input"),
                                    firstFail.optString("exp"), true, true, "[Stress Test] Phát hiện "
                                            + (firstFail.optString("act").startsWith("ERROR:") ? "RE/TLE" : "WA"));
                            if (testcaseDAO.addTestcase(tc)) {
                                showAlert(Alert.AlertType.INFORMATION, "Đã lưu",
                                        "Đã lưu thành công testcase counter-example.");
                                loadTestcases(p.getId());
                            }
                        }
                    }
                    btn.setText(origText);
                    btn.setDisable(false);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", ex.getMessage());
                    btn.setText(origText);
                    btn.setDisable(false);
                });
            }
        }).start();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
