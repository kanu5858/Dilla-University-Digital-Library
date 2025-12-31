package et.edu.dilla.dulib.db;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class SchemaInitializer {

    private final Database database;

    public SchemaInitializer(Database database) {
        this.database = database;
    }

    public void init() {
        String sql = readResource("/db/schema.sql");
        String[] statements = sql.split(";");

        try (Connection c = database.getConnection()) {
            // Execute schema creation
            for (String st : statements) {
                String s = st.trim();
                if (s.isEmpty()) {
                    continue;
                }
                try (Statement stmt = c.createStatement()) {
                    stmt.execute(s);
                }
            }
            
            // Create default admin user if it doesn't exist
            createDefaultAdminUser(c);
            
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    
    private void createDefaultAdminUser(Connection c) throws SQLException {
        // Check if admin user already exists
        String checkSql = "SELECT id FROM app_user WHERE email = 'Admin@du.edu.et'";
        try (PreparedStatement checkPs = c.prepareStatement(checkSql);
             ResultSet rs = checkPs.executeQuery()) {
            
            if (!rs.next()) {
                // Admin user doesn't exist, create it
                String adminEmail = "Admin@du.edu.et";
                String adminPassword = "Admin@123";
                String passwordHash = BCrypt.hashpw(adminPassword, BCrypt.gensalt());
                
                String insertSql = "INSERT INTO app_user (email, password_hash, is_admin) VALUES (?, ?, true)";
                try (PreparedStatement insertPs = c.prepareStatement(insertSql)) {
                    insertPs.setString(1, adminEmail);
                    insertPs.setString(2, passwordHash);
                    insertPs.executeUpdate();
                    
                    System.out.println("Default admin user created:");
                    System.out.println("Email: " + adminEmail);
                    System.out.println("Password: " + adminPassword);
                }
            }
        }
    }

    private static String readResource(String path) {
        try (InputStream in = SchemaInitializer.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
