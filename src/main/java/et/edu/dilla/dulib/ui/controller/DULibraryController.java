package et.edu.dilla.dulib.ui.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.model.CollegeDepartment;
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
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

public final class DULibraryController {

    private final AppContext ctx;
    private final SceneRouter router;
    private javafx.animation.PauseTransition searchDelay;
    private String selectedCollege = null;
    private String selectedDepartment = null;

    @FXML private Button backButton;
    @FXML private Button sidebarToggleButton;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button refreshButton;
    @FXML private Button bookshelfButton;
    @FXML private Button logoutButton;
    @FXML private Label statusLabel;
    @FXML private Label currentSelectionLabel;
    @FXML private TilePane resultsGrid;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox collegesContainer;
    @FXML private VBox sidebarContainer;

    public DULibraryController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML
    private void initialize() {
        statusLabel.setText("");
        if (currentSelectionLabel != null) {
            currentSelectionLabel.setText("All Books");
        }

        searchDelay = new javafx.animation.PauseTransition(Duration.millis(500));
        searchDelay.setOnFinished(e -> performLiveSearch());

        searchButton.setGraphic(new FontIcon("fas-search"));
        searchButton.setTooltip(new Tooltip("Search"));
        searchButton.setOnAction(e -> onSearch());
        
        searchField.setOnAction(e -> onSearch());
        
        refreshButton.setGraphic(new FontIcon("fas-sync-alt"));
        refreshButton.setTooltip(new Tooltip("Refresh"));
        refreshButton.setOnAction(e -> onRefresh());
        
        if (sidebarToggleButton != null) {
            sidebarToggleButton.setOnAction(e -> toggleSidebar());
        }
        
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                searchDelay.stop();
                loadAllDULibraryBooks();
            } else {
                searchDelay.stop();
                searchDelay.playFromStart();
            }
        });

        backButton.setGraphic(new FontIcon("fas-arrow-left"));
        backButton.setTooltip(new Tooltip("Back"));
        backButton.setOnAction(e -> router.showHome());
        
        bookshelfButton.setText("");
        bookshelfButton.setGraphic(new FontIcon("fas-bookmark"));
        bookshelfButton.setTooltip(new Tooltip("My Bookshelf"));
        bookshelfButton.setOnAction(e -> router.showBookshelf());
        
        logoutButton.setText("");
        logoutButton.setGraphic(new FontIcon("fas-sign-out-alt"));
        logoutButton.setTooltip(new Tooltip("Logout"));
        logoutButton.setOnAction(e -> {
            ctx.clearCurrentUser();
            router.showLogin();
        });

        User u = ctx.currentUser();
        if (u != null) {
            statusLabel.setText("Welcome, " + u.email());
        }

        initializeSidebar();
        loadAllDULibraryBooks();
    }

    private void toggleSidebar() {
        if (sidebarContainer != null) {
            boolean isVisible = sidebarContainer.isVisible();
            sidebarContainer.setVisible(!isVisible);
            sidebarContainer.setManaged(!isVisible);
        }
    }

    private void initializeSidebar() {
        if (collegesContainer == null) return;

        // Add "All Books" option
        Button allBooksButton = createSidebarButton("All Books", null, null);
        allBooksButton.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white;");
        collegesContainer.getChildren().add(allBooksButton);
        collegesContainer.getChildren().add(new Separator());

        // Add colleges and departments
        for (CollegeDepartment college : CollegeDepartment.DILLA_UNIVERSITY_COLLEGES) {
            // College button
            Button collegeButton = createSidebarButton(college.college(), college.college(), null);
            collegesContainer.getChildren().add(collegeButton);

            // Departments container (initially hidden)
            VBox departmentsContainer = new VBox(2);
            departmentsContainer.setPadding(new Insets(0, 0, 0, 20));
            departmentsContainer.setManaged(false);
            departmentsContainer.setVisible(false);

            for (String department : college.departments()) {
                Button deptButton = createSidebarButton("  " + department, college.college(), department);
                deptButton.setStyle("-fx-font-size: 11px; -fx-background-color: #f8f9fa; -fx-text-fill: #6c757d;");
                departmentsContainer.getChildren().add(deptButton);
            }

            // Toggle departments visibility
            collegeButton.setOnAction(e -> {
                boolean isVisible = departmentsContainer.isVisible();
                departmentsContainer.setVisible(!isVisible);
                departmentsContainer.setManaged(!isVisible);
                
                // Update button style
                if (isVisible) {
                    collegeButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
                } else {
                    collegeButton.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white;");
                }
                
                // Also trigger selection logic for the college
                resetAllButtonStyles();
                collegeButton.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white;");
                selectedCollege = college.college();
                selectedDepartment = null;
                if (currentSelectionLabel != null) {
                    currentSelectionLabel.setText(college.college());
                }
                filterBooksBySelection();
            });

            collegesContainer.getChildren().add(departmentsContainer);
            collegesContainer.getChildren().add(new Separator());
        }
    }

    private Button createSidebarButton(String text, String college, String department) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-border-radius: 4; -fx-background-radius: 4;");
        button.setPadding(new Insets(8, 12, 8, 12));

        if (department != null || college == null) { // For departments or "All Books"
             button.setOnAction(e -> {
                // Reset all button styles
                resetAllButtonStyles();
                
                // Highlight selected button
                button.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white;");
                
                // Update selection
                selectedCollege = college;
                selectedDepartment = department;
                
                // Update current selection label
                if (currentSelectionLabel != null) {
                    if (college == null) {
                        currentSelectionLabel.setText("All Books");
                    } else if (department == null) {
                        currentSelectionLabel.setText(college);
                    } else {
                        currentSelectionLabel.setText(department);
                    }
                }
                
                // Filter books based on selection
                filterBooksBySelection();
            });
        }

        return button;
    }

    private void resetAllButtonStyles() {
        for (javafx.scene.Node node : collegesContainer.getChildren()) {
            if (node instanceof Button button) {
                if (button.getText().equals("All Books")) {
                    button.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
                } else if (!button.getText().startsWith("  ")) {
                    button.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
                }
            } else if (node instanceof VBox vbox) {
                 for (javafx.scene.Node child : vbox.getChildren()) {
                     if (child instanceof Button button) {
                         button.setStyle("-fx-font-size: 11px; -fx-background-color: #f8f9fa; -fx-text-fill: #6c757d;");
                     }
                 }
            }
        }
    }

    private void filterBooksBySelection() {
        if (selectedCollege == null) {
            loadAllDULibraryBooks();
            return;
        }

        statusLabel.setText("Loading books for " + (selectedDepartment != null ? selectedDepartment : selectedCollege) + "...");
        
        // Use a TilePane for filtered results
        TilePane filteredGrid = new TilePane();
        filteredGrid.setHgap(20);
        filteredGrid.setVgap(20);
        filteredGrid.setPrefColumns(4);
        scrollPane.setContent(filteredGrid);

        Thread t = new Thread(() -> {
            try {
                List<SavedBook> allBooks = ctx.books().listAdminBooks();
                
                List<SavedBook> filteredBooks = allBooks.stream()
                    .filter(book -> {
                        if (selectedDepartment != null) {
                            return selectedDepartment.equals(book.department());
                        } else {
                            return selectedCollege.equals(book.college());
                        }
                    })
                    .collect(Collectors.toList());

                Platform.runLater(() -> {
                    if (filteredBooks.isEmpty()) {
                        statusLabel.setText("No books found for " + (selectedDepartment != null ? selectedDepartment : selectedCollege));
                    } else {
                        statusLabel.setText("Found " + filteredBooks.size() + " books");
                        for (SavedBook book : filteredBooks) {
                            BookSearchItem bookItem = new BookSearchItem(
                                book.openLibraryKey(), book.title(), book.authors(),
                                book.coverId(), book.firstPublishYear(), book.college(), book.department()
                            );
                            filteredGrid.getChildren().add(createBookCard(bookItem));
                        }
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Error filtering books: " + ex.getMessage()));
            }
        }, "DULibraryFilter");
        t.setDaemon(true);
        t.start();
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
            coverView.setStyle("-fx-background-color: #fef3c7; -fx-border-color: #fbbf24; -fx-border-width: 1;");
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
        
        Button readButton = new Button();
        readButton.setGraphic(new FontIcon("fas-book-open"));
        readButton.setTooltip(new Tooltip("Read"));
        readButton.setPrefWidth(30);
        readButton.setPrefHeight(30);
        readButton.setStyle("-fx-font-size: 12px; -fx-background-color: #d97706; -fx-text-fill: white; -fx-border-radius: 4;");
        readButton.setOnAction(event -> onRead(item));
        
        Button saveButton = new Button();
        saveButton.setGraphic(new FontIcon("fas-bookmark"));
        saveButton.setTooltip(new Tooltip("Save"));
        saveButton.setPrefWidth(30);
        saveButton.setPrefHeight(30);
        saveButton.setStyle("-fx-font-size: 12px; -fx-background-color: #10b981; -fx-text-fill: white; -fx-border-radius: 4;");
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

    private void loadAllDULibraryBooks() {
        statusLabel.setText("Loading Dilla University Library books...");
        
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(10));
        scrollPane.setContent(mainContainer);

        Thread t = new Thread(() -> {
            try {
                List<SavedBook> duBooks = ctx.books().listAdminBooks();
                
                if (duBooks.isEmpty()) {
                    Platform.runLater(() -> statusLabel.setText("Dilla University Library: No admin-uploaded books available"));
                    return;
                }
                
                Map<String, Map<String, List<SavedBook>>> booksByCollegeAndDept = duBooks.stream()
                    .collect(Collectors.groupingBy(
                        book -> book.college() != null ? book.college() : "Uncategorized",
                        Collectors.groupingBy(book -> book.department() != null ? book.department() : "General")
                    ));
                
                Platform.runLater(() -> {
                    statusLabel.setText("Dilla University Library: " + duBooks.size() + " books available");
                    
                    for (Map.Entry<String, Map<String, List<SavedBook>>> collegeEntry : booksByCollegeAndDept.entrySet()) {
                        VBox collegeSection = new VBox(10);
                        Label collegeLabel = new Label(collegeEntry.getKey());
                        collegeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1F7A3A; -fx-padding: 10 0 5 0;");
                        collegeSection.getChildren().add(collegeLabel);
                        
                        for (Map.Entry<String, List<SavedBook>> deptEntry : collegeEntry.getValue().entrySet()) {
                            VBox deptSection = new VBox(10);
                            deptSection.setPadding(new Insets(0, 0, 0, 20));
                            
                            Label deptLabel = new Label(deptEntry.getKey());
                            deptLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #4B5563;");
                            
                            TilePane bookGrid = new TilePane();
                            bookGrid.setHgap(20);
                            bookGrid.setVgap(20);
                            bookGrid.setPrefColumns(4);
                            
                            for (SavedBook book : deptEntry.getValue()) {
                                BookSearchItem bookItem = new BookSearchItem(
                                    book.openLibraryKey(), book.title(), book.authors(),
                                    book.coverId(), book.firstPublishYear(), book.college(), book.department()
                                );
                                bookGrid.getChildren().add(createBookCard(bookItem));
                            }
                            
                            deptSection.getChildren().addAll(deptLabel, bookGrid);
                            collegeSection.getChildren().add(deptSection);
                        }
                        
                        mainContainer.getChildren().add(collegeSection);
                    }
                });
                
            } catch (Exception ex) {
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
        
        resultsGrid = new TilePane();
        resultsGrid.setHgap(20);
        resultsGrid.setVgap(20);
        scrollPane.setContent(resultsGrid);

        Thread t = new Thread(() -> {
            try {
                // Only search admin books (DU Library)
                List<SavedBook> allAdminBooks = ctx.books().listAdminBooks();
                String query = q.toLowerCase();
                
                List<BookSearchItem> results = allAdminBooks.stream()
                    .filter(b -> (b.title() != null && b.title().toLowerCase().contains(query)) || 
                                 (b.authors() != null && b.authors().toLowerCase().contains(query)))
                    .map(b -> new BookSearchItem(b.openLibraryKey(), b.title(), b.authors(), b.coverId(), b.firstPublishYear(), b.college(), b.department()))
                    .collect(Collectors.toList());
                
                Platform.runLater(() -> {
                    if (results.isEmpty()) {
                        statusLabel.setText("No results found for '" + q + "'");
                    } else {
                        statusLabel.setText("Found " + results.size() + " books matching '" + q + "'");
                        for (BookSearchItem item : results) {
                            resultsGrid.getChildren().add(createBookCard(item));
                        }
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Search error: " + ex.getMessage()));
            }
        }, "DULibrarySearch");
        t.setDaemon(true);
        t.start();
    }

    private void onSearch() {
        performLiveSearch();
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

    private void onRefresh() {
        searchField.clear();
        loadAllDULibraryBooks();
    }
}
