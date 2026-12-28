package chess;

import java.nio.file.Path;
import java.util.Map;

public record Settings(int port, Path database, String webOrigin) {

    // se pueden cambiar con variables de entorno
    static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("CHESS_PORT", "7070")),
                Path.of(environment.getOrDefault("CHESS_DB", "data/chess.db")),
                environment.getOrDefault("CHESS_WEB_ORIGIN", "http://localhost:8080"));
    }
}
