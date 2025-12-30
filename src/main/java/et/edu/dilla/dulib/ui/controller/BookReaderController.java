package et.edu.dilla.dulib.ui.controller;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;

public final class BookReaderController {

    private final AppContext ctx;
    private final SceneRouter router;
    private BookSearchItem currentBook;
    
    // Markdown parser and renderer
    private final Parser markdownParser;
    private final HtmlRenderer htmlRenderer;

    @FXML private WebView webView;
    @FXML private Button backButton;
    @FXML private Label titleLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private VBox loadingOverlay;
    @FXML private Label loadingText;
    @FXML private Label connectionStatus;
    @FXML private Button retryButton;
    
    // AI Assistant UI
    @FXML private Button askAIButton;
    @FXML private VBox aiOverlay;
    @FXML private Button closeAIButton;
    @FXML private VBox chatHistory;
    @FXML private TextField aiInput;
    @FXML private Button sendAIButton;
    @FXML private Button copyTextButton;
    @FXML private Button readWithAIButton;

    public BookReaderController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
        
        // Initialize Markdown parser
        this.markdownParser = Parser.builder().build();
        this.htmlRenderer = HtmlRenderer.builder().build();
    }

    @FXML
    private void initialize() {
        backButton.setOnAction(e -> {
            if (currentBook != null && currentBook.openLibraryKey() != null && currentBook.openLibraryKey().startsWith("file:")) {
                router.showDULibrary();
            } else {
                router.showBookshelf();
            }
        });
        
        // Optimize WebView performance on startup
        webView.getEngine().setJavaScriptEnabled(true);
        webView.getEngine().setCreatePopupHandler(null); // Block popups for performance
        webView.setCache(true); // Enable caching
        
        retryButton.setOnAction(e -> {
            if (currentBook != null) {
                retryButton.setVisible(false);
                loadBook(currentBook);
            }
        });
        retryButton.setVisible(false);
        
        // AI UI setup
        askAIButton.setOnAction(e -> aiOverlay.setVisible(true));
        closeAIButton.setOnAction(e -> aiOverlay.setVisible(false));
        sendAIButton.setOnAction(e -> onSendToAI());
        aiInput.setOnAction(e -> onSendToAI());
        aiOverlay.setVisible(false);
        
        // Text selection and AI reading setup
        copyTextButton.setOnAction(e -> onCopySelectedText());
        readWithAIButton.setOnAction(e -> onReadSelectedWithAI());
        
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
                    statusLabel.setText("Ready");
                    connectionStatus.setText("Connected");
                    connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #059669; -fx-font-weight: 600;");
                });
            } else if (newState == Worker.State.FAILED) {
                Platform.runLater(() -> {
                    progressBar.setVisible(false);
                    loadingOverlay.setVisible(false);
                    statusLabel.setText("Failed to load book");
                    connectionStatus.setText("Connection Failed");
                    connectionStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef4444; -fx-font-weight: 600;");
                    
                    Throwable error = webView.getEngine().getLoadWorker().getException();
                    String errorMsg = "Failed to load the book.";
                    if (error != null) {
                        errorMsg += "\n\nError details: " + error.getMessage();
                        if (error.getMessage() != null && error.getMessage().toLowerCase().contains("timeout")) {
                            retryButton.setVisible(true);
                        }
                    }
                    showErrorMessage(errorMsg);
                });
            }
        });
    }

    public void loadBook(BookSearchItem book) {
        this.currentBook = book;
        titleLabel.setText(book.title());
        statusLabel.setText("Loading book...");
        progressBar.setVisible(true);
        
        // Optimize WebView performance
        webView.getEngine().setJavaScriptEnabled(true);
        webView.getEngine().setCreatePopupHandler(null); // Block popups
        
        String bookUrl = null;
        if (book.openLibraryKey() != null && (book.openLibraryKey().startsWith("http://") || book.openLibraryKey().startsWith("https://"))) {
            bookUrl = book.openLibraryKey();
        } else if (book.openLibraryKey() != null && book.openLibraryKey().startsWith("file://")) {
            bookUrl = book.openLibraryKey();
        } else if (book.openLibraryKey() != null && book.openLibraryKey().contains("/works/")) {
            bookUrl = "https://openlibrary.org" + book.openLibraryKey();
        }

        if (bookUrl != null) {
            // Load with optimized settings
            if (bookUrl.endsWith(".pdf")) {
                statusLabel.setText("Loading PDF viewer...");
                loadPDFWithOnlineReader(bookUrl);
            } else {
                statusLabel.setText("Loading book content...");
                // Preload the URL for faster loading
                webView.getEngine().getLoadWorker().cancel(); // Cancel any previous loading
                webView.getEngine().load(bookUrl);
            }
        } else {
            statusLabel.setText("No readable URL available for this book.");
            progressBar.setVisible(false);
            showErrorMessage("This book is not available for reading.");
        }
    }
    
    private void onSendToAI() {
        String userMessage = aiInput.getText();
        if (userMessage == null || userMessage.isBlank()) return;
        
        // Add user message to chat history
        Label userLabel = new Label("You: " + userMessage);
        userLabel.setWrapText(true);
        userLabel.setStyle("-fx-background-color: #e0f2fe; -fx-padding: 8; -fx-background-radius: 8;");
        chatHistory.getChildren().add(userLabel);
        
        aiInput.clear();
        
        // Create AI response WebView for Markdown rendering
        WebView aiWebView = new WebView();
        aiWebView.setPrefHeight(100); // Initial height
        aiWebView.setStyle("-fx-background-color: #f3f4f6; -fx-padding: 8; -fx-background-radius: 8;");
        // Disable context menu
        aiWebView.setContextMenuEnabled(false);
        chatHistory.getChildren().add(aiWebView);
        
        // Accumulate response for Markdown parsing
        StringBuilder responseBuilder = new StringBuilder();
        
        // Call AI API with streaming
        Thread t = new Thread(() -> {
            try {
                String bookText = "";
                try {
                    // Try to get text from the page, but don't fail if we can't (e.g. cross-origin)
                    Object result = webView.getEngine().executeScript("document.body.innerText");
                    if (result != null) {
                        bookText = result.toString();
                    }
                } catch (Exception e) {
                    // Ignore JS errors
                }
                
                String context = "";
                if (!bookText.isEmpty()) {
                    context = "Context from the book being read (first 2000 chars): " + 
                              (bookText.length() > 2000 ? bookText.substring(0, 2000) : bookText) + "\n\n";
                }
                
                String prompt = context + "User Question: " + userMessage + "\n\nIMPORTANT: Format your response using Markdown.";
                
                // Use streaming API
                ctx.openRouter().askAIStream(prompt, token -> {
                    Platform.runLater(() -> {
                        responseBuilder.append(token);
                        String markdown = responseBuilder.toString();
                        String html = renderMarkdownToHtml(markdown);
                        aiWebView.getEngine().loadContent(html);
                        
                        // Adjust height (approximate)
                        // A better way would be to use JS to get scrollHeight, but this is a simple heuristic
                        int lines = markdown.split("\n").length;
                        double height = Math.max(100, lines * 20 + 50);
                        aiWebView.setPrefHeight(height);
                    });
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    Label errorLabel = new Label("Error: " + e.getMessage());
                    errorLabel.setStyle("-fx-text-fill: red;");
                    chatHistory.getChildren().add(errorLabel);
                });
            }
        });
        t.setDaemon(true);
        t.start();
    }
    
    private String renderMarkdownToHtml(String markdown) {
        com.vladsch.flexmark.util.ast.Node document = markdownParser.parse(markdown);
        String htmlContent = htmlRenderer.render(document);
        
        return "<html><head><style>" +
               "body { font-family: 'Segoe UI', sans-serif; font-size: 12px; color: #1f2937; margin: 0; padding: 8px; background-color: #f3f4f6; }" +
               "p { margin-bottom: 8px; }" +
               "code { background-color: #e5e7eb; padding: 2px 4px; border-radius: 4px; font-family: monospace; }" +
               "pre { background-color: #1f2937; color: #f3f4f6; padding: 8px; border-radius: 4px; overflow-x: auto; }" +
               "pre code { background-color: transparent; color: inherit; }" +
               "h1, h2, h3 { margin-top: 16px; margin-bottom: 8px; color: #111827; }" +
               "ul, ol { padding-left: 20px; margin-bottom: 8px; }" +
               "li { margin-bottom: 4px; }" +
               "</style></head><body>" + htmlContent + "</body></html>";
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
            
            // Optimize PDF loading
            webView.getEngine().setJavaScriptEnabled(true);
            webView.getEngine().load(viewerUrl);
            
        } catch (Exception e) {
            System.err.println("DEBUG: Error loading PDF viewer: " + e.getMessage());
            // Fallback to direct PDF loading
            statusLabel.setText("Loading PDF directly...");
            webView.getEngine().load(pdfUrl);
        }
    }

    private void onCopySelectedText() {
        try {
            // Get selected text from WebView
            String selectedText = (String) webView.getEngine().executeScript(
                "window.getSelection().toString()"
            );
            
            if (selectedText != null && !selectedText.trim().isEmpty()) {
                // Copy to clipboard
                java.util.Map<javafx.scene.input.DataFormat, Object> content = 
                    java.util.Collections.singletonMap(javafx.scene.input.DataFormat.PLAIN_TEXT, selectedText);
                javafx.scene.input.Clipboard.getSystemClipboard().setContent(content);
                statusLabel.setText("Text copied to clipboard");
            } else {
                statusLabel.setText("No text selected");
            }
        } catch (Exception e) {
            statusLabel.setText("Failed to copy text");
            System.err.println("Error copying text: " + e.getMessage());
        }
    }

    private void onReadSelectedWithAI() {
        try {
            // Get selected text from WebView
            String selectedText = (String) webView.getEngine().executeScript(
                "window.getSelection().toString()"
            );
            
            if (selectedText != null && !selectedText.trim().isEmpty()) {
                // Show AI overlay with selected text
                aiOverlay.setVisible(true);
                aiInput.setText("Explain this text: " + selectedText);
                onSendToAI();
            } else {
                statusLabel.setText("No text selected - please select text first");
            }
        } catch (Exception e) {
            statusLabel.setText("Failed to read selected text");
            System.err.println("Error reading selected text: " + e.getMessage());
        }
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
