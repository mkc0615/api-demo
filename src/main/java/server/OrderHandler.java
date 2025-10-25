package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

import static server.HttpServerUtils.*;

public class OrderHandler implements HttpHandler {

    private final DataStore dataStore;

    public OrderHandler(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String id = extractIdFromPath(path);

        if (id == null || id.isEmpty()) {
            sendResponse(exchange, 400, "Bad Request : ID is required");
            return;
        }

        try {
            switch (method) {
                case "GET" :
                    handleGet(exchange, id);
                    break;
                case "PATCH" :
                    handlePatch(exchange, id);
                    break;
                case "DELETE" :
                    handleDelete(exchange, id);
                    break;
                default :
                    sendResponse(exchange, 405, "Method not allowed");
            }

        } catch (Exception ex) {
            sendResponse(exchange, 500, "Internal Server Error : " + ex.getMessage());
        }
    }

    private void handleGet(HttpExchange exchange, String id) throws IOException {
        if(!dataStore.exists(id)) {
            sendResponse(exchange, 404, "Not Found");
            return;
        }

        String value = dataStore.get(id);
        String response = "\"id\":\"" + id + "\",\"value\":\"" + value + "\"}";

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        sendResponse(exchange, 200, response);
    }

    private void handlePatch(HttpExchange exchange, String id) throws IOException {
        if(!dataStore.exists(id)) {
            sendResponse(exchange, 404, "Not Found");
            return;
        }

        String body = readRequestBody(exchange);
        String newValue = extractJsonValue(body, "value");

        if (newValue == null) {
            sendResponse(exchange, 400, "Bad Request : value required");
            return;
        }

        dataStore.create(id, newValue);

        String response = "\"id\":\"" + id + "\",\"value\":\"" + newValue + "\"}";
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        sendResponse(exchange, 200, response);
    }

    private void handleDelete(HttpExchange exchange, String id) throws IOException {
        if(!dataStore.exists(id)) {
            sendResponse(exchange, 404, "Not Found");
            return;
        }

        dataStore.delete(id);
        sendResponse(exchange, 200, "");
    }

    private String extractIdFromPath(String path) {
        String[] parts = path.split("/");
        if (parts.length >= 4) {
            return parts[3];
        }
        return null;
    }
}
