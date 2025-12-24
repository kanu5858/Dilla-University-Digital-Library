package et.edu.dilla.dulib;

import et.edu.dilla.dulib.config.AppConfig;
import et.edu.dilla.dulib.db.Database;
import et.edu.dilla.dulib.db.SchemaInitializer;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        AppConfig config = AppConfig.load();
        try {
            Database database = new Database(config);
            new SchemaInitializer(database).init();

            SceneRouter router = new SceneRouter(stage, config, database);
            router.showLogin();

            stage.setTitle("Dilla University Digital Library");
            stage.show();
        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR, """
                    Database connection failed.

                    Check src/main/resources/application.properties:
                    db.url=%s
                    db.user=%s

                    Then set the correct db.password for your PostgreSQL user.

                    Error: %s""".formatted(config.dbUrl(), config.dbUser(), ex.getMessage()), ButtonType.CLOSE);
            alert.setHeaderText("DUlib Startup Error");
            alert.showAndWait();
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
