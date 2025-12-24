package et.edu.dilla.dulib.ui.controller;

import java.util.ArrayList;
import java.util.List;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.model.SavedBook;
import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public final class DULibraryController {

    private final AppContext ctx;
    private final SceneRouter router;
    private javafx.animation.PauseTransition searchDelay;

    @FXML private Button backButton;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button refreshButton;
    @FXML private Button bookshelfButton;
    @FXML private Button logoutButton;
    @FXML private Label statusLabel;
    @FXML private TilePane resultsGrid;

    public DULibraryController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML
    private void initialize() {
        statusLabel.setText("");

        // Initialize search delay timer (500ms delay)
        searchDelay = new javafx.animation.PauseTransition(Duration.millis(500));
        searchDelay.setOnFinished(e -> performLiveSearch());

        searchButton.setOnAction(e -> onSearch());
        searchField.setOnAction(e -> onSearch());
        refreshButton.setOnAction(e -> onRefresh());
        
        // Add live search listener to text field
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                resultsGrid.getChildren().clear();
                statusLabel.setText("");
                searchDelay.stop();
                loadAllDULibraryBooks();
            } else {
                // Restart the delay timer
                searchDelay.stop();
                searchDelay.playFromStart();
            }
        });

        backButton.setOnAction(e -> router.showDashboard());
        bookshelfButton.setOnAction(e -> router.showBookshelf());
        logoutButton.setOnAction(e -> {
            ctx.clearCurrentUser();
            router.showLogin();
        });

        User u = ctx.currentUser();
        if (u != null) {
            statusLabel.setText("Welcome, " + u.email());
        }

        // Load all Dilla University Library books
        loadAllDULibraryBooks();
    }

    private VBox createBookCard(BookSearchItem item) {
        // A4 paper size is approximately 210mm x 297mm
        // For book cards, we'll use a proportion that fits well in a grid
        VBox card = new VBox(5);
        card.setPrefWidth(160);  // Adjusted for A4 proportion
        card.setPrefHeight(280); // Adjusted for A4 proportion
        card.setPadding(new Insets(10));
        card.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        card.setAlignment(Pos.TOP_CENTER);
        
        // Create book cover image
        ImageView coverView = new ImageView();
        coverView.setFitWidth(120);
        coverView.setFitHeight(160); // Adjusted for A4 proportion (2:3 ratio)
        coverView.setPreserveRatio(true);
        coverView.setSmooth(true);
        
        // Load cover image if available
        if (item.coverId() != null) {
            String coverUrl;
            // Check if it's a Google Books book (has Google Books ID and special cover ID)
            if (item.openLibraryKey() != null && item.openLibraryKey().contains("/works/") && 
                !item.openLibraryKey().startsWith("/works/OL") && item.coverId() == -1) {
                // Google Books - get cover URL from Google Books service
                coverUrl = ctx.googleBooks().getCoverUrl(item.openLibraryKey());
                if (coverUrl != null) {
                    coverView.setImage(new Image(coverUrl, true));
                } else {
                    coverView.setStyle("-fx-background-color: #fef3c7; -fx-border-color: #fbbf24; -fx-border-width: 1;");
                }
            } else {
                // Open Library format
                coverUrl = "https://covers.openlibrary.org/b/id/" + item.coverId() + "-M.jpg";
                coverView.setImage(new Image(coverUrl, true));
            }
        } else {
            // Default placeholder cover with DU theme
            coverView.setStyle("-fx-background-color: #fef3c7; -fx-border-color: #fbbf24; -fx-border-width: 1;");
        }

        // Create title label
        Label title = new Label(item.title());
        title.setWrapText(true);
        title.setMaxWidth(140);
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1f2937; -fx-text-alignment: center;");

        // Create author label
        String authorText = item.authors();
        if (authorText == null || authorText.isBlank()) {
            authorText = "Unknown author";
        }
        Label author = new Label(authorText);
        author.setWrapText(true);
        author.setMaxWidth(140);
        author.setStyle("-fx-font-size: 10px; -fx-text-fill: #6b7280; -fx-text-alignment: center;");

        // Create year label if available
        String yearText = "";
        if (item.firstPublishYear() != null) {
            yearText = item.firstPublishYear().toString();
        }
        Label year = new Label(yearText);
        year.setStyle("-fx-font-size: 10px; -fx-text-fill: #9ca3af; -fx-text-alignment: center;");

        // Create buttons container
        HBox buttonBox = new HBox(5);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(5, 0, 0, 0));
        
        Button readButton = new Button("Read");
        readButton.setPrefWidth(60);
        readButton.setPrefHeight(25);
        readButton.setStyle("-fx-font-size: 10px; -fx-background-color: #d97706; -fx-text-fill: white; -fx-border-radius: 4;");
        readButton.setOnAction(event -> onRead(item));
        
        Button saveButton = new Button("Save");
        saveButton.setPrefWidth(60);
        saveButton.setPrefHeight(25);
        saveButton.setStyle("-fx-font-size: 10px; -fx-background-color: #10b981; -fx-text-fill: white; -fx-border-radius: 4;");
        saveButton.setOnAction(event -> onSave(item));
        
        buttonBox.getChildren().addAll(readButton, saveButton);

        // Add all components to card
        card.getChildren().addAll(coverView, title, author, year, buttonBox);
        return card;
    }

    private void loadAllDULibraryBooks() {
        statusLabel.setText("Loading Dilla University Library books...");
        resultsGrid.getChildren().clear();

        Thread t = new Thread(() -> {
            try {
                long startTime = System.currentTimeMillis();
                System.out.println("DEBUG: Starting DU Library books query...");
                
                // Load only admin-uploaded books from the database
                List<SavedBook> duBooks = ctx.books().listAdminBooks();
                
                long queryTime = System.currentTimeMillis();
                System.out.println("DEBUG: Database query took " + (queryTime - startTime) + "ms, found " + duBooks.size() + " books");
                
                if (duBooks.isEmpty()) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Dilla University Library: No admin-uploaded books available");
                    });
                    return;
                }
                
                // Load books in batches to improve UI responsiveness
                final int batchSize = 20;
                Platform.runLater(() -> {
                    resultsGrid.getChildren().clear();
                    statusLabel.setText("Dilla University Library: Loading " + duBooks.size() + " books...");
                });
                
                // Process books in batches
                for (int i = 0; i < duBooks.size(); i += batchSize) {
                    final int start = i;
                    final int end = Math.min(i + batchSize, duBooks.size());
                    final List<VBox> batchCards = new ArrayList<>();
                    
                    // Process batch in background thread
                    Thread batchThread = new Thread(() -> {
                        for (int j = start; j < end; j++) {
                            SavedBook book = duBooks.get(j);
                            // Convert SavedBook to BookSearchItem for display
                            BookSearchItem bookItem = new BookSearchItem(
                                book.openLibraryKey(),
                                book.title(),
                                book.authors(),
                                book.coverId(),
                                book.firstPublishYear()
                            );
                            batchCards.add(createBookCard(bookItem));
                        }
                        
                        // Update UI with batch
                        Platform.runLater(() -> {
                            resultsGrid.getChildren().addAll(batchCards);
                            if (end >= duBooks.size()) {
                                statusLabel.setText("Dilla University Library: " + duBooks.size() + " admin-uploaded books available");
                            } else {
                                statusLabel.setText("Dilla University Library: Loaded " + end + " of " + duBooks.size() + " books...");
                            }
                        });
                    }, "DULibraryBatch-" + i);
                    batchThread.setDaemon(true);
                    batchThread.start();
                    
                    // Small delay between batches to prevent overwhelming the UI
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                
            } catch (Exception ex) {
                System.out.println("DEBUG: Error loading DU Library books: " + ex.getMessage());
                ex.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Error loading DU Library books: " + ex.getMessage()));
            }
        }, "DULibraryLoader");
        t.setDaemon(true);
        t.start();
    }

    private void performLiveSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim();
        if (q.isEmpty()) {
            statusLabel.setText("Type something to search DU Library");
            return;
        }

        statusLabel.setText("Searching DU Library...");
        resultsGrid.getChildren().clear();

        Thread t = new Thread(() -> {
            try {
                // This would search through admin-uploaded books
                // For now, we'll simulate with a search message
                Platform.runLater(() -> {
                    statusLabel.setText("DU Library search for '" + q + "' - Feature coming soon");
                    // TODO: Implement search through admin-uploaded books
                });
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Search error: " + ex.getMessage()));
            }
        }, "DULibrarySearch");
        t.setDaemon(true);
        t.start();
    }

    private void onSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim();
        if (q.isEmpty()) {
            statusLabel.setText("Type something to search DU Library");
            return;
        }

        statusLabel.setText("Searching DU Library...");
        resultsGrid.getChildren().clear();

        Thread t = new Thread(() -> {
            try {
                // TODO: Implement search through admin-uploaded books
                Platform.runLater(() -> {
                    statusLabel.setText("DU Library search for '" + q + "' - Feature coming soon");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Search error: " + ex.getMessage()));
            }
        }, "DULibrarySearch");
        t.setDaemon(true);
        t.start();
    }

    private void onRead(BookSearchItem item) {
        System.out.println("DEBUG: onRead called for DU Library book: " + item.title());
        statusLabel.setText("Opening book reader...");
        router.showReader(item);
    }

    private void onSave(BookSearchItem item) {
        User u = ctx.currentUser();
        if (u == null) {
            statusLabel.setText("Please login again");
            router.showLogin();
            return;
        }

        try {
            ctx.books().saveToBookshelf(u.id(), item);
            statusLabel.setText("Saved to your bookshelf");
        } catch (Exception ex) {
            statusLabel.setText(ex.getMessage());
        }
    }

    private void onRefresh() {
        // Clear search field and reload all DU Library books
        searchField.clear();
        loadAllDULibraryBooks();
    }
}
