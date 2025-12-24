package et.edu.dilla.dulib.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import et.edu.dilla.dulib.config.AppConfig;
import et.edu.dilla.dulib.model.BookSearchItem;

public class OpenLibraryService implements BookSearchService {
    
    private final OpenLibraryClient client;
    
    public OpenLibraryService(AppConfig config) {
        this.client = new OpenLibraryClient(config);
    }
    
    @Override
    public CompletableFuture<List<BookSearchItem>> search(String query, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return client.search(query, limit);
            } catch (Exception e) {
                throw new RuntimeException("Failed to search Open Library", e);
            }
        });
    }
    
    @Override
    public String getServiceName() {
        return "Open Library";
    }
    
    @Override
    public boolean isAvailable() {
        // Open Library doesn't require authentication, so always available
        return true;
    }
    
    public String coverUrl(Integer coverId) {
        return client.coverUrl(coverId);
    }
}
