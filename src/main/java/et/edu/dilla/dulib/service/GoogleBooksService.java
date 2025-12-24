package et.edu.dilla.dulib.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import et.edu.dilla.dulib.model.BookSearchItem;

public class GoogleBooksService implements BookSearchService {
    
    private static final String BASE_URL = "https://www.googleapis.com/books/v1/volumes";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public GoogleBooksService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public CompletableFuture<List<BookSearchItem>> search(String query, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String url = BASE_URL + "?q=" + query.replace(" ", "+") + "&maxResults=" + limit;
                
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
                
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 200) {
                    return parseResponse(response.body());
                } else {
                    throw new RuntimeException("Google Books API returned status: " + response.statusCode());
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to search Google Books", e);
            }
        });
    }
    
    private List<BookSearchItem> parseResponse(String responseBody) throws IOException {
        List<BookSearchItem> results = new ArrayList<>();
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode items = root.get("items");
        
        if (items != null && items.isArray()) {
            for (JsonNode item : items) {
                JsonNode volumeInfo = item.get("volumeInfo");
                if (volumeInfo != null) {
                    BookSearchItem bookItem = parseBookItem(volumeInfo);
                    if (bookItem != null) {
                        results.add(bookItem);
                    }
                }
            }
        }
        
        return results;
    }
    
    private BookSearchItem parseBookItem(JsonNode volumeInfo) {
        String title = volumeInfo.get("title").asText();
        
        // Extract authors
        StringBuilder authors = new StringBuilder();
        JsonNode authorsNode = volumeInfo.get("authors");
        if (authorsNode != null && authorsNode.isArray()) {
            for (int i = 0; i < authorsNode.size(); i++) {
                if (i > 0) authors.append(", ");
                authors.append(authorsNode.get(i).asText());
            }
        }
        
        // Extract publication year
        Integer year = null;
        JsonNode publishedDate = volumeInfo.get("publishedDate");
        if (publishedDate != null) {
            String dateStr = publishedDate.asText();
            if (dateStr.length() >= 4) {
                try {
                    year = Integer.parseInt(dateStr.substring(0, 4));
                } catch (NumberFormatException e) {
                    // Ignore if year can't be parsed
                }
            }
        }
        
        // Extract cover image URL for Google Books
        String googleBooksCoverUrl = null;
        JsonNode imageLinks = volumeInfo.get("imageLinks");
        if (imageLinks != null) {
            JsonNode thumbnail = imageLinks.get("thumbnail");
            if (thumbnail != null) {
                googleBooksCoverUrl = thumbnail.asText();
            }
        }
        
        // Create Open Library key for compatibility (Google Books specific)
        String googleBooksId = volumeInfo.has("id") ? "/works/" + volumeInfo.get("id").asText() : null;
        
        // For Google Books, we'll use a special negative cover ID to distinguish from Open Library
        // and store the URL in the key for retrieval
        Integer coverId = googleBooksCoverUrl != null ? -1 : null;
        
        return new BookSearchItem(
            googleBooksId,
            title,
            authors.length() > 0 ? authors.toString() : null,
            coverId,
            year
        );
    }
    
    @Override
    public String getServiceName() {
        return "Google Books";
    }
    
    @Override
    public boolean isAvailable() {
        // Simple availability check - Google Books API doesn't require authentication
        return true;
    }
    
    public String getCoverUrl(String googleBooksId) {
        if (googleBooksId == null || !googleBooksId.contains("/works/")) {
            return null;
        }
        
        // Extract the actual Google Books ID from our format
        String actualId = googleBooksId.replace("/works/", "");
        String url = BASE_URL + "/" + actualId;
        
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                JsonNode volumeInfo = root.get("volumeInfo");
                if (volumeInfo != null) {
                    JsonNode imageLinks = volumeInfo.get("imageLinks");
                    if (imageLinks != null) {
                        JsonNode thumbnail = imageLinks.get("thumbnail");
                        if (thumbnail != null) {
                            return thumbnail.asText();
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to get Google Books cover: " + e.getMessage());
        }
        
        return null;
    }
}
