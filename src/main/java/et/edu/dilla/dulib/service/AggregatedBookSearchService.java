package et.edu.dilla.dulib.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import et.edu.dilla.dulib.model.BookSearchItem;

public class AggregatedBookSearchService implements BookSearchService {
    
    private final List<BookSearchService> services;
    private final ExecutorService executorService;
    private final long timeoutMs;
    
    public AggregatedBookSearchService(List<BookSearchService> services, long timeoutMs) {
        this.services = services.stream().filter(BookSearchService::isAvailable).collect(Collectors.toList());
        this.executorService = Executors.newFixedThreadPool(this.services.size());
        this.timeoutMs = timeoutMs;
    }
    
    @Override
    public CompletableFuture<List<BookSearchItem>> search(String query, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            List<CompletableFuture<List<BookSearchItem>>> futures = new ArrayList<>();
            
            // Start searches from all available services
            for (BookSearchService service : services) {
                CompletableFuture<List<BookSearchItem>> future = service.search(query, limit / services.size())
                    .exceptionally(throwable -> {
                        System.err.println("Error in " + service.getServiceName() + ": " + throwable.getMessage());
                        return new ArrayList<>(); // Return empty list on error
                    });
                futures.add(future);
            }
            
            // Wait for all searches to complete (with timeout)
            List<BookSearchItem> allResults = new ArrayList<>();
            for (CompletableFuture<List<BookSearchItem>> future : futures) {
                try {
                    List<BookSearchItem> results = future.get(timeoutMs, TimeUnit.MILLISECONDS);
                    allResults.addAll(results);
                } catch (TimeoutException | ExecutionException | InterruptedException e) {
                    System.err.println("Timeout or error in aggregated search: " + e.getMessage());
                }
            }
            
            // Remove duplicates based on title and author
            ConcurrentHashMap<String, BookSearchItem> uniqueBooks = new ConcurrentHashMap<>();
            for (BookSearchItem book : allResults) {
                String key = generateUniqueKey(book);
                uniqueBooks.put(key, book);
            }
            
            // Sort by relevance (title match first, then author)
            List<BookSearchItem> finalResults = new ArrayList<>(uniqueBooks.values());
            finalResults.sort(createComparator(query));
            
            // Limit results
            return finalResults.stream()
                .limit(limit)
                .collect(Collectors.toList());
        }, executorService);
    }
    
    private String generateUniqueKey(BookSearchItem book) {
        String title = book.title().toLowerCase().replaceAll("[^a-zA-Z0-9]", "");
        String author = book.authors() != null ? book.authors().toLowerCase().replaceAll("[^a-zA-Z0-9]", "") : "";
        return title + "_" + author;
    }
    
    private Comparator<BookSearchItem> createComparator(String query) {
        String queryLower = query.toLowerCase();
        
        return (a, b) -> {
            // Prioritize exact title matches
            boolean aTitleMatch = a.title().toLowerCase().contains(queryLower);
            boolean bTitleMatch = b.title().toLowerCase().contains(queryLower);
            
            if (aTitleMatch && !bTitleMatch) return -1;
            if (!aTitleMatch && bTitleMatch) return 1;
            
            // Then prioritize books with covers
            boolean aHasCover = a.coverId() != null;
            boolean bHasCover = b.coverId() != null;
            
            if (aHasCover && !bHasCover) return -1;
            if (!aHasCover && bHasCover) return 1;
            
            // Finally sort by title alphabetically
            return a.title().compareToIgnoreCase(b.title());
        };
    }
    
    @Override
    public String getServiceName() {
        return "Aggregated Search (" + services.size() + " services)";
    }
    
    @Override
    public boolean isAvailable() {
        return !services.isEmpty();
    }
    
    public void shutdown() {
        executorService.shutdown();
    }
}
