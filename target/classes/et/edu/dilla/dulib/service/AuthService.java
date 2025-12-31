package et.edu.dilla.dulib.service;

import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.repo.UserRepository;
import et.edu.dilla.dulib.validation.EmailValidator;
import et.edu.dilla.dulib.validation.PasswordValidator;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public final class AuthService {

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public User register(String email, String password) {
        // Validate email format
        if (!EmailValidator.isValidDuEmail(email)) {
            throw new IllegalArgumentException(EmailValidator.getErrorMessage(email));
        }
        
        // Validate password strength
        if (!PasswordValidator.isValidPassword(password)) {
            throw new IllegalArgumentException(PasswordValidator.getErrorMessage(password));
        }
        
        Optional<UserRepository.UserRow> existing = users.findByEmail(email);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        return users.create(email, hash);
    }

    public User login(String email, String password) {
        UserRepository.UserRow row = users.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!BCrypt.checkpw(password, row.passwordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return row.toUser();
    }
}
