package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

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
            adminButton.setOnAction(e -> router.showAdminDashboard());
        } else {
            adminButton.setVisible(false);
        }

        // Set up button actions
        searchButton.setOnAction(e -> router.showHome());
        bookshelfButton.setOnAction(e -> router.showBookshelf());
        logoutButton.setOnAction(e -> {
            ctx.clearCurrentUser();
            router.showLogin();
        });

        browseBooksButton.setOnAction(e -> router.showHome());
        myBookshelfButton.setOnAction(e -> router.showBookshelf());
        duLibraryButton.setOnAction(e -> router.showDULibrary());

        // Load user statistics
        loadUserStats();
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
}
