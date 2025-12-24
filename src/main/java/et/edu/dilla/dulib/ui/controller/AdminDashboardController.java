package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public final class AdminDashboardController {

    private final AppContext ctx;
    private final SceneRouter router;

    public AdminDashboardController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML private Button uploadButton;
    @FXML private Button usersButton;
    @FXML private Button backButton;
    @FXML private Label statusLabel;

    @FXML
    private void initialize() {
        uploadButton.setOnAction(e -> router.showAdminUpload());
        usersButton.setOnAction(e -> statusLabel.setText("Manage users coming soon"));
        backButton.setOnAction(e -> router.showDashboard());
    }
}
