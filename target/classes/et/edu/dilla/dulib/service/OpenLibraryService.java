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
        try {
            // Quick health check by making a simple request
            String testUrl = client.config.openLibraryBaseUrl() + "/search.json?q=test&limit=1";
            java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(testUrl))
                    .timeout(java.time.Duration.ofSeconds(5))
                    .GET()
                    .build();
            
            java.net.http.HttpResponse<String> resp = client.http.send(req, java.net.http.HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() != 503 && resp.statusCode() < 500;
        } catch (Exception e) {
            System.err.println("Open Library availability check failed: " + e.getMessage());
            return false;
        }
    }
    
    public String coverUrl(Integer coverId) {
        return client.coverUrl(coverId);
    }
}
