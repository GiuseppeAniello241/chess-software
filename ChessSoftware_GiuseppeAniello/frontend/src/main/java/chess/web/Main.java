package chess.web;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

// Solo sirve los ficheros de la página, el juego funciona en el navegador
public class Main {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(setting("CHESS_WEB_PORT", "8080"));
        String chessServer = setting("CHESS_SERVER", "http://localhost:7070");

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new StaticFileHandler("/web"));
        server.createContext("/config.json", new ConfigHandler(chessServer));
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Página en http://localhost:" + port);
    }

    private static String setting(String name, String defaultValue) {
        return System.getenv().getOrDefault(name, defaultValue);
    }
}
