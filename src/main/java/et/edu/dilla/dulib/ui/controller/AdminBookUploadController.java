package et.edu.dilla.dulib.ui.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.repo.SavedBookRepository;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.stage.FileChooser;
import org.kordamp.ikonli.javafx.FontIcon;

public final class AdminBookUploadController {

    private final SceneRouter router;
    private final AppContext ctx;

    public AdminBookUploadController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML private TextField titleField;
    @FXML private TextField authorsField;
    @FXML private TextField yearField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private ComboBox<String> collegeComboBox;
    @FXML private ComboBox<String> departmentComboBox;
    @FXML private TextField filePathField;
    @FXML private Button chooseButton;
    @FXML private Button uploadButton;
    @FXML private Label statusLabel;
    @FXML private Button backButton;

    private File selectedFile;
    
    private static final List<String> CATEGORIES = List.of(
        "Book",
        "Exam Paper",
        "Research Paper",
        "Lecture Notes",
        "Thesis",
        "Dissertation",
        "Journal Article",
        "Other"
    );
    
    private static final Map<String, List<String>> COLLEGE_DEPARTMENTS = Map.of(
        "College of Engineering and Technology", List.of(
            "Computer Science",
            "Information Technology",
            "Software Engineering",
            "Civil Engineering",
            "Electrical Engineering",
            "Mechanical Engineering",
            "Hydraulic and Water Resources Engineering"
        ),
        "College of Natural and Computational Sciences", List.of(
            "Biology",
            "Chemistry",
            "Physics",
            "Mathematics",
            "Statistics",
            "Sport Science"
        ),
        "College of Social Sciences and Humanities", List.of(
            "English Language and Literature",
            "Geography and Environmental Studies",
            "History and Heritage Management",
            "Sociology",
            "Civics and Ethical Studies"
        ),
        "College of Business and Economics", List.of(
            "Accounting and Finance",
            "Economics",
            "Management",
            "Logistics and Supply Chain Management"
        ),
        "College of Agriculture and Natural Resources", List.of(
            "Plant Science",
            "Animal Science",
            "Natural Resource Management",
            "Horticulture"
        ),
        "College of Health and Medical Sciences", List.of(
            "Public Health",
            "Nursing",
            "Midwifery",
            "Medicine"
        ),
        "College of Education and Behavioral Sciences", List.of(
            "Psychology",
            "Special Needs Education",
            "Educational Planning and Management"
        ),
        "School of Law", List.of(
            "Law"
        )
    );

    @FXML
    private void initialize() {
        chooseButton.setGraphic(new FontIcon("fas-folder-open"));
        uploadButton.setGraphic(new FontIcon("fas-cloud-upload-alt"));
        
        if (backButton != null) {
            backButton.setGraphic(new FontIcon("fas-arrow-left"));
            backButton.setOnAction(e -> onBack());
        }

        chooseButton.setOnAction(e -> chooseFile());
        uploadButton.setOnAction(e -> upload());
        
        categoryComboBox.getItems().addAll(CATEGORIES);
        categoryComboBox.getSelectionModel().selectFirst();
        
        collegeComboBox.getItems().addAll(COLLEGE_DEPARTMENTS.keySet());
        collegeComboBox.setOnAction(e -> updateDepartments());
    }
    
    private void updateDepartments() {
        String selectedCollege = collegeComboBox.getValue();
        departmentComboBox.getItems().clear();
        if (selectedCollege != null && COLLEGE_DEPARTMENTS.containsKey(selectedCollege)) {
            departmentComboBox.getItems().addAll(COLLEGE_DEPARTMENTS.get(selectedCollege));
        }
    }

    private void chooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose book file");
        File f = chooser.showOpenDialog(null);
        if (f != null) {
            selectedFile = f;
            filePathField.setText(f.getAbsolutePath());
            statusLabel.setText("");
            
            // Auto-fill title from filename (without extension)
            String fileName = f.getName();
            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex > 0) {
                fileName = fileName.substring(0, dotIndex);
            }
            // Replace underscores and hyphens with spaces for better readability
            fileName = fileName.replace('_', ' ').replace('-', ' ');
            
            // Only set if title field is empty or user hasn't typed much
            if (titleField.getText() == null || titleField.getText().isBlank()) {
                titleField.setText(fileName);
            }
        }
    }

    private void upload() {
        if (selectedFile == null) {
            statusLabel.setText("Choose a file first");
            return;
        }

        try {
            Path dataDir = Path.of("data", "books");
            Files.createDirectories(dataDir);

            String safeName = UUID.randomUUID().toString() + "_" + selectedFile.getName();
            Path dest = dataDir.resolve(safeName);
            Files.copy(selectedFile.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);

            String fileUri = dest.toUri().toString();

            String title = titleField.getText();
            if (title == null || title.isBlank()) {
                statusLabel.setText("Please enter a title");
                return;
            }
            
            String authors = authorsField.getText();
            String college = collegeComboBox.getValue();
            String department = departmentComboBox.getValue();
            String category = categoryComboBox.getValue();
            
            Integer year = null;
            try {
                if (yearField.getText() != null && !yearField.getText().isBlank()) {
                    year = Integer.parseInt(yearField.getText().trim());
                }
            } catch (NumberFormatException ex) {
                // ignore
            }

            BookSearchItem item = new BookSearchItem(fileUri, title, authors, null, year, college, department);
            SavedBookRepository repo = ctx.savedBookRepository();
            repo.upsert(item, category);

            statusLabel.setText("Uploaded and saved");
            
            // Clear fields for next upload
            titleField.clear();
            authorsField.clear();
            yearField.clear();
            filePathField.clear();
            selectedFile = null;

        } catch (IOException e) {
            statusLabel.setText("Upload failed: " + e.getMessage());
        }
    }

    @FXML
    private void onBack() {
        router.showDashboard();
    }
}
