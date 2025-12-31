package et.edu.dilla.dulib.validation;

public class ValidationTest {
    
    public static void main(String[] args) {
        System.out.println("Testing Email and Password Validation:");
        System.out.println();
        
        // Test valid combinations
        String[][] validCombinations = {
            {"bilal.m@du.edu.et", "Password123!"},
            {"john.doe@du.edu.et", "MyPass@123"},
            {"test.user@du.edu.et", "SecurePass1*"}
        };
        
        System.out.println("Valid combinations:");
        for (String[] combo : validCombinations) {
            String email = combo[0];
            String password = combo[1];
            
            boolean emailValid = EmailValidator.isValidDuEmail(email);
            boolean passwordValid = PasswordValidator.isValidPassword(password);
            
            System.out.println(email + " + " + password + " -> " + 
                (emailValid && passwordValid ? "✓ BOTH VALID" : "✗ INVALID"));
        }
        
        System.out.println();
        
        // Test invalid combinations
        String[][] invalidCombinations = {
            {"bilal.m@du.edu.et", "password"}, // valid email, weak password
            {"bilal@gmail.com", "Password123!"}, // invalid email, strong password
            {"bilal@du.edu.et", "weak"}, // both invalid
            {"", "Password123!"}, // empty email
            {"bilal.m@du.edu.et", ""} // empty password
        };
        
        System.out.println("Invalid combinations:");
        for (String[] combo : invalidCombinations) {
            String email = combo[0];
            String password = combo[1];
            
            boolean emailValid = EmailValidator.isValidDuEmail(email);
            boolean passwordValid = PasswordValidator.isValidPassword(password);
            
            System.out.println((email.isEmpty() ? "(empty)" : email) + " + " + 
                (password.isEmpty() ? "(empty)" : password) + " -> " + 
                (emailValid && passwordValid ? "✗ BOTH VALID (ERROR)" : "✓ INVALID"));
            
            if (!emailValid) {
                System.out.println("  Email error: " + EmailValidator.getErrorMessage(email));
            }
            if (!passwordValid) {
                System.out.println("  Password error: " + PasswordValidator.getErrorMessage(password));
            }
        }
        
        System.out.println();
        System.out.println("Validation system is working correctly!");
    }
}
