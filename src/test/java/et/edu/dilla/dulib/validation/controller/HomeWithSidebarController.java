package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.BookSearchItem;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public final class HomeWithSidebarController {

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
    @FXML private Label currentSelectionLabel;
    @FXML private TilePane resultsGrid;

    public HomeWithSidebarController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML
    private void initialize() {
        statusLabel.setText("");
        if (currentSelectionLabel != null) {
            currentSelectionLabel.setText("Online Books");
        }

        searchDelay = new javafx.animation.PauseTransition(Duration.millis(500));
        searchDelay.setOnFinished(e -> performLiveSearch());

        backButton.setOnAction(e -> router.showDashboard());
        searchButton.setOnAction(e -> onSearch());
        searchField.setOnAction(e -> onSearch());
        refreshButton.setOnAction(e -> onRefresh());
        
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                resultsGrid.getChildren().clear();
                statusLabel.setText("");
                searchDelay.stop();
                showPopularBooks();
            } else {
                searchDelay.stop();
                searchDelay.playFromStart();
            }
        });

        bookshelfButton.setOnAction(e -> router.showBookshelf());
        logoutButton.setOnAction(e -> {
            ctx.clearCurrentUser();
            router.showLogin();
        });

        User u = ctx.currentUser();
        if (u != null) {
            statusLabel.setText("Welcome, " + u.email());
        }

        showPopularBooks();
    }

    private StackPane createBookCard(BookSearchItem item) {
        VBox card = new VBox(5);
        card.setPrefWidth(160);
        card.setPrefHeight(280);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        card.setAlignment(Pos.TOP_CENTER);
        
        ImageView coverView = new ImageView();
        coverView.setFitWidth(120);
        coverView.setFitHeight(160);
        coverView.setPreserveRatio(true);
        coverView.setSmooth(true);
        
        if (item.coverId() != null) {
            String coverUrl = "https://covers.openlibrary.org/b/id/" + item.coverId() + "-M.jpg";
            coverView.setImage(new Image(coverUrl, true));
        } else {
            coverView.setStyle("-fx-background-color: #f3f4f6; -fx-border-color: #d1d5db; -fx-border-width: 1;");
        }

        Label title = new Label(item.title());
        title.setWrapText(true);
        title.setMaxWidth(140);
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1f2937; -fx-text-alignment: center;");

        String authorText = item.authors() != null && !item.authors().isBlank() ? item.authors() : "Unknown author";
        Label author = new Label(authorText);
        author.setWrapText(true);
        author.setMaxWidth(140);
        author.setStyle("-fx-font-size: 10px; -fx-text-fill: #6b7280; -fx-text-alignment: center;");

        String yearText = item.firstPublishYear() != null ? item.firstPublishYear().toString() : "";
        Label year = new Label(yearText);
        year.setStyle("-fx-font-size: 10px; -fx-text-fill: #9ca3af; -fx-text-alignment: center;");

        HBox buttonBox = new HBox(5);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(5, 0, 0, 0));
        
        Button readButton = new Button("Read");
        readButton.setPrefWidth(60);
        readButton.setPrefHeight(25);
        readButton.setStyle("-fx-font-size: 10px; -fx-background-color: #3b82f6; -fx-text-fill: white; -fx-border-radius: 4;");
        readButton.setOnAction(event -> onRead(item));
        
        Button saveButton = new Button("Save");
        saveButton.setPrefWidth(60);
        saveButton.setPrefHeight(25);
        saveButton.setStyle("-fx-font-size: 10px; -fx-background-color: #10b981; -fx-text-fill: white; -fx-border-radius: 4;");
        saveButton.setOnAction(event -> onSave(item));
        
        buttonBox.getChildren().addAll(readButton, saveButton);
        card.getChildren().addAll(coverView, title, author, year, buttonBox);

        Label sourceLabel = new Label(getBookSource(item));
        sourceLabel.setStyle("-fx-background-color: rgba(0,0,0,0.6); -fx-text-fill: white; -fx-font-size: 9px; -fx-padding: 2 5; -fx-background-radius: 0 0 8 0;");
        StackPane.setAlignment(sourceLabel, Pos.TOP_LEFT);

        return new StackPane(card, sourceLabel);
    }
    
    private String getBookSource(BookSearchItem item) {
        String key = item.openLibraryKey();
        if (key == null) return "Unknown";
        
        if (key.startsWith("file:")) return "DU Library";
        if (key.contains("gutendex.com")) return "Gutendex";
        if (key.contains("archive.org")) return "Internet Archive";
        if (key.startsWith("/works/OL")) return "Open Library";
        
        return "Online";
    }

    private void performLiveSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim();
        if (q.isEmpty()) {
            statusLabel.setText("Type something to search");
            return;
        }

        statusLabel.setText("Searching...");
        resultsGrid.getChildren().clear();

        Thread t = new Thread(() -> {
            try {
                ctx.bookSearch().search(q, 20).thenAccept(items -> {
                    Platform.runLater(() -> {
                        resultsGrid.getChildren().clear();
                        for (BookSearchItem item : items) {
                            resultsGrid.getChildren().add(createBookCard(item));
                        }
                        statusLabel.setText("Found " + items.size() + " results from " + ctx.bookSearch().getServiceName());
                    });
                }).exceptionally(throwable -> {
                    Platform.runLater(() -> statusLabel.setText("Search error: " + throwable.getMessage()));
                    return null;
                });
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText(ex.getMessage()));
            }
        }, "LiveBookSearch");
        t.setDaemon(true);
        t.start();
    }

    private void onSearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim();
        if (q.isEmpty()) {
            statusLabel.setText("Type something to search");
            return;
        }

        statusLabel.setText("Searching...");
        resultsGrid.getChildren().clear();

        Thread t = new Thread(() -> {
            try {
                ctx.bookSearch().search(q, 20).thenAccept(items -> {
                    Platform.runLater(() -> {
                        resultsGrid.getChildren().clear();
                        for (BookSearchItem item : items) {
                            resultsGrid.getChildren().add(createBookCard(item));
                        }
                        statusLabel.setText("Found " + items.size() + " results from " + ctx.bookSearch().getServiceName());
                    });
                }).exceptionally(throwable -> {
                    Platform.runLater(() -> statusLabel.setText("Search error: " + throwable.getMessage()));
                    return null;
                });
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText(ex.getMessage()));
            }
        }, "AggregatedBookSearch");
        t.setDaemon(true);
        t.start();
    }

    private void onRead(BookSearchItem item) {
        router.showReader(item);
    }

    private void onSave(BookSearchItem item) {
        User u = ctx.currentUser();
        if (u == null) {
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

    private void showPopularBooks() {
        statusLabel.setText("Loading suggested books...");
        resultsGrid.getChildren().clear();

        String[] popularQueries = {
            "java programming", "data science", "machine learning", "web development", "artificial intelligence",
            "history of ethiopia", "african literature", "economics", "psychology", "biology",
            "physics", "chemistry", "mathematics", "philosophy", "art history",
            "environmental science", "political science", "sociology", "anthropology", "medicine"
        };
        String randomQuery = popularQueries[(int) (Math.random() * popularQueries.length)];
        
        Thread t = new Thread(() -> {
            try {
                ctx.bookSearch().search(randomQuery, 12).thenAccept(items -> {
                    Platform.runLater(() -> {
                        resultsGrid.getChildren().clear();
                        for (BookSearchItem item : items) {
                            resultsGrid.getChildren().add(createBookCard(item));
                        }
                        statusLabel.setText("Suggested books: " + randomQuery + " (" + items.size() + " found)");
                    });
                }).exceptionally(throwable -> {
                    Platform.runLater(() -> statusLabel.setText("Error loading suggestions: " + throwable.getMessage()));
                    return null;
                });
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Error loading suggestions: " + ex.getMessage()));
            }
        }, "PopularBooksLoader");
        t.setDaemon(true);
        t.start();
    }

    private void onRefresh() {
        searchField.clear();
        showPopularBooks();
    }
}
