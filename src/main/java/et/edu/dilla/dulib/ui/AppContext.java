package et.edu.dilla.dulib.ui;

import java.util.ArrayList;
import java.util.List;

import et.edu.dilla.dulib.config.AppConfig;
import et.edu.dilla.dulib.db.Database;
import et.edu.dilla.dulib.model.User;
import et.edu.dilla.dulib.repo.BookshelfRepository;
import et.edu.dilla.dulib.repo.SavedBookRepository;
import et.edu.dilla.dulib.repo.UserRepository;
import et.edu.dilla.dulib.service.AggregatedBookSearchService;
import et.edu.dilla.dulib.service.AuthService;
import et.edu.dilla.dulib.service.BookSearchService;
import et.edu.dilla.dulib.service.BookService;
import et.edu.dilla.dulib.service.OpenRouterService;
import et.edu.dilla.dulib.service.GutendexService;
import et.edu.dilla.dulib.service.InternetArchiveService;
import et.edu.dilla.dulib.service.LocalLibraryService;
import et.edu.dilla.dulib.service.OpenLibraryService;

public final class AppContext {

    private final AppConfig config;
    private final Database database;

    private final UserRepository userRepository;
    private final SavedBookRepository savedBookRepository;
    private final BookshelfRepository bookshelfRepository;

    private final AuthService authService;
    private final BookSearchService bookSearchService;
    private final GutendexService gutendexService;
    private final BookService bookService;
    private final OpenRouterService openRouterService;

    private User currentUser;

    public AppContext(AppConfig config, Database database) {
        this.config = config;
        this.database = database;

        this.userRepository = new UserRepository(database);
        this.savedBookRepository = new SavedBookRepository(database);
        this.bookshelfRepository = new BookshelfRepository(database);

        this.authService = new AuthService(userRepository);
        this.openRouterService = new OpenRouterService();
        
        // Initialize multiple book search services
        List<BookSearchService> services = new ArrayList<>();
        OpenLibraryService openLibraryService = new OpenLibraryService(config);
        this.gutendexService = new GutendexService();
        InternetArchiveService internetArchiveService = new InternetArchiveService();
        LocalLibraryService localLibraryService = new LocalLibraryService(this.savedBookRepository);
        
        services.add(localLibraryService);
        services.add(openLibraryService);
        services.add(this.gutendexService);
        services.add(internetArchiveService);
        
        // Create aggregated search service with 10 second timeout
        this.bookSearchService = new AggregatedBookSearchService(services, 10000);
        this.bookService = new BookService(savedBookRepository, bookshelfRepository);
    }

    public SavedBookRepository savedBookRepository() {
        return savedBookRepository;
    }

    public AppConfig config() {
        return config;
    }

    public Database database() {
        return database;
    }

    public AuthService auth() {
        return authService;
    }

    public BookSearchService bookSearch() {
        return bookSearchService;
    }

    public BookService books() {
        return bookService;
    }
    
    public OpenRouterService openRouter() {
        return openRouterService;
    }

    public UserRepository users() {
        return userRepository;
    }

    public User currentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void clearCurrentUser() {
        this.currentUser = null;
    }
}
