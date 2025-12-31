package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import et.edu.dilla.dulib.validation.EmailValidator;
import et.edu.dilla.dulib.validation.PasswordValidator;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public final class RegisterController {

    private final AppContext ctx;
    private final SceneRouter router;
    private final String defaultEmail;

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;
    @FXML private Button backToLoginButton;

    public RegisterController(AppContext ctx, SceneRouter router, String defaultEmail) {
        this.ctx = ctx;
        this.router = router;
        this.defaultEmail = defaultEmail;
    }

    @FXML
    private void initialize() {
        emailField.setText(defaultEmail);
        errorLabel.setText("");
        registerButton.setOnAction(e -> onRegister());
        backToLoginButton.setOnAction(e -> router.showLogin());
    }

    private void onRegister() {
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String pass = passwordField.getText() == null ? "" : passwordField.getText();
        String confirm = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();

        System.out.println("DEBUG: Register attempt - Email: '" + email + "', Password length: " + pass.length());

        if (email.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Please enter email and password");
            return;
        }
        
        // Validate email format
        if (!EmailValidator.isValidDuEmail(email)) {
            errorLabel.setText(EmailValidator.getErrorMessage(email));
            return;
        }
        
        // Validate password strength
        if (!PasswordValidator.isValidPassword(pass)) {
            errorLabel.setText(PasswordValidator.getErrorMessage(pass));
            return;
        }
        
        if (!pass.equals(confirm)) {
            errorLabel.setText("Passwords do not match");
            return;
        }

        try {
            System.out.println("DEBUG: Attempting registration...");
            User user = ctx.auth().register(email, pass);
            System.out.println("DEBUG: Registration successful for user: " + user.email());
            ctx.setCurrentUser(user);
            router.showDashboard();
        } catch (Exception ex) {
            System.out.println("DEBUG: Registration failed: " + ex.getMessage());
            errorLabel.setText(ex.getMessage());
        }
    }
}
