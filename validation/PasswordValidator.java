package et.edu.dilla.dulib.validation;

import java.util.regex.Pattern;

public final class PasswordValidator {
    
    // Password requirements:
    // - At least 8 characters
    // - At least one uppercase letter
    // - At least one lowercase letter
    // - At least one number
    // - At least one special character
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );
    
    private PasswordValidator() {
        // Utility class - prevent instantiation
    }
    
    /**
     * Validates if the password meets security requirements:
     * - Minimum 8 characters
     * - At least one uppercase letter
     * - At least one lowercase letter
     * - At least one number
     * - At least one special character (@$!%*?&)
     * 
     * @param password the password to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        
        return PASSWORD_PATTERN.matcher(password).matches();
    }
    
    /**
     * Gets a descriptive error message for invalid passwords
     * @param password the password that failed validation
     * @return error message describing the requirements
     */
    public static String getErrorMessage(String password) {
        if (password == null || password.trim().isEmpty()) {
            return "Password is required";
        }
        
        if (password.length() < 8) {
            return "Password must be at least 8 characters";
        }
        
        return "Password must contain uppercase, lowercase, number, and special character";
    }
    
    /**
     * Checks specific password requirements for detailed feedback
     * @param password the password to check
     * @return array of booleans: [hasLength, hasUppercase, hasLowercase, hasNumber, hasSpecial]
     */
    public static boolean[] checkRequirements(String password) {
        if (password == null) {
            return new boolean[]{false, false, false, false, false};
        }
        
        boolean hasLength = password.length() >= 8;
        boolean hasUppercase = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLowercase = password.chars().anyMatch(Character::isLowerCase);
        boolean hasNumber = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(c -> "@$!%*?&".indexOf(c) >= 0);
        
        return new boolean[]{hasLength, hasUppercase, hasLowercase, hasNumber, hasSpecial};
    }
    
    // Test method to verify validation works correctly
    public static void main(String[] args) {
        System.out.println("Testing Password Validation:");
        System.out.println();
        
        // Test valid passwords
        String[] validPasswords = {
            "Password123!",
            "MyPass@123",
            "Test123$",
            "SecurePass1*",
            "Admin@2024"
        };
        
        System.out.println("Valid passwords:");
        for (String password : validPasswords) {
            boolean isValid = isValidPassword(password);
            System.out.println(password + " -> " + (isValid ? "✓ VALID" : "✗ INVALID"));
        }
        
        System.out.println();
        
        // Test invalid passwords
        String[] invalidPasswords = {
            "password", // no uppercase, number, special
            "PASSWORD", // no lowercase, number, special
            "12345678", // no letters, special
            "Pass123", // too short
            "Password123", // no special character
            "Password!", // no number
            "password123!", // no uppercase
            "PASSWORD123!", // no lowercase
            "",
            null
        };
        
        System.out.println("Invalid passwords:");
        for (String password : invalidPasswords) {
            boolean isValid = isValidPassword(password);
            String displayPassword = password == null ? "null" : password.isEmpty() ? "(empty)" : password;
            System.out.println(displayPassword + " -> " + (isValid ? "✗ VALID (ERROR)" : "✓ INVALID"));
            if (!isValid) {
                System.out.println("  Error: " + getErrorMessage(password));
            }
        }
        
        System.out.println();
        System.out.println("Detailed requirements check for 'Pass123!':");
        boolean[] reqs = checkRequirements("Pass123!");
        System.out.println("Length (8+): " + reqs[0]);
        System.out.println("Uppercase: " + reqs[1]);
        System.out.println("Lowercase: " + reqs[2]);
        System.out.println("Number: " + reqs[3]);
        System.out.println("Special: " + reqs[4]);
    }
}
