package et.edu.dilla.dulib.ui.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.model.CollegeDepartment;
import et.edu.dilla.dulib.model.SavedBook;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

public final class ManageBooksController {

    private final AppContext ctx;
    private final SceneRouter router;
    private String selectedCollege = null;
    private String selectedDepartment = null;

    @FXML private Button backButton;
    @FXML private Button refreshButton;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private ComboBox<String> collegeComboBox;
    @FXML private ComboBox<String> departmentComboBox;
    @FXML private Label statusLabel;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox booksContainer;

    public ManageBooksController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML
    private void initialize() {
        statusLabel.setText("");
        
        // Setup college dropdown
        collegeComboBox.getItems().add("All Colleges");
        for (CollegeDepartment college : CollegeDepartment.DILLA_UNIVERSITY_COLLEGES) {
            collegeComboBox.getItems().add(college.college());
        }
        collegeComboBox.setValue("All Colleges");
        
        // Setup event handlers
        backButton.setOnAction(e -> router.showAdminDashboard());
        backButton.setTooltip(new Tooltip("Back to Admin Dashboard"));
        
        refreshButton.setOnAction(e -> loadAllBooks());
        refreshButton.setTooltip(new Tooltip("Refresh book list"));
        
        searchButton.setOnAction(e -> performSearch());
        searchButton.setTooltip(new Tooltip("Search books"));
        
        searchField.setOnAction(e -> performSearch());
        
        collegeComboBox.setOnAction(e -> {
            String selected = collegeComboBox.getValue();
            if (selected != null && !selected.equals("All Colleges")) {
                selectedCollege = selected;
                selectedDepartment = null;
                updateDepartmentComboBox(selected);
                filterBooks();
            } else {
                selectedCollege = null;
                selectedDepartment = null;
                departmentComboBox.getItems().clear();
                departmentComboBox.getItems().add("All Departments");
                departmentComboBox.setValue("All Departments");
                loadAllBooks();
            }
        });
        
        departmentComboBox.setOnAction(e -> {
            String selected = departmentComboBox.getValue();
            if (selected != null && !selected.equals("All Departments")) {
                selectedDepartment = selected;
                filterBooks();
            } else {
                selectedDepartment = null;
                filterBooks();
            }
        });
        
        loadAllBooks();
    }
    
    private void updateDepartmentComboBox(String college) {
        departmentComboBox.getItems().clear();
        departmentComboBox.getItems().add("All Departments");
        
        for (CollegeDepartment cd : CollegeDepartment.DILLA_UNIVERSITY_COLLEGES) {
            if (cd.college().equals(college)) {
                departmentComboBox.getItems().addAll(cd.departments());
                break;
            }
        }
        
        departmentComboBox.setValue("All Departments");
    }

    private void loadAllBooks() {
        statusLabel.setText("Loading all admin books...");
        
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(10));
        scrollPane.setContent(mainContainer);

