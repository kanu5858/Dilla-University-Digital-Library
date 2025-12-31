package et.edu.dilla.dulib.validation;

import java.util.regex.Pattern;

public final class EmailValidator {
    
    // Pattern for emails like: bilal.m@du.edu.et
    // Allows: firstname.lastname@du.edu.et format with at least one dot in the name part
    private static final Pattern DU_EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z]+(?:\\.[a-zA-Z]+)+@du\\.edu\\.et$"
    );
    
    private EmailValidator() {
        // Utility class - prevent instantiation
    }
    
    /**
     * Validates if the email follows the Dilla University format: name.lastname@du.edu.et
     * The email MUST contain at least one dot in the name part before the @ symbol.
     * Examples of valid emails:
     * - bilal.m@du.edu.et
     * - john.doe@du.edu.et
     * - mary.jane.smith@du.edu.et
     * - test.user@du.edu.et
     * 
     * Examples of invalid emails:
     * - bilal@du.edu.et (missing dot in name part)
     * - bilal.m@gmail.com (wrong domain)
     * - bilal.m@du.edu.com (wrong domain extension)
     * 
     * @param email the email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidDuEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String trimmedEmail = email.trim().toLowerCase();
        return DU_EMAIL_PATTERN.matcher(trimmedEmail).matches();
    }
    
    /**
     * Gets a descriptive error message for invalid emails
     * @param email the email that failed validation
     * @return error message describing the expected format
     */
    public static String getErrorMessage(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email is required";
        }
        
        return "Incorrect email";
    }
    
    // Test method to verify validation works correctly
    public static void main(String[] args) {
        System.out.println("Testing DU Email Validation:");
        System.out.println();
        
        // Test valid emails
        String[] validEmails = {
            "bilal.m@du.edu.et",
            "john.doe@du.edu.et", 
            "mary.jane.smith@du.edu.et",
            "BILAL.M@DU.EDU.ET",
            "test.user@du.edu.et"
        };
        
        System.out.println("Valid emails:");
        for (String email : validEmails) {
            boolean isValid = isValidDuEmail(email);
            System.out.println(email + " -> " + (isValid ? "✓ VALID" : "✗ INVALID"));
        }
        
        System.out.println();
        
        // Test invalid emails
        String[] invalidEmails = {
            "bilal.m@gmail.com",
            "bilal@du.edu.et",
            "bilal.m@du.edu.com", 
            "@du.edu.et",
            "bilal.m@",
            "bilal.mdu.edu.et",
            "bilal.m@du.edu.et.extra",
            "",
            null
        };
        
        System.out.println("Invalid emails:");
        for (String email : invalidEmails) {
            boolean isValid = isValidDuEmail(email);
            String displayEmail = email == null ? "null" : email.isEmpty() ? "(empty)" : email;
            System.out.println(displayEmail + " -> " + (isValid ? "✗ VALID (ERROR)" : "✓ INVALID"));
        }
        
        System.out.println();
        System.out.println("Error message test:");
        System.out.println(getErrorMessage("invalid@email.com"));
        System.out.println(getErrorMessage(""));
    }
}
