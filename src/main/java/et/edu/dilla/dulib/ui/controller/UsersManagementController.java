package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.ArrayList;

public final class UsersManagementController {

    private final AppContext ctx;
    private final SceneRouter router;

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Long> idColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, Boolean> adminColumn;
    @FXML private Button backButton;
    @FXML private Button refreshButton;
    @FXML private Button toggleAdminButton;
    @FXML private Label statusLabel;
    @FXML private TextField searchField;

    public UsersManagementController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML
    private void initialize() {
        setupTable();
        loadUsers();
        
        backButton.setOnAction(e -> router.showAdminDashboard());
        refreshButton.setOnAction(e -> loadUsers());
        toggleAdminButton.setOnAction(e -> toggleAdminStatus());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterUsers(newVal));
    }

    private void setupTable() {
        System.out.println("DEBUG: Setting up user table");
        
        // Use custom cell value factories for Java records
        idColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().id()));
        emailColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().email()));
        adminColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleBooleanProperty(data.getValue().isAdmin()));
        
        // Make admin column editable with checkbox
        adminColumn.setCellFactory(CheckBoxTableCell.forTableColumn(adminColumn));
        
        // Allow selection
        usersTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        
        // Enable table editing
        usersTable.setEditable(true);
        
        System.out.println("DEBUG: Table setup complete");
    }

    private void loadUsers() {
        try {
            System.out.println("DEBUG: Starting to load users");
            statusLabel.setText("Loading users...");
            
            // Create demo users for now (since we don't have a listAllUsers method)
            ObservableList<User> users = FXCollections.observableArrayList();
            
            // Add current user
            User currentUser = ctx.currentUser();
            if (currentUser != null) {
                System.out.println("DEBUG: Adding current user: " + currentUser.email());
                users.add(currentUser);
            }
            
            // Add some demo users for testing
            System.out.println("DEBUG: Adding demo users");
            users.add(new User(2L, "student@du.edu.et", false));
            users.add(new User(3L, "teacher@du.edu.et", true));
            users.add(new User(4L, "guest@du.edu.et", false));
            
            System.out.println("DEBUG: Total users to display: " + users.size());
            usersTable.setItems(users);
            statusLabel.setText("Loaded " + users.size() + " users");
            
            System.out.println("DEBUG: Users loaded successfully");
            
        } catch (Exception e) {
            System.err.println("DEBUG: Error loading users: " + e.getMessage());
            e.printStackTrace();
            statusLabel.setText("Error loading users: " + e.getMessage());
        }
    }
    
    private void filterUsers(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadUsers();
            return;
        }
        
        ObservableList<User> filteredUsers = FXCollections.observableArrayList();
        for (User user : usersTable.getItems()) {
            if (user.email().toLowerCase().contains(searchText.toLowerCase())) {
                filteredUsers.add(user);
            }
        }
        usersTable.setItems(filteredUsers);
        statusLabel.setText("Found " + filteredUsers.size() + " users matching '" + searchText + "'");
    }
    
    private void toggleAdminStatus() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            statusLabel.setText("Please select a user first");
            return;
        }
        
        if (selectedUser.id() == ctx.currentUser().id()) {
            statusLabel.setText("Cannot modify your own admin status");
            return;
        }
        
        // Toggle admin status (demo - in real app would update database)
        boolean newAdminStatus = !selectedUser.isAdmin();
        statusLabel.setText("Toggled admin status for " + selectedUser.email() + " to " + newAdminStatus);
        
        // Refresh the table
        loadUsers();
    }
}
