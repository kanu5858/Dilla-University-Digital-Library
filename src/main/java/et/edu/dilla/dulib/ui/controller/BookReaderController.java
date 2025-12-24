package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.web.WebView;

public final class BookReaderController {

    private final SceneRouter router;
    // currentBook field removed as it was never used

    @FXML private WebView webView;
    @FXML private Button backButton;
    @FXML private Label titleLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;

    public BookReaderController(SceneRouter router) {
        this.router = router;
    }

    @FXML
    private void initialize() {
        backButton.setOnAction(e -> router.showDashboard());
        
        // Setup web view loading listener
        webView.getEngine().getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.RUNNING) {
                Platform.runLater(() -> {
                    progressBar.setVisible(true);
                    statusLabel.setText("Loading...");
                });
            } else if (newState == Worker.State.SUCCEEDED) {
                Platform.runLater(() -> {
                    progressBar.setVisible(false);
                    statusLabel.setText("Ready");
                });
            } else if (newState == Worker.State.FAILED) {
                Platform.runLater(() -> {
                    progressBar.setVisible(false);
                    statusLabel.setText("Failed to load");
                });
            }
        });
    }

    public void loadBook(BookSearchItem book) {
        titleLabel.setText(book.title());
        String bookUrl = null;

        // If the search item already contains a full URL (e.g., Gutendex read URL or local file), load it directly
        if (book.openLibraryKey() != null && (book.openLibraryKey().startsWith("http://") || book.openLibraryKey().startsWith("https://") || book.openLibraryKey().startsWith("file://"))) {
            bookUrl = book.openLibraryKey();
        } else if (book.openLibraryKey() != null && book.openLibraryKey().contains("/works/")) {
            // Assume Open Library key/path
            bookUrl = "https://openlibrary.org" + book.openLibraryKey();
        }

        if (bookUrl != null) {
            // Check file extension and handle accordingly
            String lowerUrl = bookUrl.toLowerCase();
            
            // Use switch for better performance and readability
            switch (getFileType(lowerUrl)) {
                case PDF:
                    System.out.println("DEBUG: Loading PDF file with online reader: " + bookUrl);
                    loadPDFWithOnlineReader(bookUrl);
                    break;
                case TEXT_HTML:
                    System.out.println("DEBUG: Loading text/HTML file: " + bookUrl);
                    webView.getEngine().load(bookUrl);
                    break;
                case LOCAL_FILE:
                    handleLocalFile(lowerUrl, bookUrl);
                    break;
                case ONLINE_BOOK:
                default:
                    System.out.println("DEBUG: Loading online book: " + bookUrl);
                    webView.getEngine().load(bookUrl);
                    break;
            }
        } else {
            statusLabel.setText("No readable URL available for this book.");
            System.out.println("DEBUG: No URL available for book: " + book.title());
        }
        statusLabel.setText("Opening book...");
    }

    private enum FileType {
        PDF, TEXT_HTML, LOCAL_FILE, ONLINE_BOOK
    }

    private FileType getFileType(String url) {
        if (url.endsWith(".pdf")) {
            return FileType.PDF;
        } else if (url.endsWith(".txt") || url.endsWith(".html") || url.endsWith(".htm")) {
            return FileType.TEXT_HTML;
        } else if (url.startsWith("file://")) {
            return FileType.LOCAL_FILE;
        } else {
            return FileType.ONLINE_BOOK;
        }
    }

    private void handleLocalFile(String lowerUrl, String originalUrl) {
        String fileName = lowerUrl.substring(lowerUrl.lastIndexOf('/') + 1);
        if (fileName.endsWith(".pdf") || fileName.endsWith(".txt") || fileName.endsWith(".html") || fileName.endsWith(".htm")) {
            System.out.println("DEBUG: Loading readable local file: " + originalUrl);
            webView.getEngine().load(originalUrl);
        } else {
            // Unsupported format
            statusLabel.setText("Unsupported file format: " + fileName + ". Supported formats: PDF, TXT, HTML");
            System.out.println("DEBUG: Unsupported file format: " + fileName);
        }
    }

    private void loadPDFWithOnlineReader(String pdfUrl) {
        try {
            // Get the path to the local PDF viewer
            String viewerPath = getClass().getResource("/web/pdfjs/simple-viewer.html").toExternalForm();
            
            // Encode the PDF URL to pass as parameter
            String encodedPdfUrl = java.net.URLEncoder.encode(pdfUrl, "UTF-8");
            
            // Load the viewer with the PDF URL as parameter
            String viewerUrl = viewerPath + "?url=" + encodedPdfUrl;
            
            System.out.println("DEBUG: Loading PDF viewer: " + viewerUrl);
            webView.getEngine().load(viewerUrl);
            
        } catch (Exception e) {
            System.err.println("DEBUG: Error loading PDF viewer: " + e.getMessage());
            // Fallback to direct PDF loading
            webView.getEngine().load(pdfUrl);
        }
    }
}
