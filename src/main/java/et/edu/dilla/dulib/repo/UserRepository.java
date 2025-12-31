package et.edu.dilla.dulib.repo;

import et.edu.dilla.dulib.db.Database;
import et.edu.dilla.dulib.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class UserRepository {

    private final Database database;

    public UserRepository(Database database) {
        this.database = database;
    }

    public Optional<UserRow> findByEmail(String email) {
        String sql = "SELECT id, email, password_hash, is_admin FROM app_user WHERE email = ?";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new UserRow(
                    rs.getLong("id"),
                    rs.getString("email"),
                    rs.getString("password_hash"),
                    rs.getBoolean("is_admin")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public User create(String email, String passwordHash) {
        String sql = "INSERT INTO app_user(email, password_hash) VALUES (?, ?)";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new IllegalStateException("No generated key");
                }
                long id = keys.getLong(1);
                return new User(id, email, false);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<User> listAll() {
        String sql = "SELECT id, email, is_admin FROM app_user ORDER BY email";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(new User(
                    rs.getLong("id"),
                    rs.getString("email"),
                    rs.getBoolean("is_admin")
                ));
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateAdminStatus(long userId, boolean isAdmin) {
        String sql = "UPDATE app_user SET is_admin = ? WHERE id = ?";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, isAdmin);
            ps.setLong(2, userId);
            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated == 0) {
                throw new IllegalStateException("No user found with id: " + userId);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public record UserRow(long id, String email, String passwordHash, boolean isAdmin) {
        public User toUser() {
            return new User(id, email, isAdmin);
        }
    }
}
