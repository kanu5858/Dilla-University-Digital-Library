package et.edu.dilla.dulib.ui.controller;

import java.util.List;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.model.SavedBook;
import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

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
        backButton.setOnAction(e -> router.showHome());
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

    private StackPane createBookCard(SavedBook book) {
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
        
        if (book.coverId() != null) {
            String coverUrl = "https://covers.openlibrary.org/b/id/" + book.coverId() + "-M.jpg";
            coverView.setImage(new Image(coverUrl, true));
        } else {
            coverView.setStyle("-fx-background-color: #f3f4f6; -fx-border-color: #d1d5db; -fx-border-width: 1;");
        }

        Label title = new Label(book.title());
        title.setWrapText(true);
        title.setMaxWidth(140);
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1f2937; -fx-text-alignment: center;");

        String authorText = book.authors() != null && !book.authors().isBlank() ? book.authors() : "Unknown author";
        Label author = new Label(authorText);
        author.setWrapText(true);
        author.setMaxWidth(140);
        author.setStyle("-fx-font-size: 10px; -fx-text-fill: #6b7280; -fx-text-alignment: center;");

        String yearText = book.firstPublishYear() != null ? book.firstPublishYear().toString() : "";
        Label year = new Label(yearText);
        year.setStyle("-fx-font-size: 10px; -fx-text-fill: #9ca3af; -fx-text-alignment: center;");

        HBox buttonBox = new HBox(5);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(5, 0, 0, 0));
        
        Button readButton = new Button();
        readButton.setGraphic(new FontIcon("fas-book-open"));
        readButton.setTooltip(new Tooltip("Read"));
        readButton.setPrefWidth(30);
        readButton.setPrefHeight(30);
        readButton.setStyle("-fx-font-size: 12px; -fx-background-color: #3b82f6; -fx-text-fill: white; -fx-border-radius: 4;");
        readButton.setOnAction(event -> onRead(book));
        
        Button removeButton = new Button();
        removeButton.setGraphic(new FontIcon("fas-trash"));
        removeButton.setTooltip(new Tooltip("Remove"));
        removeButton.setPrefWidth(30);
        removeButton.setPrefHeight(30);
        removeButton.setStyle("-fx-font-size: 12px; -fx-background-color: #ef4444; -fx-text-fill: white; -fx-border-radius: 4;");
        removeButton.setOnAction(event -> onRemove(book));
        
        buttonBox.getChildren().addAll(readButton, removeButton);
        card.getChildren().addAll(coverView, title, author, year, buttonBox);

        Label sourceLabel = new Label(getBookSource(book));
        sourceLabel.setStyle("-fx-background-color: rgba(0,0,0,0.6); -fx-text-fill: white; -fx-font-size: 9px; -fx-padding: 2 5; -fx-background-radius: 0 0 8 0;");
        StackPane.setAlignment(sourceLabel, Pos.TOP_LEFT);

        return new StackPane(card, sourceLabel);
    }
    
    private String getBookSource(SavedBook book) {
        String key = book.openLibraryKey();
        if (key == null) return "Unknown";
        
        if (key.startsWith("file:")) return "DU Library";
        if (key.contains("gutendex.com")) return "Gutendex";
        if (key.contains("archive.org")) return "Internet Archive";
        if (key.startsWith("/works/OL")) return "Open Library";
        
        return "Online";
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
        BookSearchItem bookItem = new BookSearchItem(
            book.openLibraryKey(), book.title(), book.authors(),
            book.coverId(), book.firstPublishYear(), book.college(), book.department()
        );
        router.showReader(bookItem);
    }
}
