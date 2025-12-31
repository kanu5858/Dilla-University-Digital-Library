package et.edu.dilla.dulib.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class GeminiService {

    // PASTE YOUR API KEY HERE
    private static final String API_KEY = "AIzaSyAtYVvTrw47Ul3cGg-ogjSFb9_3TWdDAFE";
    // Using gemini-pro (basic model)
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + API_KEY;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeminiService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public String askGemini(String prompt) throws IOException, InterruptedException {
        System.out.println("DEBUG: Gemini API call started");
        
        // Construct JSON payload
        ObjectNode rootNode = objectMapper.createObjectNode();
        ArrayNode contentsNode = rootNode.putArray("contents");
        ObjectNode partsNode = contentsNode.addObject();
        ArrayNode partsArray = partsNode.putArray("parts");
        ObjectNode textNode = partsArray.addObject();
        textNode.put("text", prompt);

        String requestBody = objectMapper.writeValueAsString(rootNode);
        System.out.println("DEBUG: Request payload: " + requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("DEBUG: Response status: " + response.statusCode());
        System.out.println("DEBUG: Response body: " + response.body());

        if (response.statusCode() != 200) {
            String errorMsg = "API call failed with status code " + response.statusCode() + ": " + response.body();
            System.err.println("DEBUG: " + errorMsg);
            throw new IOException(errorMsg);
        }

        // Parse response
        JsonNode responseNode = objectMapper.readTree(response.body());
        JsonNode candidates = responseNode.path("candidates");
        if (candidates.isArray() && candidates.size() > 0) {
            JsonNode content = candidates.get(0).path("content");
            JsonNode parts = content.path("parts");
            if (parts.isArray() && parts.size() > 0) {
                String result = parts.get(0).path("text").asText();
                System.out.println("DEBUG: Gemini response: " + result);
                return result;
            }
        }

        System.err.println("DEBUG: No valid response from Gemini");
        return "No response generated.";
    }
}
