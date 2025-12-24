package et.edu.dilla.dulib.ui.controller;

import java.util.List;

import et.edu.dilla.dulib.model.SavedBook;
import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

public final class BookshelfController {

    private final AppContext ctx;
    private final SceneRouter router;

    @FXML private Button backButton;
    @FXML private Label statusLabel;
    @FXML private TilePane bookshelfGrid;

    public BookshelfController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML
    private void initialize() {
        statusLabel.setText("");
        backButton.setOnAction(e -> router.showDashboard());

        reload();
    }

    private void reload() {
        User u = ctx.currentUser();
        if (u == null) {
            router.showLogin();
            return;
        }

        List<SavedBook> items = ctx.books().listBookshelf(u.id());
        bookshelfGrid.getChildren().clear();
        
        for (SavedBook book : items) {
            bookshelfGrid.getChildren().add(createBookCard(book));
        }
        
        statusLabel.setText("You have " + items.size() + " saved books");
    }

    private VBox createBookCard(SavedBook book) {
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
        if (book.coverId() != null) {
            String coverUrl;
            // Check if it's a Google Books book (has Google Books ID and special cover ID)
            if (book.openLibraryKey() != null && book.openLibraryKey().contains("/works/") && 
                !book.openLibraryKey().startsWith("/works/OL") && book.coverId() == -1) {
                // Google Books - get cover URL from Google Books service
                coverUrl = ctx.googleBooks().getCoverUrl(book.openLibraryKey());
                if (coverUrl != null) {
                    coverView.setImage(new Image(coverUrl, true));
                } else {
                    coverView.setStyle("-fx-background-color: #f3f4f6; -fx-border-color: #d1d5db; -fx-border-width: 1;");
                }
            } else {
                // Open Library format
                coverUrl = "https://covers.openlibrary.org/b/id/" + book.coverId() + "-M.jpg";
                coverView.setImage(new Image(coverUrl, true));
            }
        } else {
            // Default placeholder cover
            coverView.setStyle("-fx-background-color: #f3f4f6; -fx-border-color: #d1d5db; -fx-border-width: 1;");
        }

        // Create title label
        Label title = new Label(book.title());
        title.setWrapText(true);
        title.setMaxWidth(140);
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1f2937; -fx-text-alignment: center;");

        // Create author label
        String authorText = book.authors();
        if (authorText == null || authorText.isBlank()) {
            authorText = "Unknown author";
        }
        Label author = new Label(authorText);
        author.setWrapText(true);
        author.setMaxWidth(140);
        author.setStyle("-fx-font-size: 10px; -fx-text-fill: #6b7280; -fx-text-alignment: center;");

        // Create year label if available
        String yearText = "";
        if (book.firstPublishYear() != null) {
            yearText = book.firstPublishYear().toString();
        }
        Label year = new Label(yearText);
        year.setStyle("-fx-font-size: 10px; -fx-text-fill: #9ca3af; -fx-text-alignment: center;");

        // Create buttons container - moved under the cover
        HBox buttonBox = new HBox(5);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(5, 0, 0, 0));
        
        Button readButton = new Button("Read");
        readButton.setPrefWidth(60);
        readButton.setPrefHeight(25);
        readButton.setStyle("-fx-font-size: 10px; -fx-background-color: #3b82f6; -fx-text-fill: white; -fx-border-radius: 4;");
        readButton.setOnAction(event -> onRead(book));
        
        Button removeButton = new Button("Remove");
        removeButton.setPrefWidth(60);
        removeButton.setPrefHeight(25);
        removeButton.setStyle("-fx-font-size: 10px; -fx-background-color: #ef4444; -fx-text-fill: white; -fx-border-radius: 4;");
        removeButton.setOnAction(event -> onRemove(book));
        
        buttonBox.getChildren().addAll(readButton, removeButton);

        // Add all components to card
        card.getChildren().addAll(coverView, title, author, year, buttonBox);
        return card;
    }

    private void onRemove(SavedBook book) {
        User u = ctx.currentUser();
        if (u == null) {
            router.showLogin();
            return;
        }

        try {
            ctx.books().removeFromBookshelf(u.id(), book.id());
            reload();
        } catch (Exception ex) {
            statusLabel.setText(ex.getMessage());
        }
    }

    private void onRead(SavedBook book) {
        // Convert SavedBook to BookSearchItem for the reader
        et.edu.dilla.dulib.model.BookSearchItem bookItem = new et.edu.dilla.dulib.model.BookSearchItem(
            book.openLibraryKey(),
            book.title(),
            book.authors(),
            book.coverId(),
            book.firstPublishYear()
        );
        router.showReader(bookItem);
    }
}
