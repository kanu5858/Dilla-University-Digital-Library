package et.edu.dilla.dulib.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import et.edu.dilla.dulib.model.BookSearchItem;

public interface BookSearchService {
    
    /**
     * Search for books using the given query
     * @param query The search query (title, author, ISBN, etc.)
     * @param limit Maximum number of results to return
     * @return CompletableFuture containing list of search results
     */
    CompletableFuture<List<BookSearchItem>> search(String query, int limit);
    
    /**
     * Get the name of this service
     * @return Service name for identification
     */
    String getServiceName();
    
    /**
     * Check if this service is available and properly configured
     * @return true if service can be used
     */
    boolean isAvailable();
}
