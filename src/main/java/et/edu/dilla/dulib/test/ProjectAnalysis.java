package et.edu.dilla.dulib.test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProjectAnalysis {
    
    public static void main(String[] args) {
        System.out.println("=== Dilla University Digital Library - Project Analysis ===");
        System.out.println();
        
        analyzeHashingAlgorithm();
        countProjectMethods();
        analyzeProjectStructure();
    }
    
    private static void analyzeHashingAlgorithm() {
        System.out.println("🔐 Hashing Algorithm Analysis:");
        System.out.println();
        
        System.out.println("Algorithm Used: BCrypt");
        System.out.println("Library: org.mindrot.jbcrypt.BCrypt");
        System.out.println();
        
        System.out.println("📋 BCrypt Features:");
        System.out.println("- Adaptive hashing function");
        System.out.println("- Salt-based password hashing");
        System.out.println("- Configurable work factor (default: 10)");
        System.out.println("- Built-in salt generation");
        System.out.println("- Resistance to rainbow table attacks");
        System.out.println("- Slow hashing (prevents brute force)");
        System.out.println();
        
        System.out.println("🔧 BCrypt Methods Used:");
        System.out.println("1. BCrypt.hashpw(password, salt)");
        System.out.println("   - Hashes password with salt");
        System.out.println("   - Used in: AuthService.register(), SchemaInitializer.createDefaultAdminUser()");
        System.out.println();
        System.out.println("2. BCrypt.gensalt()");
        System.out.println("   - Generates random salt");
        System.out.println("   - Automatically includes work factor");
        System.out.println("   - Used with hashpw() for secure hashing");
        System.out.println();
        System.out.println("3. BCrypt.checkpw(password, hash)");
        System.out.println("   - Verifies password against hash");
        System.out.println("   - Used in: AuthService.login()");
        System.out.println("   - Extracts salt from hash automatically");
        System.out.println();
        
        System.out.println("🛡️ Security Benefits:");
        System.out.println("- Salt prevents rainbow table attacks");
        System.out.println("- Slow hashing prevents brute force");
        System.out.println("- Adaptive work factor can increase over time");
        System.out.println("- Industry standard for password hashing");
        System.out.println("- No need for separate salt storage");
        System.out.println();
        
        System.out.println("📊 Implementation Locations:");
        System.out.println("- AuthService.java: User registration and login");
        System.out.println("- SchemaInitializer.java: Default admin user creation");
        System.out.println("- Password stored as: $2a$10$... format");
        System.out.println();
    }
    
    private static void countProjectMethods() {
        System.out.println("📊 Project Method Count:");
        System.out.println();
        
        String projectPath = "src/main/java";
        List<String> javaFiles = findJavaFiles(projectPath);
        
        int totalMethods = 0;
        int totalClasses = 0;
        int totalLines = 0;
        
        for (String filePath : javaFiles) {
            try {
                String content = Files.readString(Paths.get(filePath));
                int methodCount = countMethods(content);
                int lineCount = content.split("\n").length;
                boolean hasClass = content.contains("class ") || content.contains("interface ") || content.contains("enum ");
                
                totalMethods += methodCount;
                totalLines += lineCount;
                if (hasClass) totalClasses++;
                
                if (methodCount > 0) {
                    String fileName = new File(filePath).getName();
                    System.out.println(fileName + ": " + methodCount + " methods");
                }
            } catch (IOException e) {
                System.err.println("Error reading file: " + filePath);
            }
        }
        
        System.out.println();
        System.out.println("📈 Project Statistics:");
        System.out.println("Total Java Files: " + javaFiles.size());
        System.out.println("Total Classes/Interfaces: " + totalClasses);
        System.out.println("Total Methods: " + totalMethods);
        System.out.println("Total Lines of Code: " + totalLines);
        System.out.println("Average Methods per Class: " + (totalClasses > 0 ? String.format("%.1f", (double) totalMethods / totalClasses) : "0"));
        System.out.println();
    }
    
    private static void analyzeProjectStructure() {
        System.out.println("🏗️ Project Structure Analysis:");
        System.out.println();
        
        System.out.println("📁 Package Structure:");
        System.out.println("et.edu.dilla.dulib");
        System.out.println("├── config/          - Configuration management");
        System.out.println("├── db/              - Database layer");
        System.out.println("├── model/           - Data models");
        System.out.println("├── repo/            - Repository layer");
        System.out.println("├── service/         - Business logic layer");
        System.out.println("├── ui/              - User interface layer");
        System.out.println("│   └── controller/  - UI controllers");
        System.out.println("├── validation/      - Input validation");
        System.out.println("└── test/            - Test classes");
        System.out.println();
        
        System.out.println("🔧 Key Components:");
        System.out.println("1. Authentication System");
        System.out.println("   - AuthService (registration, login)");
        System.out.println("   - BCrypt password hashing");
        System.out.println("   - Email/Password validation");
        System.out.println();
        
        System.out.println("2. Book Search System");
        System.out.println("   - Multiple API integrations (Open Library, Google Books, etc.)");
        System.out.println("   - Aggregated search service");
        System.out.println("   - Performance optimized");
        System.out.println();
        
        System.out.println("3. User Management");
        System.out.println("   - Role-based access control");
        System.out.println("   - Admin user management");
        System.out.println("   - User repository");
        System.out.println();
        
        System.out.println("4. Database Layer");
        System.out.println("   - PostgreSQL with HikariCP");
        System.out.println("   - Schema initialization");
        System.out.println("   - Repository pattern");
        System.out.println();
        
        System.out.println("5. UI Layer");
        System.out.println("   - JavaFX with FXML");
        System.out.println("   - MVC pattern");
        System.out.println("   - Modern UI design");
        System.out.println();
        
        System.out.println("📚 External APIs Integrated:");
        System.out.println("- Open Library API");
        System.out.println("- Google Books API");
        System.out.println("- Gutendex API");
        System.out.println("- Internet Archive API");
        System.out.println("- OpenRouter API (AI)");
        System.out.println("- Gemini API (AI)");
        System.out.println();
        
        System.out.println("🛡️ Security Features:");
        System.out.println("- BCrypt password hashing");
        System.out.println("- Input validation (Email, Password)");
        System.out.println("- SQL injection prevention");
        System.out.println("- Role-based access control");
        System.out.println("- Admin privilege management");
        System.out.println();
    }
    
    private static List<String> findJavaFiles(String directory) {
        List<String> javaFiles = new ArrayList<>();
        File dir = new File(directory);
        
        if (dir.exists() && dir.isDirectory()) {
            findJavaFilesRecursive(dir, javaFiles);
        }
        
        return javaFiles;
    }
    
    private static void findJavaFilesRecursive(File dir, List<String> javaFiles) {
        File[] files = dir.listFiles();
        if (files == null) return;
        
        for (File file : files) {
            if (file.isDirectory()) {
                findJavaFilesRecursive(file, javaFiles);
            } else if (file.getName().endsWith(".java")) {
                javaFiles.add(file.getAbsolutePath());
            }
        }
    }
    
    private static int countMethods(String content) {
        // Count method declarations (public, private, protected)
        Pattern methodPattern = Pattern.compile(
            "\\s*(public|private|protected)\\s+(static\\s+)?(final\\s+)?(\\w+|\\w+<.*>)\\s+\\w+\\s*\\("
        );
        
        Matcher matcher = methodPattern.matcher(content);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        
        return count;
    }
}
