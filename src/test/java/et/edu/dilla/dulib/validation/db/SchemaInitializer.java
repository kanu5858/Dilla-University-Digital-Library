package et.edu.dilla.dulib.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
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
            for (String st : statements) {
                String s = st.trim();
                if (s.isEmpty()) {
                    continue;
                }
                try (Statement stmt = c.createStatement()) {
                    stmt.execute(s);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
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
