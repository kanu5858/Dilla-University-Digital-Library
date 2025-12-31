package et.edu.dilla.dulib.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class FileServerService {
    
    private final String fileServerBaseUrl;
    private final HttpClient httpClient;
    
    public FileServerService(String fileServerBaseUrl) {
        this.fileServerBaseUrl = fileServerBaseUrl.endsWith("/") ? 
            fileServerBaseUrl.substring(0, fileServerBaseUrl.length() - 1) : 
            fileServerBaseUrl;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();
    }
    
    public CompletableFuture<String> uploadFile(String localFilePath, String fileName) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path path = Paths.get(localFilePath);
                if (!Files.exists(path)) {
                    throw new RuntimeException("File not found: " + localFilePath);
                }
                
                // For now, return a mock URL - implement actual upload logic
                String fileUrl = fileServerBaseUrl + "/files/" + fileName;
                System.out.println("DEBUG: File would be uploaded to: " + fileUrl);
                
                // TODO: Implement actual file upload using multipart/form-data
                // HttpRequest request = HttpRequest.newBuilder()
                //     .uri(URI.create(fileServerBaseUrl + "/upload"))
                //     .header("Content-Type", "multipart/form-data")
                //     .POST(HttpRequest.BodyPublishers.ofFile(path))
                //     .build();
                // 
                // HttpResponse<String> response = httpClient.send(request, 
                //     HttpResponse.BodyHandlers.ofString());
                
                return fileUrl;
            } catch (Exception e) {
                throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
            }
        });
    }
    
    public boolean isFileAccessible(String fileUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fileUrl))
                .HEAD()
                .timeout(Duration.ofSeconds(10))
                .build();
                
            HttpResponse<Void> response = httpClient.send(request, 
                HttpResponse.BodyHandlers.discarding());
                
            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }
}
