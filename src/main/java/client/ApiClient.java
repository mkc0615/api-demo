package client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080/api/orders";

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // For java 11+
    public static void main(String[] args) {
         try {
             String id = "123";

             String getOneResult = getOrder(id);
             System.out.println("GET -> " + getOneResult);

             String getResults = getOrders();
             System.out.println("GET ALL -> " + getResults);

             String postResult = createOrder(id, "postVal");
             System.out.println("POST -> " + postResult);

             String patchResult = updateOrder(id, "patchVal");
             System.out.println("PATCH -> " + patchResult);

             deleteOrder(id);

         } catch (Exception ex) {
             System.out.println("Error occurred -> " + ex.getMessage());
         }
    }

    public static String getOrder(String id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .GET()
                .header("Accept", "application.json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return response.body();
        } else {
            throw new Exception("GET failed : " + response.statusCode());
        }
    }

    public static String getOrders() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .header("Accept", "application.json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return response.body();
        } else {
            throw new Exception("GET failed : " + response.statusCode());
        }
    }

    public static String createOrder(String id, String value) throws Exception {
        String jsonBody = "{\"id\":\"" + id + "\",\"value\":\"" + value + "\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .header("Content-Type", "application.json")
                .header("Accept", "application.json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200 || response.statusCode() == 201) {
            return response.body();
        } else {
            throw new Exception("POST failed : " + response.statusCode());
        }
    }

    public static String updateOrder(String id, String newValue) throws Exception {
        String jsonBody = "{\"value\":\"" + newValue + "\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL+ "/" + id))
                .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody))
                .header("Content-Type", "application.json")
                .header("Accept", "application.json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return response.body();
        } else {
            throw new Exception("PATCH failed : " + response.statusCode());
        }
    }

    public static void deleteOrder(String id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL+ "/" + id))
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200 && response.statusCode() != 204) {
            throw new Exception("DELETE failed : " + response.statusCode());
        }
    }
}
