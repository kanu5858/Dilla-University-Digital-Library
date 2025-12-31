package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
    
    // New analytics labels
    @FXML private Label collectionCountLabel;
    @FXML private Label totalBooksCountLabel;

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
            if (collectionCountLabel != null) collectionCountLabel.setText("0");
            return;
        }

        try {
            // Load user's book count
            int bookCount = ctx.books().getUserBookCount(u.id());
            if (collectionCountLabel != null) collectionCountLabel.setText(String.valueOf(bookCount));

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
            if (collectionCountLabel != null) collectionCountLabel.setText("0");
        }
    }
    
    private void loadLibraryAnalytics() {
        try {
            // This is a simplified version. In a real app, you might want dedicated methods in your services
            // to get these counts efficiently.
            int totalBooks = ctx.books().listAllBooks().size();
            
            if (totalBooksCountLabel != null) totalBooksCountLabel.setText(String.valueOf(totalBooks));
        } catch (Exception ex) {
            if (totalBooksCountLabel != null) totalBooksCountLabel.setText("N/A");
        }
    }
}
