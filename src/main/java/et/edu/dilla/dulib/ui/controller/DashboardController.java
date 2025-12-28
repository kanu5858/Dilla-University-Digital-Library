package et.edu.dilla.dulib.ui.controller;

import java.util.Map;

import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

public final class DashboardController {

    private final AppContext ctx;
    private final SceneRouter router;

    @FXML private Label welcomeLabel;
    @FXML private Button searchButton;
    @FXML private Button bookshelfButton;
    @FXML private Button adminButton;
    @FXML private Button logoutButton;
    @FXML private Button browseBooksButton;
    @FXML private Button myBookshelfButton;
    @FXML private Button duLibraryButton;
    @FXML private Label recentActivityLabel;
    @FXML private Label statsLabel;
    @FXML private TilePane analyticsGrid;

    public DashboardController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML
    private void initialize() {
        // Set up welcome message
        User u = ctx.currentUser();
        if (u != null) {
            welcomeLabel.setText("Welcome to Dilla University Digital Library!");
        }

        // Admin button visibility
        if (u != null && u.isAdmin()) {
            adminButton.setVisible(true);
            adminButton.setGraphic(new FontIcon("fas-user-shield"));
            adminButton.setOnAction(e -> router.showAdminDashboard());
        } else {
            adminButton.setVisible(false);
        }

        // Set up button actions
        searchButton.setGraphic(new FontIcon("fas-search"));
        searchButton.setOnAction(e -> router.showHome());
        
        bookshelfButton.setGraphic(new FontIcon("fas-book"));
        bookshelfButton.setOnAction(e -> router.showBookshelf());
        
        logoutButton.setGraphic(new FontIcon("fas-sign-out-alt"));
        logoutButton.setOnAction(e -> {
            ctx.clearCurrentUser();
            router.showLogin();
        });

        browseBooksButton.setGraphic(new FontIcon("fas-book-open"));
        browseBooksButton.setOnAction(e -> router.showHome());
        
        myBookshelfButton.setGraphic(new FontIcon("fas-bookmark"));
        myBookshelfButton.setOnAction(e -> router.showBookshelf());
        
        duLibraryButton.setGraphic(new FontIcon("fas-university"));
        duLibraryButton.setOnAction(e -> router.showDULibrary());

        // Load user statistics
        loadUserStats();
        
        // Load library analytics
        loadLibraryAnalytics();
    }

    private void loadUserStats() {
        User u = ctx.currentUser();
        if (u == null) {
            recentActivityLabel.setText("Please login again");
            statsLabel.setText("Books in your collection: 0");
            return;
        }

        try {
            // Load user's book count
            int bookCount = ctx.books().getUserBookCount(u.id());
            statsLabel.setText("Books in your collection: " + bookCount);

            // Load recent activity (last saved book)
            var recentBooks = ctx.books().getRecentBooks(u.id(), 1);
            if (recentBooks.isEmpty()) {
                recentActivityLabel.setText("No recent activity");
            } else {
                var recentBook = recentBooks.get(0);
                recentActivityLabel.setText("Recently saved: " + recentBook.title());
            }
        } catch (Exception ex) {
            recentActivityLabel.setText("Unable to load activity");
            statsLabel.setText("Books in your collection: 0");
        }
    }
    
    private void loadLibraryAnalytics() {
        if (analyticsGrid == null) return;
        
        Thread t = new Thread(() -> {
            try {
                Map<String, Integer> stats = ctx.savedBookRepository().getCategoryStats();
                
                Platform.runLater(() -> {
                    analyticsGrid.getChildren().clear();
                    
                    // Add total count
                    int total = stats.values().stream().mapToInt(Integer::intValue).sum();
                    analyticsGrid.getChildren().add(createStatCard("Total Resources", total, "fas-database", "#3b82f6"));
                    
                    // Add specific categories
                    if (stats.containsKey("Book")) {
                        analyticsGrid.getChildren().add(createStatCard("Books", stats.get("Book"), "fas-book", "#10b981"));
                    }
                    if (stats.containsKey("Exam Paper")) {
                        analyticsGrid.getChildren().add(createStatCard("Exam Papers", stats.get("Exam Paper"), "fas-file-alt", "#f59e0b"));
                    }
                    if (stats.containsKey("Research Paper")) {
                        analyticsGrid.getChildren().add(createStatCard("Research Papers", stats.get("Research Paper"), "fas-flask", "#8b5cf6"));
                    }
                    if (stats.containsKey("Lecture Notes")) {
                        analyticsGrid.getChildren().add(createStatCard("Lecture Notes", stats.get("Lecture Notes"), "fas-sticky-note", "#ec4899"));
                    }
                    if (stats.containsKey("Thesis")) {
                        analyticsGrid.getChildren().add(createStatCard("Theses", stats.get("Thesis"), "fas-graduation-cap", "#6366f1"));
                    }
                });
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }, "AnalyticsLoader");
        t.setDaemon(true);
        t.start();
    }
    
    private VBox createStatCard(String title, int count, String iconLiteral, String colorHex) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(100);
        card.setPrefHeight(80);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 3, 0, 0, 1); -fx-border-color: #e5e7eb; -fx-border-radius: 8;");
        
        FontIcon icon = new FontIcon(iconLiteral);
        icon.setIconSize(24);
        icon.setIconColor(javafx.scene.paint.Color.web(colorHex));
        
        Label countLabel = new Label(String.valueOf(count));
        countLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1f2937;");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #6b7280;");
        
        card.getChildren().addAll(icon, countLabel, titleLabel);
        return card;
    }
}
