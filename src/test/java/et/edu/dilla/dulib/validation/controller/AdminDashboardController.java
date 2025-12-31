package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.CollegeDepartment;
import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.Optional;

public final class AdminDashboardController {

    private final AppContext ctx;
    private final SceneRouter router;

    public AdminDashboardController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML private Button uploadButton;
    @FXML private Button usersButton;
    @FXML private Button manageBooksButton;
    @FXML private Button manageCollegesButton;
    @FXML private Button backButton;
    @FXML private Label statusLabel;

    @FXML
    private void initialize() {
        // Check user role and hide admin-only features for non-admins
        User currentUser = ctx.currentUser();
        boolean isAdmin = currentUser != null && currentUser.isAdmin();
        
        // Safety check - if user is not admin, redirect to regular dashboard
        if (!isAdmin) {
            statusLabel.setText("Access denied. Admin privileges required.");
            // Redirect back to regular dashboard after a short delay
            javafx.application.Platform.runLater(() -> {
                try {
                    Thread.sleep(2000); // Wait 2 seconds to show message
                    router.showDashboard();
                } catch (InterruptedException e) {
                    router.showDashboard();
                }
            });
            return;
        }
        
        // User is admin, show all admin features
        uploadButton.setVisible(true);
        uploadButton.setManaged(true);
        usersButton.setVisible(true);
        usersButton.setManaged(true);
        manageBooksButton.setVisible(true);
        manageBooksButton.setManaged(true);
        manageCollegesButton.setVisible(true);
        manageCollegesButton.setManaged(true);
        
        uploadButton.setOnAction(e -> router.showAdminUpload());
        usersButton.setOnAction(e -> router.showUsersManagement());
        manageBooksButton.setOnAction(e -> router.showManageBooks());
        manageCollegesButton.setOnAction(e -> showManageCollegesDialog());
        backButton.setOnAction(e -> router.showDashboard());
        backButton.setTooltip(new Tooltip("Back to Dashboard"));
    }

    private void showManageCollegesDialog() {
        Dialog<Pair<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Manage Colleges & Departments");
        dialog.setHeaderText("Add a new College or Department");

        ButtonType addCollegeButtonType = new ButtonType("Add College", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        ButtonType addDeptButtonType = new ButtonType("Add Department", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addCollegeButtonType, addDeptButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField collegeName = new TextField();
        collegeName.setPromptText("College Name");
        
        ComboBox<String> collegeSelect = new ComboBox<>();
        collegeSelect.setPromptText("Select College (for Dept)");
        for (CollegeDepartment cd : CollegeDepartment.DILLA_UNIVERSITY_COLLEGES) {
            collegeSelect.getItems().add(cd.college());
        }
        
        TextField deptName = new TextField();
        deptName.setPromptText("Department Name");

        grid.add(new Label("New College Name:"), 0, 0);
        grid.add(collegeName, 1, 0);
        grid.add(new Label("OR Add Department to:"), 0, 1);
        grid.add(collegeSelect, 1, 1);
        grid.add(new Label("New Department Name:"), 0, 2);
        grid.add(deptName, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addCollegeButtonType) {
                return new Pair<>("COLLEGE", collegeName.getText());
            } else if (dialogButton == addDeptButtonType) {
                return new Pair<>("DEPT", collegeSelect.getValue() + ":::" + deptName.getText());
            }
            return null;
        });

        Optional<Pair<String, String>> result = dialog.showAndWait();

        result.ifPresent(pair -> {
            if ("COLLEGE".equals(pair.getKey())) {
                String newCollege = pair.getValue();
                if (newCollege != null && !newCollege.trim().isEmpty()) {
                    CollegeDepartment.DILLA_UNIVERSITY_COLLEGES.add(new CollegeDepartment(newCollege, new ArrayList<>()));
                    statusLabel.setText("Added college: " + newCollege);
                } else {
                    statusLabel.setText("Invalid college name");
                }
            } else if ("DEPT".equals(pair.getKey())) {
                String[] parts = pair.getValue().split(":::");
                if (parts.length == 2) {
                    String targetCollege = parts[0];
                    String newDept = parts[1];
                    
                    if (targetCollege != null && newDept != null && !newDept.trim().isEmpty()) {
                        for (CollegeDepartment cd : CollegeDepartment.DILLA_UNIVERSITY_COLLEGES) {
                            if (cd.college().equals(targetCollege)) {
                                cd.departments().add(newDept);
                                statusLabel.setText("Added " + newDept + " to " + targetCollege);
                                break;
                            }
                        }
                    } else {
                        statusLabel.setText("Invalid department details");
                    }
                }
            }
        });
    }
}
