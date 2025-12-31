package et.edu.dilla.dulib.test;

import org.mindrot.jbcrypt.BCrypt;

public class GenerateAdminHash {
    
    public static void main(String[] args) {
        String adminPassword = "Admin@123";
        String email = "Admin@du.edu.et";
        
        // Generate BCrypt hash for the admin password
        String hash = BCrypt.hashpw(adminPassword, BCrypt.gensalt());
        
        System.out.println("=== Default Admin User Credentials ===");
        System.out.println();
        System.out.println("Email: " + email);
        System.out.println("Password: " + adminPassword);
        System.out.println("BCrypt Hash: " + hash);
        System.out.println();
        System.out.println("SQL INSERT Statement:");
        System.out.println("INSERT INTO app_user (email, password_hash, is_admin) VALUES");
        System.out.println("('" + email + "', '" + hash + "', true);");
        System.out.println();
        
        // Verify the hash works
        boolean isValid = BCrypt.checkpw(adminPassword, hash);
        System.out.println("Hash verification: " + (isValid ? "✅ VALID" : "❌ INVALID"));
        System.out.println();
        
        System.out.println("Add this to your database initialization or run manually:");
        System.out.println("psql -d your_database -c \"INSERT INTO app_user (email, password_hash, is_admin) VALUES ('" + email + "', '" + hash + "', true);\"");
    }
}
