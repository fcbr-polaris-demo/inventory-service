package com.example.inventory;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Inventory service with intentional security flaws, used for SAST/SCA demos.
 */
public class InventoryApp {

    public static void main(String[] args) throws Exception {
        ItemRepository repo = new ItemRepository();
        repo.init();
        ReportService reports = new ReportService();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/items", ex -> respond(ex, repo.search(param(ex, "name"))));
        server.createContext("/report", ex -> respond(ex, reports.readReport(param(ex, "file"))));
        server.createContext("/export", ex -> respond(ex, reports.export(param(ex, "format"))));
        server.createContext("/import", ex -> respond(ex, reports.importXml(ex.getRequestBody())));
        server.createContext("/restore", ex -> respond(ex, reports.restore(ex.getRequestBody())));
        server.createContext("/login", ex -> respond(ex, AuthService.login(param(ex, "user"), param(ex, "password"))));
        server.start();
    }

    static String param(HttpExchange ex, String key) {
        Map<String, String> q = new HashMap<>();
        String raw = ex.getRequestURI().getRawQuery();
        if (raw != null) {
            for (String pair : raw.split("&")) {
                String[] kv = pair.split("=", 2);
                q.put(kv[0], kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
            }
        }
        return q.getOrDefault(key, "");
    }

    static void respond(HttpExchange ex, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/html");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
