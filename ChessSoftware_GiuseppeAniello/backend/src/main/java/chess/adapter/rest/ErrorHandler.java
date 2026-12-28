package chess.adapter.rest;

import chess.domain.ChessException;
import chess.domain.ErrorCode;
import com.fasterxml.jackson.core.JacksonException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Traduce los errores de la aplicación a respuestas HTTP
public class ErrorHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ErrorHandler.class);

    public void addTo(JavalinConfig config) {
        config.routes.exception(ChessException.class,
                (e, ctx) -> respond(ctx, statusOf(e.code()), e.code().name(), e.getMessage()));
        config.routes.exception(IllegalArgumentException.class,
                (e, ctx) -> respond(ctx, HttpStatus.BAD_REQUEST, "INVALID_REQUEST", e.getMessage()));
        config.routes.exception(JacksonException.class,
                (e, ctx) -> respond(ctx, HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "El JSON no es correcto"));
        config.routes.exception(Exception.class, (e, ctx) -> {
            LOG.error("Error inesperado", e);
            respond(ctx, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Error inesperado en el servidor");
        });
    }

    private static HttpStatus statusOf(ErrorCode code) {
        return switch (code) {
            case UNKNOWN_USER -> HttpStatus.UNAUTHORIZED;
            case NOT_A_PLAYER -> HttpStatus.FORBIDDEN;
            case ROOM_NOT_FOUND, GAME_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case ROOM_FULL, ALREADY_IN_ROOM, NOT_YOUR_TURN, GAME_FINISHED -> HttpStatus.CONFLICT;
            case ILLEGAL_MOVE -> HttpStatus.UNPROCESSABLE_CONTENT;
        };
    }

    private static void respond(Context ctx, HttpStatus status, String error, String message) {
        ctx.status(status).json(new ErrorJson(error, message));
    }

    record ErrorJson(String error, String message) {
    }
}
