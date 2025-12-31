package et.edu.dilla.dulib.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import et.edu.dilla.dulib.model.BookSearchItem;

public class InternetArchiveService implements BookSearchService {

    private static final String BASE_URL = "https://archive.org/advancedsearch.php";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public InternetArchiveService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public CompletableFuture<List<BookSearchItem>> search(String query, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Construct a query to find public domain books in PDF format
                String encodedQuery = "title:(" + URLEncoder.encode(query, StandardCharsets.UTF_8) + ") AND mediatype:(texts) AND format:(PDF)";
                String url = BASE_URL + "?q=" + URLEncoder.encode(encodedQuery, StandardCharsets.UTF_8)
                        + "&fl[]=" + URLEncoder.encode("identifier,title,creator,year", StandardCharsets.UTF_8)
                        + "&rows=" + limit
                        + "&output=json";

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                switch (response.statusCode()) {
                    case 200:
                        return parseResponse(response.body());
                    case 503:
                        System.err.println("Internet Archive temporarily unavailable (503) - service outage");
                        return new ArrayList<>(); // Return empty list on service outage
                    default:
                        throw new RuntimeException("Internet Archive API returned status: " + response.statusCode());
                }
            } catch (IOException | InterruptedException e) {
                System.err.println("Internet Archive search failed for query '" + query + "': " + e.getMessage());
                throw new RuntimeException("Failed to search Internet Archive", e);
            }
        });
    }

    private List<BookSearchItem> parseResponse(String body) {
        List<BookSearchItem> results = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode docs = root.path("response").path("docs");

            if (docs.isArray()) {
                for (JsonNode doc : docs) {
                    String identifier = doc.has("identifier") ? doc.get("identifier").asText() : null;
                    if (identifier == null) continue;

                    String title = doc.has("title") ? doc.get("title").asText() : "Unknown Title";

                    // Authors are often in a 'creator' array
                    StringBuilder authors = new StringBuilder();
                    if (doc.has("creator") && doc.get("creator").isArray()) {
                        for (JsonNode authorNode : doc.get("creator")) {
                            if (authors.length() > 0) authors.append(", ");
                            authors.append(authorNode.asText());
                        }
                    }

                    Integer year = doc.has("year") ? doc.get("year").asInt() : null;

                    // Construct the URL to the PDF
                    String pdfUrl = "https://archive.org/download/" + identifier + "/" + identifier + ".pdf";

                    // Use a placeholder for coverId since IA doesn't provide one directly in this API
                    // The key will be the direct URL to the PDF
                    results.add(new BookSearchItem(pdfUrl, title, authors.toString(), null, year));
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to parse Internet Archive response: " + e.getMessage());
        }
        return results;
    }

    @Override
    public String getServiceName() {
        return "Internet Archive";
    }

    @Override
    public boolean isAvailable() {
        try {
            // Quick health check by testing the Internet Archive API
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://archive.org/advancedsearch.php?q=test&output=json&rows=1"))
                    .timeout(java.time.Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() != 503 && response.statusCode() < 500;
        } catch (IOException | InterruptedException e) {
            System.err.println("Internet Archive availability check failed: " + e.getMessage());
            return false;
        }
    }
}
