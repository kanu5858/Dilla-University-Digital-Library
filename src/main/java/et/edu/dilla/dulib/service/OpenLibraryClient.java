package et.edu.dilla.dulib.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import et.edu.dilla.dulib.config.AppConfig;
import et.edu.dilla.dulib.model.BookSearchItem;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class OpenLibraryClient {

    private final AppConfig config;
    private final ObjectMapper mapper;
    private final HttpClient http;

    public OpenLibraryClient(AppConfig config) {
        this.config = config;
        this.mapper = new ObjectMapper();
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public List<BookSearchItem> search(String query, int limit) {
        String q = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = config.openLibraryBaseUrl() + "/search.json?q=" + q + "&limit=" + Math.max(1, Math.min(limit, 50));

        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                throw new IllegalStateException("Open Library error: HTTP " + resp.statusCode());
            }

            JsonNode root = mapper.readTree(resp.body());
            JsonNode docs = root.path("docs");
            List<BookSearchItem> out = new ArrayList<>();
            if (!docs.isArray()) {
                return out;
            }

            for (JsonNode d : docs) {
                String key = d.path("key").asText(null);
                String title = d.path("title").asText(null);
                if (key == null || title == null) {
                    continue;
                }

                Integer coverId = d.hasNonNull("cover_i") ? d.get("cover_i").asInt() : null;
                Integer year = d.hasNonNull("first_publish_year") ? d.get("first_publish_year").asInt() : null;

                String authors;
                JsonNode authorNames = d.path("author_name");
                if (authorNames.isArray() && authorNames.size() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < authorNames.size(); i++) {
                        if (i > 0) sb.append(", ");
                        sb.append(authorNames.get(i).asText());
                    }
                    authors = sb.toString();
                } else {
                    authors = "";
                }

                out.add(new BookSearchItem(key, title, authors, coverId, year));
            }

            return out;
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public String coverUrl(Integer coverId) {
        if (coverId == null) {
            return null;
        }
        return config.openLibraryCoversBaseUrl() + "/b/id/" + coverId + "-M.jpg";
    }
}
