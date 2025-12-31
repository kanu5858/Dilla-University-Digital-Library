package et.edu.dilla.dulib.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
                    .timeout(java.time.Duration.ofSeconds(3)) // Reduced from default to 3 seconds
                    .GET()
                    .build();
                
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 200) {
                    return parseResponse(response.body());
                } else {
                    throw new RuntimeException("Google Books API returned status: " + response.statusCode());
                }
            } catch (IOException | InterruptedException e) {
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
                BookSearchItem bookItem = parseBookItem(item);
                if (bookItem != null) {
                    results.add(bookItem);
                }
            }
        }
        
        return results;
    }
    
    private BookSearchItem parseBookItem(JsonNode item) {
        JsonNode volumeInfo = item.get("volumeInfo");
        if (volumeInfo == null) return null;

        String title = volumeInfo.has("title") ? volumeInfo.get("title").asText() : "Unknown Title";
        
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
        if (publishedDate != null && publishedDate.asText().length() >= 4) {
                try {
                    year = Integer.parseInt(publishedDate.asText().substring(0, 4));
                } catch (NumberFormatException e) {
                    // Ignore if year can't be parsed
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
        
        // Determine Read URL (PDF or Web Reader)
        String readUrl = null;
        JsonNode accessInfo = item.get("accessInfo");
        if (accessInfo != null) {
            // Try to find PDF download link
            JsonNode pdf = accessInfo.get("pdf");
            if (pdf != null && pdf.has("isAvailable") && pdf.get("isAvailable").asBoolean()) {
                if (pdf.has("downloadLink")) {
                    readUrl = pdf.get("downloadLink").asText();
                }
            }
            
            // Fallback to web reader link
            if (readUrl == null && accessInfo.has("webReaderLink")) {
                readUrl = accessInfo.get("webReaderLink").asText();
            }
        }
        
        // Fallback to preview link
        if (readUrl == null && volumeInfo.has("previewLink")) {
            readUrl = volumeInfo.get("previewLink").asText();
        }
        
        // Fallback to canonical volume link
        if (readUrl == null && volumeInfo.has("canonicalVolumeLink")) {
            readUrl = volumeInfo.get("canonicalVolumeLink").asText();
        }
        
        // If we still don't have a URL but have an ID, construct a generic one
        if (readUrl == null && item.has("id")) {
            readUrl = "https://books.google.com/books?id=" + item.get("id").asText();
        }

        // For Google Books, we'll use a special negative cover ID to distinguish from Open Library
        Integer coverId = googleBooksCoverUrl != null ? -1 : null;
        
        // Use the read URL as the key
        return new BookSearchItem(
            readUrl,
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
        try {
            // Quick health check by testing the Google Books API
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "?q=test&maxResults=1"))
                    .timeout(java.time.Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (java.io.IOException | InterruptedException e) {
            System.err.println("Google Books availability check failed: " + e.getMessage());
            return false;
        }
    }
    
    public String getCoverUrl(String key) {
        if (key == null) return null;
        
        String id = extractIdFromUrl(key);
        if (id == null) return null;
        
        String url = BASE_URL + "/" + id;
        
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
        } catch (IOException | InterruptedException e) {
            System.err.println("Failed to get Google Books cover: " + e.getMessage());
        }
        return null;
    }
    
    private String extractIdFromUrl(String url) {
        // Handle old format /works/ID
        if (url.startsWith("/works/")) {
            return url.substring(7);
        }
        
        // Handle URL parameter id=ID
        Pattern pattern = Pattern.compile("[?&]id=([^&]+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        return null;
    }
}
