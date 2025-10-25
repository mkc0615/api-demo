package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static server.HttpServerUtils.*;
import static server.JsonUtils.createItemJson;

public class OrderCollectionHandler implements HttpHandler {
    private final DataStore dataStore;

    public OrderCollectionHandler(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        try {
            switch (method) {
                case "GET" :
                    handleGetAll(exchange);
                    break;
                case "POST" :
                    handlePost(exchange);
                    break;
                default :
                    sendResponse(exchange, 405, "Method not allowed");
            }
        } catch (Exception ex) {
            sendResponse(exchange, 500, "Internal Server Error: "+ex.getMessage());
        }
    }

    private void handleGetAll(HttpExchange exchange) throws IOException {
        String json = JsonUtils.createMapJson(dataStore.getAll());
        exchange.getResponseHeaders().set("Content-Type", "applicaiton/json");
        sendResponse(exchange, 200, json);
    }


    private void handlePost(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);

        String id = extractJsonValue(body, "id");
        String value = extractJsonValue(body, "value");

        if (id == null || value == null) {
            sendResponse(exchange, 400, "Bad Request : id and value required");
            return;
        }

        boolean isCreated = dataStore.create(id, value);
        if (!isCreated) {
            sendResponse(exchange, 409, "Conflict : order already exists");
            return;
        }

        String response = createItemJson(id, value);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        sendResponse(exchange, 201, response);
    }
}
