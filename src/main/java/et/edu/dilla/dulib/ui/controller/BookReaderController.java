package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import org.kordamp.ikonli.javafx.FontIcon;

public final class BookReaderController {

    private final SceneRouter router;
    private BookSearchItem currentBook;

    @FXML private WebView webView;
    @FXML private Button backButton;
    @FXML private Label titleLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private VBox loadingOverlay;
    @FXML private Label loadingText;
    @FXML private Label connectionStatus;
    @FXML private Button retryButton;

    public BookReaderController(SceneRouter router) {
        this.router = router;
    }

    @FXML
    private void initialize() {
        // This method is automatically called by JavaFX when the FXML is loaded
        // IDE may show "never used" warning - this is a false positive
        // Changed from showDashboard to showHome
        backButton.setGraphic(new FontIcon("fas-arrow-left"));
        backButton.setOnAction(e -> router.showHome());
        
        // Setup retry button
        retryButton.setGraphic(new FontIcon("fas-redo"));
        retryButton.setOnAction(e -> {
            if (currentBook != null) {
                retryButton.setVisible(false);
                loadBook(currentBook);
            }
        });
        
        // Initially hide retry button
        retryButton.setVisible(false);
        
        // Setup web view loading listener
        webView.getEngine().getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.RUNNING) {
                Platform.runLater(() -> {
                    progressBar.setVisible(true);
                    loadingOverlay.setVisible(true);
                    statusLabel.setText("Loading...");
                    connectionStatus.setText("Connecting...");
                    connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #f59e0b; -fx-font-weight: 600;");
                });
            } else if (newState == Worker.State.SUCCEEDED) {
                Platform.runLater(() -> {
                    progressBar.setVisible(false);
                    loadingOverlay.setVisible(false);
                    // Check if the loaded page is an outage page or error page
                    try {
                        String url = webView.getEngine().getLocation();
                        String title = (String) webView.getEngine().executeScript("document.title");
                        String content = (String) webView.getEngine().executeScript("document.body.innerText");
                        
                        // Check for service outage
                        if ((url != null && url.contains("archive.org") && 
                             (title != null && (title.contains("Temporarily Offline") || title.contains("Service Unavailable") || title.contains("503")))) ||
                            (url != null && url.contains("openlibrary.org") && 
                             (title != null && (title.contains("Temporarily Offline") || title.contains("Service Unavailable") || title.contains("503"))))) {
                            
                            statusLabel.setText("Digital library temporarily unavailable");
                            connectionStatus.setText("Service Unavailable");
                            connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef4444; -fx-font-weight: 600;");
                            showServiceOutageMessage();
                            System.out.println("DEBUG: Detected service outage page for: " + currentBook.title());
                        }
                        // Check for 404 or page not found
                        else if (content != null && (content.contains("404") || content.contains("not found") || content.contains("Page not found"))) {
                            statusLabel.setText("Book not found");
                            connectionStatus.setText("Not Found");
                            connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef4444; -fx-font-weight: 600;");
                            showBookNotFoundMessage();
                            System.out.println("DEBUG: Book not found: " + currentBook.title());
                        }
                        // Check for access denied
                        else if (content != null && (content.contains("access denied") || content.contains("forbidden") || content.contains("restricted"))) {
                            statusLabel.setText("Access restricted");
                            connectionStatus.setText("Access Denied");
                            connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #f59e0b; -fx-font-weight: 600;");
                            showAccessDeniedMessage();
                            System.out.println("DEBUG: Access denied for book: " + currentBook.title());
                        }
                        else {
                            statusLabel.setText("Ready");
                            connectionStatus.setText("Connected");
                            connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #059669; -fx-font-weight: 600;");
                        }
                    } catch (Exception e) {
                        // If we can't check the page content, assume it loaded successfully
                        statusLabel.setText("Ready");
                        connectionStatus.setText("Connected");
                        connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #059669; -fx-font-weight: 600;");
                    }
                });
            } else if (newState == Worker.State.FAILED) {
                Platform.runLater(() -> {
                    progressBar.setVisible(false);
                    loadingOverlay.setVisible(false);
                    statusLabel.setText("Failed to load book");
                    connectionStatus.setText("Connection Failed");
                    connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef4444; -fx-font-weight: 600;");
                    
                    // Get detailed error information
                    Throwable error = webView.getEngine().getLoadWorker().getException();
                    String errorMsg = "Failed to load the book.";
                    boolean isTimeout = false;
                    
                    if (error != null) {
                        errorMsg += "\n\nError details: " + error.getMessage();
                        System.err.println("DEBUG: WebView load error for " + currentBook.title() + ": " + error.getMessage());
                        
                        // Check if it's a timeout error
                        if (error.getMessage() != null && error.getMessage().toLowerCase().contains("timeout")) {
                            isTimeout = true;
                            errorMsg = "Connection timed out while loading the book.";
                            retryButton.setVisible(true); // Show retry button for timeouts
                        }
                        
                        error.printStackTrace();
                    }
                    
                    // Check if it's a CORS or network issue
                    String url = webView.getEngine().getLocation();
                    if (url != null && (url.contains("openlibrary.org") || url.contains("archive.org"))) {
                        if (isTimeout) {
                            errorMsg += "\n\nThis happens when:\n• The connection to the digital library is slow\n• The book file is large and takes time to load\n• There are network connectivity issues\n\nPlease try again or check your internet connection.";
                        } else {
                            errorMsg += "\n\nThis may be due to:\n• Network connectivity issues\n• CORS restrictions in WebView\n• Service temporarily unavailable\n\nPlease try again or check your internet connection.";
                        }
                    }
                    
                    showErrorMessage(errorMsg);
                    System.out.println("DEBUG: WebView load failed for: " + currentBook.title());
                });
            }
        });
    }

    public void loadBook(BookSearchItem book) {
        this.currentBook = book;
        titleLabel.setText(book.title());
        statusLabel.setText("Initializing...");
        progressBar.setVisible(true);
        
        String bookUrl = null;

        // The openLibraryKey() field already contains the full URL to load
        // It can be either an Open Library URL or an Internet Archive URL
        if (book.openLibraryKey() != null && (book.openLibraryKey().startsWith("http://") || book.openLibraryKey().startsWith("https://"))) {
            bookUrl = book.openLibraryKey();
            System.out.println("DEBUG: Loading book from URL: " + bookUrl);
        } else if (book.openLibraryKey() != null && book.openLibraryKey().startsWith("file://")) {
            bookUrl = book.openLibraryKey();
            System.out.println("DEBUG: Loading local file: " + bookUrl);
        } else if (book.openLibraryKey() != null && book.openLibraryKey().contains("/works/")) {
            // Fallback: construct Open Library URL from work key
            bookUrl = "https://openlibrary.org" + book.openLibraryKey();
            System.out.println("DEBUG: Constructed Open Library URL: " + bookUrl);
        }

        if (bookUrl != null) {
            // Check file extension and handle accordingly
            String lowerUrl = bookUrl.toLowerCase();
            
            // Use switch for better performance and readability
            switch (getFileType(lowerUrl)) {
                case PDF:
                    System.out.println("DEBUG: Loading PDF file with online reader: " + bookUrl);
                    statusLabel.setText("Loading PDF viewer...");
                    loadPDFWithOnlineReader(bookUrl);
                    break;
                case TEXT_HTML:
                    System.out.println("DEBUG: Loading text/HTML file: " + bookUrl);
                    statusLabel.setText("Loading book content...");
                    webView.getEngine().load(bookUrl);
                    break;
                case LOCAL_FILE:
                    handleLocalFile(lowerUrl, bookUrl);
                    break;
                case ONLINE_BOOK:
                default:
                    System.out.println("DEBUG: Loading online book: " + bookUrl);
                    statusLabel.setText("Connecting to digital library...");
                    webView.getEngine().load(bookUrl);
                    break;
            }
        } else {
            statusLabel.setText("No readable URL available for this book.");
            progressBar.setVisible(false);
            showErrorMessage("This book is not available for reading. Please try another book or check back later.");
            System.out.println("DEBUG: No URL available for book: " + book.title());
        }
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
            statusLabel.setText("Loading local file...");
            webView.getEngine().load(originalUrl);
        } else {
            // Unsupported format
            progressBar.setVisible(false);
            statusLabel.setText("Unsupported file format");
            showErrorMessage("Unsupported file format: " + fileName + ".\n\nSupported formats:\n• PDF files (.pdf)\n• Text files (.txt)\n• HTML files (.html, .htm)\n\nPlease convert the file to a supported format or choose a different book.");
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
            statusLabel.setText("Loading PDF directly...");
            webView.getEngine().load(pdfUrl);
        }
    }

    private void showServiceOutageMessage() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Digital Library Temporarily Unavailable");
            alert.setHeaderText("Service Outage");
            alert.setContentText("The digital library service is temporarily unavailable. This is usually due to maintenance or technical issues.\n\nPlease try again in a few minutes or contact support if the issue persists.");
            alert.showAndWait();
        });
    }

    private void showBookNotFoundMessage() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Book Not Available");
            alert.setHeaderText("Book Not Found");
            alert.setContentText("The requested book could not be found in the digital library.\n\nThis may happen if:\n• The book was removed from the library\n• The book ID has changed\n• There's a temporary catalog issue\n\nPlease search for the book again or try a different book.");
            alert.showAndWait();
        });
    }

    private void showAccessDeniedMessage() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Access Restricted");
            alert.setHeaderText("Access Denied");
            alert.setContentText("This book has access restrictions and cannot be read at this time.\n\nSome books may have:\n• Geographic restrictions\n• Limited licensing\n• Copyright protection\n\nPlease check if you have the proper permissions or contact library staff.");
            alert.showAndWait();
        });
    }

    private void showErrorMessage(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Loading Error");
            alert.setHeaderText("Failed to Load Book");
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}
