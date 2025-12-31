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
    @FXML private WebView chatWebView; // Single WebView for chat
    @FXML private TextField aiInput;
    @FXML private Button sendAIButton;

    private static final String CHAT_HTML_TEMPLATE = """
        <html>
        <head>
            <style>
                body { font-family: 'Segoe UI', sans-serif; font-size: 13px; background-color: #ffffff; margin: 0; padding: 12px; }
                .message-container { display: flex; flex-direction: column; gap: 12px; }
                .message { padding: 10px 14px; border-radius: 12px; max-width: 85%; line-height: 1.4; word-wrap: break-word; }
                .user { align-self: flex-end; background-color: #e0f2fe; color: #0c4a6e; border-bottom-right-radius: 2px; }
                .ai { align-self: flex-start; background-color: #f3f4f6; color: #1f2937; border-bottom-left-radius: 2px; }
                p { margin: 0 0 8px 0; }
                p:last-child { margin-bottom: 0; }
                code { background-color: rgba(0,0,0,0.05); padding: 2px 4px; border-radius: 4px; font-family: Consolas, monospace; font-size: 0.9em; }
                pre { background-color: #1f2937; color: #f3f4f6; padding: 10px; border-radius: 6px; overflow-x: auto; margin: 8px 0; }
                pre code { background-color: transparent; padding: 0; color: inherit; }
                ul, ol { padding-left: 20px; margin: 8px 0; }
            </style>
            <script>
                function appendUserMessage(text) {
                    const container = document.getElementById('container');
                    const div = document.createElement('div');
                    div.className = 'message user';
                    div.textContent = text;
                    container.appendChild(div);
                    window.scrollTo(0, document.body.scrollHeight);
                }
                
                function appendAIMessage(id) {
                    const container = document.getElementById('container');
                    const div = document.createElement('div');
                    div.className = 'message ai';
                    div.id = id;
                    div.innerHTML = '<span style="color: #6b7280;">Thinking...</span>';
                    container.appendChild(div);
                    window.scrollTo(0, document.body.scrollHeight);
                }
                
                function updateAIMessage(id, html) {
                    const div = document.getElementById(id);
                    if (div) {
                        div.innerHTML = html;
                        // Only auto-scroll if we are near bottom
                        if ((window.innerHeight + window.scrollY) >= document.body.offsetHeight - 100) {
                            window.scrollTo(0, document.body.scrollHeight);
                        }
                    }
                }
            </script>
        </head>
        <body>
            <div id="container" class="message-container"></div>
        </body>
        </html>
    """;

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
        
        // Initialize Chat WebView
        if (chatWebView != null) {
            chatWebView.getEngine().loadContent(CHAT_HTML_TEMPLATE);
            chatWebView.setContextMenuEnabled(false);
        }
        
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
        
        aiInput.clear();
        
        // Append user message to WebView
        String escapedUserMessage = escapeJsString(userMessage);
        chatWebView.getEngine().executeScript("appendUserMessage('" + escapedUserMessage + "')");
        
        // Create ID for AI message
        String messageId = "ai-" + System.currentTimeMillis();
        chatWebView.getEngine().executeScript("appendAIMessage('" + messageId + "')");
        
        // Fetch context from the book (must be done on FX thread)
        String bookText = "";
        try {
            // Try to get text from the page
            Object result = webView.getEngine().executeScript("document.body.innerText");
            if (result != null) {
                bookText = result.toString();
            }
        } catch (Exception e) {
            // Ignore JS errors (e.g. cross-origin restrictions)
        }
        
        final String context;
        if (!bookText.isEmpty()) {
            context = "Context from the book being read (first 2000 chars): " + 
                      (bookText.length() > 2000 ? bookText.substring(0, 2000) : bookText) + "\n\n";
        } else {
            context = "";
        }
        
        // Accumulate response for Markdown parsing
        StringBuilder responseBuilder = new StringBuilder();
        
        // Call AI API with streaming
        Thread t = new Thread(() -> {
            try {
                String prompt = context + "User Question: " + userMessage + "\n\nIMPORTANT: Format your response using Markdown.";
                
                // Use streaming API
                ctx.openRouter().askAIStream(prompt, token -> {
                    Platform.runLater(() -> {
                        responseBuilder.append(token);
                        String markdown = responseBuilder.toString();
                        String html = renderMarkdownToHtml(markdown);
                        String escapedHtml = escapeJsString(html);
                        chatWebView.getEngine().executeScript("updateAIMessage('" + messageId + "', '" + escapedHtml + "')");
                    });
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    String errorHtml = "<span style='color: red;'>Error: " + escapeJsString(e.getMessage()) + "</span>";
                    chatWebView.getEngine().executeScript("updateAIMessage('" + messageId + "', '" + errorHtml + "')");
                });
            }
        });
        t.setDaemon(true);
        t.start();
    }
    
    private String escapeJsString(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
    
    private String renderMarkdownToHtml(String markdown) {
        com.vladsch.flexmark.util.ast.Node document = markdownParser.parse(markdown);
        return htmlRenderer.render(document);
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
