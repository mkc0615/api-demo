package server;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class ApiServer {
    public static void main(String[] args) throws IOException {
        DataStore dataStore = new DataStore();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/orders", new OrderCollectionHandler(dataStore));
        server.createContext("/api/orders/", new OrderHandler(dataStore));

        server.setExecutor(null);
        server.start();

        System.out.println("Server started on port 8080 !!!");
    }
}
