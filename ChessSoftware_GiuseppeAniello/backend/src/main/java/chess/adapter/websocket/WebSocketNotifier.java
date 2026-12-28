package chess.adapter.websocket;

import chess.adapter.rest.GameJson;
import chess.adapter.rest.RoomJson;
import chess.application.port.in.FindRooms;
import chess.application.port.out.RoomNotifier;
import chess.domain.ChessException;
import chess.domain.Game;
import chess.domain.Room;
import io.javalin.config.JavalinConfig;
import io.javalin.websocket.WsConnectContext;
import io.javalin.websocket.WsContext;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Envía los avisos de cada sala a los jugadores que la tienen abierta
public class WebSocketNotifier implements RoomNotifier {

    private static final int NOT_ALLOWED = 1008;

    private final Map<String, Connection> connections = new ConcurrentHashMap<>();

    public void addTo(JavalinConfig config, FindRooms findRooms) {
        config.routes.ws("/rooms/{code}/events", ws -> {
            ws.onConnect(ctx -> connect(ctx, findRooms));
            ws.onClose(ctx -> disconnect(ctx.sessionId()));
        });
    }

    @Override
    public void playerJoined(Room room) {
        send(room.code(), "PLAYER_JOINED", RoomJson.from(room));
    }

    @Override
    public void gameUpdated(Room room, Game game) {
        send(room.code(), "GAME_UPDATED", GameJson.from(game));
    }

    private void connect(WsConnectContext ctx, FindRooms findRooms) {
        String code = ctx.pathParam("code");
        String userId = ctx.queryParam("userId");
        if (!isPlayer(findRooms, code, userId)) {
            ctx.closeSession(NOT_ALLOWED, "No juegas en esta sala");
            return;
        }
        // sin estos pings la conexión se corta si nadie mueve en un rato
        ctx.enableAutomaticPings();
        Connection connection = new Connection(code, userId, ctx);
        connections.put(ctx.sessionId(), connection);
        if (rivalIsConnected(connection)) connection.send("PLAYER_CONNECTION", new ConnectionJson(true));
        sendToRival(connection, new ConnectionJson(true));
    }

    private void disconnect(String sessionId) {
        Connection connection = connections.remove(sessionId);
        if (connection == null) return;
        // puede tener la sala abierta en otra pestaña
        if (connections.values().stream().noneMatch(connection::isSamePlayer))
            sendToRival(connection, new ConnectionJson(false));
    }

    private boolean isPlayer(FindRooms findRooms, String code, String userId) {
        try {
            return findRooms.byCode(code).hasPlayer(userId);
        } catch (ChessException e) {
            return false;
        }
    }

    private boolean rivalIsConnected(Connection connection) {
        return connections.values().stream().anyMatch(connection::isRival);
    }

    private void sendToRival(Connection connection, ConnectionJson data) {
        send(connections.values().stream().filter(connection::isRival).toList(), "PLAYER_CONNECTION", data);
    }

    private void send(String code, String type, Object data) {
        send(connections.values().stream().filter(connection -> connection.code().equals(code)).toList(), type, data);
    }

    private void send(Collection<Connection> receivers, String type, Object data) {
        receivers.forEach(connection -> connection.send(type, data));
    }

    private record Connection(String code, String userId, WsContext ctx) {

        boolean isSamePlayer(Connection other) {
            return code.equals(other.code) && userId.equals(other.userId);
        }

        boolean isRival(Connection other) {
            return code.equals(other.code) && !userId.equals(other.userId);
        }

        void send(String type, Object data) {
            if (ctx.session.isOpen()) ctx.send(new Event(type, data));
        }
    }

    private record Event(String type, Object data) {
    }

    private record ConnectionJson(boolean connected) {
    }
}
