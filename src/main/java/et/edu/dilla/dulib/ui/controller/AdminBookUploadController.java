package et.edu.dilla.dulib.ui.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.repo.SavedBookRepository;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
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
    @FXML private TextField filePathField;
    @FXML private Button chooseButton;
    @FXML private Button uploadButton;
    @FXML private Label statusLabel;

    private File selectedFile;

    @FXML
    private void initialize() {
        chooseButton.setOnAction(e -> chooseFile());
        uploadButton.setOnAction(e -> upload());
    }

    private void chooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose book file");
        File f = chooser.showOpenDialog(null);
        if (f != null) {
            selectedFile = f;
            filePathField.setText(f.getAbsolutePath());
            statusLabel.setText("");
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
            String authors = authorsField.getText();
            Integer year = null;
            try {
                if (yearField.getText() != null && !yearField.getText().isBlank()) {
                    year = Integer.parseInt(yearField.getText().trim());
                }
            } catch (NumberFormatException ex) {
                // ignore
            }

            BookSearchItem item = new BookSearchItem(fileUri, title, authors, null, year);
            SavedBookRepository repo = ctx.savedBookRepository();
            repo.upsert(item);

            statusLabel.setText("Uploaded and saved");
        } catch (IOException e) {
            statusLabel.setText("Upload failed: " + e.getMessage());
        }
    }

    @FXML
    private void onBack() {
        router.showDashboard();
    }
}
