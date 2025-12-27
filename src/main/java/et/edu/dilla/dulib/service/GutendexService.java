package et.edu.dilla.dulib.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import et.edu.dilla.dulib.model.BookSearchItem;

/**
 * Simple client for the Gutendex (Project Gutenberg) API: https://gutendex.com
 */
public class GutendexService implements BookSearchService {

    private static final String BASE_URL = "https://gutendex.com/books";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GutendexService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public CompletableFuture<List<BookSearchItem>> search(String query, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
                String url = BASE_URL + "?search=" + encodedQuery + "&page_size=" + limit;
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    return parseResponse(response.body());
                } else {
                    throw new RuntimeException("Gutendex API returned status: " + response.statusCode());
                }
            } catch (IOException | InterruptedException e) {
                // Log the cause for better debugging
                System.err.println("Gutendex search failed for query '" + query + "': " + e.getMessage());
                throw new RuntimeException("Failed to search Gutendex", e);
            }
        });
    }

    private List<BookSearchItem> parseResponse(String body) throws IOException {
        List<BookSearchItem> results = new ArrayList<>();
        JsonNode root = objectMapper.readTree(body);
        JsonNode resultsNode = root.get("results");

        if (resultsNode != null && resultsNode.isArray()) {
            for (JsonNode item : resultsNode) {
                BookSearchItem b = parseItem(item);
                if (b != null) {
                    results.add(b);
                }
            }
        }

        return results;
    }

    private BookSearchItem parseItem(JsonNode item) {
        try {
            String title = item.has("title") ? item.get("title").asText() : null;

            // authors
            StringBuilder authors = new StringBuilder();
            JsonNode authorsNode = item.get("authors");
            if (authorsNode != null && authorsNode.isArray()) {
                for (int i = 0; i < authorsNode.size(); i++) {
                    JsonNode a = authorsNode.get(i);
                    String name = a.has("name") ? a.get("name").asText() : null;
                    if (name != null && !name.isEmpty()) {
                        if (authors.length() > 0) authors.append(", ");
                        authors.append(name);
                    }
                }
            }

            // find a readable format (prefer pdf, then html, then text/plain)
            String readUrl = null;
            JsonNode formats = item.get("formats");
            if (formats != null && formats.isObject()) {
                // Check for PDF first
                for (Iterator<Map.Entry<String, JsonNode>> it = formats.fields(); it.hasNext();) {
                    Map.Entry<String, JsonNode> f = it.next();
                    String mime = f.getKey();
                    String url = f.getValue().asText();
                    if (mime != null && mime.toLowerCase().contains("pdf")) {
                        readUrl = url;
                        break;
                    }
                }

                // If no PDF, check for HTML
                if (readUrl == null) {
                    for (Iterator<Map.Entry<String, JsonNode>> it = formats.fields(); it.hasNext();) {
                        Map.Entry<String, JsonNode> f = it.next();
                        String mime = f.getKey();
                        String url = f.getValue().asText();
                        if (mime != null && mime.toLowerCase().contains("html")) {
                            readUrl = url;
                            break;
                        }
                    }
                }

                // If no HTML, check for plain text
                if (readUrl == null) {
                    for (Iterator<Map.Entry<String, JsonNode>> it = formats.fields(); it.hasNext();) {
                        Map.Entry<String, JsonNode> f = it.next();
                        String mime = f.getKey();
                        String url = f.getValue().asText();
                        if (mime != null && mime.toLowerCase().contains("plain")) {
                            readUrl = url;
                            break;
                        }
                    }
                }
            }

            Integer year = null;
            if (item.has("copyright_year") && item.get("copyright_year").isInt()) {
                year = item.get("copyright_year").asInt();
            }

            // We'll store the direct read URL in the openLibraryKey field so the reader can load it directly
            String key = readUrl;

            return new BookSearchItem(key, title, authors.length() > 0 ? authors.toString() : null, null, year);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String getServiceName() {
        return "Gutendex";
    }

    @Override
    public boolean isAvailable() {
        try {
            // Quick health check by testing the Gutendex API
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "?page_size=1"))
                    .timeout(java.time.Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (java.io.IOException | InterruptedException e) {
            System.err.println("Gutendex availability check failed: " + e.getMessage());
            return false;
        }
    }
}
