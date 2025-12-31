package et.edu.dilla.dulib.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import et.edu.dilla.dulib.config.AppConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class OpenRouterService {

    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";
    
    // Default model as requested
    private static final String MODEL = "openai/gpt-4o-mini";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public OpenRouterService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        
        // Priority: Environment Variable -> AppConfig -> null
        String envKey = System.getenv("OPENROUTER_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            this.apiKey = envKey;
        } else {
            AppConfig config = AppConfig.load();
            this.apiKey = config.openRouterApiKey();
        }
    }

    public String askAI(String prompt) throws IOException, InterruptedException {
        // Non-streaming version (keeps existing behavior for compatibility)
        StringBuilder fullResponse = new StringBuilder();
        askAIStream(prompt, fullResponse::append);
        return fullResponse.toString();
    }

    public void askAIStream(String prompt, Consumer<String> onTokenReceived) throws IOException, InterruptedException {
        System.out.println("DEBUG: OpenRouter API call started (Streaming)");
        
        if (!isConfigured()) {
            onTokenReceived.accept("Configuration Error: OPENROUTER_API_KEY not found.");
            return;
        }
        
        // Construct JSON payload
        ObjectNode rootNode = objectMapper.createObjectNode();
        rootNode.put("model", MODEL);
        rootNode.put("stream", true); // Enable streaming
        
        // Add messages array
        var messagesNode = rootNode.putArray("messages");
        ObjectNode userMessage = messagesNode.addObject();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        
        // Add optional parameters
        rootNode.put("max_tokens", 1000);
        rootNode.put("temperature", 0.7);

        String requestBody = objectMapper.writeValueAsString(rootNode);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .header("HTTP-Referer", "http://localhost")
                .header("X-Title", "JavaFX Project Assistant")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                .build();

        // Use BodyHandlers.ofInputStream() for streaming response
        HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
        
        if (response.statusCode() != 200) {
            String errorBody = new String(response.body().readAllBytes(), StandardCharsets.UTF_8);
            String errorMsg = "API call failed with status code " + response.statusCode() + ": " + errorBody;
            System.err.println("DEBUG: " + errorMsg);
            
            if (response.statusCode() == 401) onTokenReceived.accept("Authentication failed.");
            else if (response.statusCode() == 402) onTokenReceived.accept("Payment required.");
            else if (response.statusCode() == 429) onTokenReceived.accept("Rate limit exceeded.");
            else onTokenReceived.accept("Error: " + response.statusCode());
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("data: ")) {
                    String data = line.substring(6).trim();
                    if ("[DONE]".equals(data)) break;
                    
                    try {
                        JsonNode node = objectMapper.readTree(data);
                        JsonNode choices = node.path("choices");
                        if (choices.isArray() && choices.size() > 0) {
                            JsonNode delta = choices.get(0).path("delta");
                            if (delta.has("content")) {
                                String content = delta.get("content").asText();
                                if (content != null) {
                                    onTokenReceived.accept(content);
                                }
                            }
                        }
                    } catch (Exception e) {
                        // Ignore parsing errors for individual chunks
                    }
                }
            }
        }
    }
    
    public boolean isConfigured() {
        return apiKey != null && !apiKey.equals("YOUR_OPENROUTER_API_KEY_HERE") && !apiKey.isEmpty();
    }
}
