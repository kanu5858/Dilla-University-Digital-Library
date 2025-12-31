package et.edu.dilla.dulib.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public record AppConfig(
        String dbUrl,
        String dbUser,
        String dbPassword,
        String openLibraryBaseUrl,
        String openLibraryCoversBaseUrl,
        String openRouterApiKey
) {

    public static AppConfig load() {
        Properties props = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        String dbUrl = props.getProperty("db.url", "jdbc:postgresql://localhost:5432/dulib");
        String dbUser = props.getProperty("db.user", "postgres");
        String dbPassword = props.getProperty("db.password", "your_database_password");

        String openLibraryBaseUrl = props.getProperty("api.openlibrary.baseUrl", "https://openlibrary.org");
        String openLibraryCoversBaseUrl = props.getProperty("api.openlibrary.coversBaseUrl", "https://covers.openlibrary.org");
        
        String openRouterApiKey = props.getProperty("api.openrouter.key", "your_openrouter_api_key");
        return new AppConfig(dbUrl, dbUser, dbPassword, openLibraryBaseUrl, openLibraryCoversBaseUrl, openRouterApiKey);
    }
}
