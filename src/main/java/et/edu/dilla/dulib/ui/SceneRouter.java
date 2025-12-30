package et.edu.dilla.dulib.ui;

import java.io.IOException;

import et.edu.dilla.dulib.config.AppConfig;
import et.edu.dilla.dulib.db.Database;
import et.edu.dilla.dulib.ui.controller.AdminBookUploadController;
import et.edu.dilla.dulib.ui.controller.AdminDashboardController;
import et.edu.dilla.dulib.ui.controller.AnalyticsController;
import et.edu.dilla.dulib.ui.controller.BookReaderController;
import et.edu.dilla.dulib.ui.controller.BookshelfController;
import et.edu.dilla.dulib.ui.controller.DULibraryController;
import et.edu.dilla.dulib.ui.controller.DashboardController;
import et.edu.dilla.dulib.ui.controller.HomeController;
import et.edu.dilla.dulib.ui.controller.HomeWithSidebarController;
import et.edu.dilla.dulib.ui.controller.LoginController;
import et.edu.dilla.dulib.ui.controller.RegisterController;
import et.edu.dilla.dulib.ui.controller.UsersManagementController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class SceneRouter {

    private final Stage stage;
    private final AppContext ctx;

    public SceneRouter(Stage stage, AppConfig config, Database database) {
        this.stage = stage;
        this.ctx = new AppContext(config, database);
    }

    public void showLogin() {
        load("/fxml/login.fxml");
        if (stage.getScene() != null) {
            stage.setMinWidth(980);
            stage.setMinHeight(620);
        }
    }

    public void showRegister() {
        load("/fxml/register.fxml");
    }

    public void showDashboard() {
        load("/fxml/dashboard.fxml");
    }

    public void showHome() {
        System.out.println("DEBUG: showHome() called - loading home_with_sidebar.fxml");
        load("/fxml/home_with_sidebar.fxml");
    }

    public void showBookshelf() {
        load("/fxml/bookshelf.fxml");
    }

    public void showDULibrary() {
        System.out.println("DEBUG: showDULibrary() called");
        try {
            load("/fxml/du_library.fxml");
            System.out.println("DEBUG: DU Library scene set successfully");
        } catch (Exception e) {
            System.out.println("DEBUG: Error loading DU Library: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void showReader(et.edu.dilla.dulib.model.BookSearchItem book) {
        System.out.println("DEBUG: showReader called for book: " + book.title());
        try {
            FXMLLoader loader = new FXMLLoader(SceneRouter.class.getResource("/fxml/reader.fxml"));
            System.out.println("DEBUG: FXMLLoader created");
            loader.setControllerFactory(type -> {
                if (type == BookReaderController.class) {
                    System.out.println("DEBUG: Creating BookReaderController");
                    return new BookReaderController(ctx, this);
                }
                try {
                    return type.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            });

            Parent root = loader.load();
            System.out.println("DEBUG: FXML loaded successfully");
            
            // Get the controller and load the book
            BookReaderController controller = loader.getController();
            System.out.println("DEBUG: Got controller, loading book");
            controller.loadBook(book);
            
            setRoot(root);
            System.out.println("DEBUG: Scene set, book reader should be visible");
        } catch (IOException e) {
            System.out.println("DEBUG: Error in showReader: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void load(String fxml) {
        System.out.println("DEBUG: Loading FXML: " + fxml);
        try {
            FXMLLoader loader = new FXMLLoader(SceneRouter.class.getResource(fxml));
            loader.setControllerFactory(type -> {
                if (type == LoginController.class) {
                    return new LoginController(ctx, this, "");
                }
                if (type == RegisterController.class) {
                    return new RegisterController(ctx, this, "");
                }
                if (type == DashboardController.class) {
                    return new DashboardController(ctx, this);
                }
                if (type == HomeController.class) {
                    return new HomeController(ctx, this);
                }
                if (type == HomeWithSidebarController.class) {
                    return new HomeWithSidebarController(ctx, this);
                }
                if (type == BookshelfController.class) {
                    return new BookshelfController(ctx, this);
                }
                if (type == DULibraryController.class) {
                    return new DULibraryController(ctx, this);
                }
                if (type == AdminBookUploadController.class) {
                    return new AdminBookUploadController(ctx, this);
                }
                if (type == AnalyticsController.class) {
                    return new AnalyticsController(ctx, this);
                }
                try {
                    return type.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            });

            Parent root = loader.load();
            setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    private void setRoot(Parent root) {
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root);
            scene.getStylesheets().add(SceneRouter.class.getResource("/css/theme.css").toExternalForm());
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }

    public void showAdminUpload() {
        // Require admin
        if (ctx.currentUser() == null || !ctx.currentUser().isAdmin()) {
            showDashboard();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(SceneRouter.class.getResource("/fxml/admin_upload.fxml"));
            loader.setControllerFactory(type -> {
                if (type == AdminBookUploadController.class) {
                    return new AdminBookUploadController(ctx, this);
                }
                try {
                    return type.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            });
            Parent root = loader.load();
            setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void showAdminDashboard() {
        // Require admin
        if (ctx.currentUser() == null || !ctx.currentUser().isAdmin()) {
            showDashboard();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(SceneRouter.class.getResource("/fxml/admin_dashboard.fxml"));
            loader.setControllerFactory(type -> {
                if (type == AdminDashboardController.class) {
                    return new AdminDashboardController(ctx, this);
                }
                try {
                    return type.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            });
            Parent root = loader.load();
            setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void showUsersManagement() {
        // Require admin
        if (ctx.currentUser() == null || !ctx.currentUser().isAdmin()) {
            showDashboard();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(SceneRouter.class.getResource("/fxml/users_management.fxml"));
            loader.setControllerFactory(type -> {
                if (type == UsersManagementController.class) {
                    return new UsersManagementController(ctx, this);
                }
                try {
                    return type.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            });
            Parent root = loader.load();
            setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void showAnalytics() {
        load("/fxml/analytics.fxml");
    }
}
