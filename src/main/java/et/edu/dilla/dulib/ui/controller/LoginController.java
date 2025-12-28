package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.kordamp.ikonli.javafx.FontIcon;

public final class LoginController {

    private final AppContext ctx;
    private final SceneRouter router;
    private final String defaultEmail;

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Button createAccountButton;

    public LoginController(AppContext ctx, SceneRouter router, String defaultEmail) {
        this.ctx = ctx;
        this.router = router;
        this.defaultEmail = defaultEmail;
    }

    @FXML
    private void initialize() {
        emailField.setText(defaultEmail);
        errorLabel.setText("");

        loginButton.setGraphic(new FontIcon("fas-sign-in-alt"));
        loginButton.setOnAction(e -> onLogin());
        
        createAccountButton.setGraphic(new FontIcon("fas-user-plus"));
        createAccountButton.setOnAction(e -> router.showRegister());

        passwordField.setOnAction(e -> onLogin());
    }

    private void onLogin() {
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String pass = passwordField.getText() == null ? "" : passwordField.getText();

        System.out.println("DEBUG: Login attempt - Email: '" + email + "', Password length: " + pass.length());

        if (email.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Please enter email and password");
            return;
        }

        try {
            System.out.println("DEBUG: Attempting authentication...");
            User user = ctx.auth().login(email, pass);
            System.out.println("DEBUG: Authentication successful for user: " + user.email());
            ctx.setCurrentUser(user);
            router.showDashboard();
        } catch (Exception ex) {
            System.out.println("DEBUG: Authentication failed: " + ex.getMessage());
            errorLabel.setText(ex.getMessage());
        }
    }
}
