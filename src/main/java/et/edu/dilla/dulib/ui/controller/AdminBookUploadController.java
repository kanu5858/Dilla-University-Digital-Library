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
import et.edu.dilla.dulib.model.SavedBook;
import et.edu.dilla.dulib.repo.SavedBookRepository;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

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
        System.out.println("DEBUG: AdminBookUploadController initialized");
        
        chooseButton.setOnAction(e -> {
            System.out.println("DEBUG: Choose button clicked");
            chooseFile();
        });
        
        uploadButton.setOnAction(e -> {
            System.out.println("DEBUG: Upload button clicked");
            upload();
        });
        
        categoryComboBox.getItems().addAll(CATEGORIES);
        categoryComboBox.getSelectionModel().selectFirst();
        
        collegeComboBox.getItems().addAll(COLLEGE_DEPARTMENTS.keySet());
        collegeComboBox.setOnAction(e -> updateDepartments());
        
        System.out.println("DEBUG: Event handlers set up");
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
            System.out.println("DEBUG: Starting upload for file: " + selectedFile.getName());
            
            Path dataDir = Path.of("data", "books");
            Files.createDirectories(dataDir);
            System.out.println("DEBUG: Created data directory: " + dataDir);

            String safeName = UUID.randomUUID().toString() + "_" + selectedFile.getName();
            Path dest = dataDir.resolve(safeName);
            Files.copy(selectedFile.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("DEBUG: Copied file to: " + dest);

            String fileUri = dest.toUri().toString();
            System.out.println("DEBUG: File URI: " + fileUri);

            String title = titleField.getText();
            if (title == null || title.isBlank()) {
                statusLabel.setText("Please enter a title");
                return;
            }
            
            String authors = authorsField.getText();
            String college = collegeComboBox.getValue();
            String department = departmentComboBox.getValue();
            String category = categoryComboBox.getValue();
            
            System.out.println("DEBUG: Book metadata - Title: " + title + ", College: " + college + ", Department: " + department);
            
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
            System.out.println("DEBUG: Calling repo.upsert...");
            SavedBook saved = repo.upsert(item, category);
            System.out.println("DEBUG: Saved book with ID: " + saved.id());

            statusLabel.setText("Uploaded and saved successfully! Book ID: " + saved.id());
            
            // Clear fields for next upload
            titleField.clear();
            authorsField.clear();
            yearField.clear();
            filePathField.clear();
            selectedFile = null;

        } catch (IOException e) {
            statusLabel.setText("Upload failed: " + e.getMessage());
            System.err.println("DEBUG: Upload error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            statusLabel.setText("Upload failed: " + e.getMessage());
            System.err.println("DEBUG: Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void onBack() {
        router.showDashboard();
    }
}