        Thread t = new Thread(() -> {
            try {
                List<SavedBook> allBooks = ctx.books().listAdminBooks();
                
                if (allBooks.isEmpty()) {
                    Platform.runLater(() -> statusLabel.setText("No books found"));
                    return;
                }
                
                Map<String, Map<String, List<SavedBook>>> booksByCollegeAndDept = allBooks.stream()
                    .collect(Collectors.groupingBy(
                        book -> book.college() != null ? book.college() : "Uncategorized",
                        Collectors.groupingBy(book -> book.department() != null ? book.department() : "General")
                    ));
                
                Platform.runLater(() -> {
                    statusLabel.setText("Total: " + allBooks.size() + " books");
                    
                    for (Map.Entry<String, Map<String, List<SavedBook>>> collegeEntry : booksByCollegeAndDept.entrySet()) {
                        VBox collegeSection = new VBox(10);
                        Label collegeLabel = new Label(collegeEntry.getKey());
                        collegeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1F7A3A; -fx-padding: 10 0 5 0;");
                        collegeSection.getChildren().add(collegeLabel);
                        
                        for (Map.Entry<String, List<SavedBook>> deptEntry : collegeEntry.getValue().entrySet()) {
                            VBox deptSection = new VBox(10);
                            deptSection.setPadding(new Insets(0, 0, 0, 20));
                            
                            Label deptLabel = new Label(deptEntry.getKey());
                            deptLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4B5563;");
                            
                            TilePane bookGrid = new TilePane();
                            bookGrid.setHgap(15);
                            bookGrid.setVgap(15);
                            bookGrid.setPrefColumns(3);
                            
                            for (SavedBook book : deptEntry.getValue()) {
                                BookSearchItem bookItem = new BookSearchItem(
                                    book.openLibraryKey(), book.title(), book.authors(),
                                    book.coverId(), book.firstPublishYear(), book.college(), book.department()
                                );
                                bookGrid.getChildren().add(createManageableBookCard(bookItem));
                            }
                            
                            deptSection.getChildren().addAll(deptLabel, bookGrid);
                            collegeSection.getChildren().add(deptSection);
                        }
                        
                        mainContainer.getChildren().add(collegeSection);
                        mainContainer.getChildren().add(new Separator());
                    }
                });
                
            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Error loading books: " + ex.getMessage()));
            }
        }, "ManageBooksLoader");
        t.setDaemon(true);
        t.start();
    }
    
    private void filterBooks() {
        statusLabel.setText("Filtering books...");
        
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(10));
        scrollPane.setContent(mainContainer);

        Thread t = new Thread(() -> {
            try {
                List<SavedBook> filteredBooks;
                
                if (selectedDepartment != null) {
                    filteredBooks = ctx.books().listBooksByCollegeAndDepartment(selectedCollege, selectedDepartment);
                } else if (selectedCollege != null) {
                    filteredBooks = ctx.books().listBooksByCollege(selectedCollege);
                } else {
                    filteredBooks = ctx.books().listAdminBooks();
                }
                
                Platform.runLater(() -> {
                    if (filteredBooks.isEmpty()) {
                        statusLabel.setText("No books found for selected criteria");
                    } else {
                        statusLabel.setText("Found " + filteredBooks.size() + " books");
                        
                        TilePane bookGrid = new TilePane();
                        bookGrid.setHgap(15);
                        bookGrid.setVgap(15);
                        bookGrid.setPrefColumns(3);
                        
                        for (SavedBook book : filteredBooks) {
                            BookSearchItem bookItem = new BookSearchItem(
                                book.openLibraryKey(), book.title(), book.authors(),
                                book.coverId(), book.firstPublishYear(), book.college(), book.department()
                            );
                            bookGrid.getChildren().add(createManageableBookCard(bookItem));
                        }
                        
                        mainContainer.getChildren().add(bookGrid);
                    }
                });
                
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Error filtering books: " + ex.getMessage()));
            }
        }, "ManageBooksFilter");
        t.setDaemon(true);
        t.start();
    }
    
    private void performSearch() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        if (query.isEmpty()) {
            filterBooks();
            return;
        }

        statusLabel.setText("Searching books...");
        
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(10));
        scrollPane.setContent(mainContainer);

        Thread t = new Thread(() -> {
            try {
                List<SavedBook> allBooks;
                
                if (selectedDepartment != null) {
                    allBooks = ctx.books().listBooksByCollegeAndDepartment(selectedCollege, selectedDepartment);
                } else if (selectedCollege != null) {
                    allBooks = ctx.books().listBooksByCollege(selectedCollege);
                } else {
                    allBooks = ctx.books().listAdminBooks();
                }
                
                String searchQuery = query.toLowerCase();
                List<SavedBook> searchResults = allBooks.stream()
                    .filter(b -> (b.title() != null && b.title().toLowerCase().contains(searchQuery)) || 
                                 (b.authors() != null && b.authors().toLowerCase().contains(searchQuery)))
                    .collect(Collectors.toList());
                
                Platform.runLater(() -> {
                    if (searchResults.isEmpty()) {
                        statusLabel.setText("No results found for '" + query + "'");
                    } else {
                        statusLabel.setText("Found " + searchResults.size() + " books matching '" + query + "'");
                        
                        TilePane bookGrid = new TilePane();
                        bookGrid.setHgap(15);
                        bookGrid.setVgap(15);
                        bookGrid.setPrefColumns(3);
                        
                        for (SavedBook book : searchResults) {
                            BookSearchItem bookItem = new BookSearchItem(
                                book.openLibraryKey(), book.title(), book.authors(),
                                book.coverId(), book.firstPublishYear(), book.college(), book.department()
                            );
                            bookGrid.getChildren().add(createManageableBookCard(bookItem));
                        }
                        
                        mainContainer.getChildren().add(bookGrid);
                    }
                });
                
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Search error: " + ex.getMessage()));
            }
        }, "ManageBooksSearch");
        t.setDaemon(true);
        t.start();
    }

    private StackPane createManageableBookCard(BookSearchItem item) {
        VBox card = new VBox(5);
        card.setPrefWidth(200);
        card.setPrefHeight(320);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        card.setAlignment(Pos.TOP_CENTER);
        
        ImageView coverView = new ImageView();
        coverView.setFitWidth(150);
        coverView.setFitHeight(180);
        coverView.setPreserveRatio(true);
        coverView.setSmooth(true);
        
        if (item.coverId() != null) {
            String coverUrl = "https://covers.openlibrary.org/b/id/" + item.coverId() + "-M.jpg";
            coverView.setImage(new Image(coverUrl, true));
        } else {
            coverView.setStyle("-fx-background-color: #fef3c7; -fx-border-color: #fbbf24; -fx-border-width: 1;");
        }

        Label title = new Label(item.title());
        title.setWrapText(true);
        title.setMaxWidth(180);
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1f2937; -fx-text-alignment: center;");

        String authorText = item.authors() != null && !item.authors().isBlank() ? item.authors() : "Unknown author";
        Label author = new Label(authorText);
        author.setWrapText(true);
        author.setMaxWidth(180);
        author.setStyle("-fx-font-size: 10px; -fx-text-fill: #6b7280; -fx-text-alignment: center;");

        String collegeText = item.college() != null ? item.college() : "Unknown College";
        Label college = new Label(collegeText);
        college.setWrapText(true);
        college.setMaxWidth(180);
        college.setStyle("-fx-font-size: 9px; -fx-text-fill: #9ca3af; -fx-text-alignment: center;");

        String deptText = item.department() != null ? item.department() : "Unknown Department";
        Label dept = new Label(deptText);
        dept.setWrapText(true);
        dept.setMaxWidth(180);
        dept.setStyle("-fx-font-size: 9px; -fx-text-fill: #9ca3af; -fx-text-alignment: center;");

        HBox buttonBox = new HBox(5);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(5, 0, 0, 0));
        
        Button deleteButton = new Button("Delete");
        deleteButton.setPrefWidth(80);
        deleteButton.setPrefHeight(25);
        deleteButton.setStyle("-fx-font-size: 10px; -fx-background-color: #dc2626; -fx-text-fill: white; -fx-border-radius: 4;");
        deleteButton.setOnAction(event -> confirmDelete(item));
        
        buttonBox.getChildren().add(deleteButton);
        card.getChildren().addAll(coverView, title, author, college, dept, buttonBox);

        Label sourceLabel = new Label("Admin Book");
        sourceLabel.setStyle("-fx-background-color: rgba(220, 38, 38, 0.8); -fx-text-fill: white; -fx-font-size: 9px; -fx-padding: 2 5; -fx-background-radius: 0 0 8 0;");
        StackPane.setAlignment(sourceLabel, Pos.TOP_LEFT);

        return new StackPane(card, sourceLabel);
    }
    
    private void confirmDelete(BookSearchItem item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Book");
        alert.setContentText("Are you sure you want to delete '" + item.title() + "'?\n\nThis action cannot be undone.");

        ButtonType confirmButton = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(confirmButton, cancelButton);

        alert.showAndWait().ifPresent(buttonType -> {
            if (buttonType == confirmButton) {
                deleteBook(item);
            }
        });
    }
    
    private void deleteBook(BookSearchItem item) {
        Thread t = new Thread(() -> {
            try {
                // Find the book by openLibraryKey to get its ID
                List<SavedBook> books = ctx.books().listAdminBooks();
                SavedBook bookToDelete = null;
                
                for (SavedBook book : books) {
                    if (book.openLibraryKey().equals(item.openLibraryKey())) {
                        bookToDelete = book;
                        break;
                    }
                }
                
                if (bookToDelete != null) {
                    boolean deleted = ctx.books().deleteBook(bookToDelete.id());
                    
                    Platform.runLater(() -> {
                        if (deleted) {
                            statusLabel.setText("Successfully deleted: " + item.title());
                            // Refresh the view
                            if (selectedCollege != null) {
                                filterBooks();
                            } else {
                                loadAllBooks();
                            }
                        } else {
                            statusLabel.setText("Failed to delete: " + item.title());
                        }
                    });
                } else {
                    Platform.runLater(() -> statusLabel.setText("Book not found: " + item.title()));
                }
                
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Error deleting book: " + ex.getMessage()));
            }
        }, "DeleteBook");
        t.setDaemon(true);
        t.start();
    }
}
