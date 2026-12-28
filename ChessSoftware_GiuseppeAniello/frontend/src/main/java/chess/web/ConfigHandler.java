package chess.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

// Indica a la página en qué dirección está el servidor
public class ConfigHandler implements HttpHandler {

    private final byte[] content;

    public ConfigHandler(String chessServer) {
        this.content = "{\"server\": \"%s\"}".formatted(chessServer).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, content.length);
            exchange.getResponseBody().write(content);
        }
    }
}
