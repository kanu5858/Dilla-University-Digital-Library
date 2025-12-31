# Dilla University Digital Library

Dilla University Digital is a Java desktop application (JavaFX) for managing and searching library books used in the Dilla University project.

## Prerequisites
- Java 11 or newer
- Maven 3.6+

## Build
Run from the project root:

```bash
mvn clean package
```

## Run
If the project produces an executable jar, run:

```bash
java -jar target/*.jar
```

If the project uses the Maven JavaFX plugin in this repo, you can run:

```bash
mvn javafx:run
```

## Configuration
- Application configuration: `src/main/resources/application.properties`
- Database schema and migrations: `src/main/resources/db/schema.sql` and `src/main/resources/db/migration/`
- Initial SQL for creating admin user: `create-admin.sql`

## Project layout (important paths)
- Source: `src/main/java`
- FXML views: `src/main/resources/fxml`
- Static resources: `src/main/resources/css`, `src/main/resources/images`
- Sample data: `data/books/`

## Tests
Run unit tests with:

```bash
mvn test
```

## Notes
- Update `application.properties` before first run if you need custom DB settings.
- `.gitignore` already added to exclude `target/`, IDE files, and OS artifacts.

## Database (PostgreSQL) setup
The application uses PostgreSQL (JDBC driver present in `pom.xml`) with HikariCP for connection pooling.

Basic steps to prepare the database:

1. Install PostgreSQL and start the server.
2. Create a database and user (example):

```bash
psql -U postgres
CREATE USER dulib_user WITH PASSWORD 'your_password';
CREATE DATABASE dulib OWNER dulib_user;
\q
```

3. Update `src/main/resources/application.properties` with your JDBC URL, user, and password. Example:

```
db.url=jdbc:postgresql://localhost:5432/dulib
db.user=dulib_user
db.password=your_password
```

4. The application runs `SchemaInitializer` at startup (see `App.java`) which applies `src/main/resources/db/schema.sql` and migration scripts in `src/main/resources/db/migration/` automatically. To run schema manually:

```bash
psql -U dulib_user -d dulib -f src/main/resources/db/schema.sql
psql -U dulib_user -d dulib -f src/main/resources/db/migration/001_add_source_columns.sql
```

5. To create the default admin user manually, run:

```bash
psql -U dulib_user -d dulib -f create-admin.sql
```

Note: `create-admin.sql` contains a placeholder hash; the application will generate the correct BCrypt hash when creating an initial admin account during initialization if implemented.

## OpenRouter (AI) setup
The project references an `OpenRouterService` (service package) and reads the OpenRouter API key from `src/main/resources/application.properties` via `AppConfig`.

Add your key to `application.properties`:

```
api.openrouter.key=YOUR_OPENROUTER_API_KEY_HERE
```

`AppConfig.load()` reads `api.openrouter.key` and `AppContext` instantiates `OpenRouterService` so the key must be present before using AI features.

Service source path to check: `src/main/java/et/edu/dilla/dulib/service/OpenRouterService.java`.

## License
Add your project license file if desired (e.g., `LICENSE`).
