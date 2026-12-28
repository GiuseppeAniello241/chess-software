package chess.domain;

import java.time.Instant;
import java.util.Optional;

public class Room {

    private final String code;
    private final User host;
    private final Position start;
    private User guest;
    private String gameId;
    private RoomStatus status = RoomStatus.WAITING;

    public Room(String code, User host, Position start) {
        this.code = code;
        this.host = host;
        this.start = start;
    }

    // para reconstruir una sala guardada
    public Room(String code, User host, Position start, User guest, String gameId, RoomStatus status) {
        this(code, host, start);
        this.guest = guest;
        this.gameId = gameId;
        this.status = status;
    }

    // al entrar el segundo jugador empieza la partida, quien creó la sala lleva blancas
    public Game join(User user, String gameId, Instant when) {
        if (user.equals(host) || user.equals(guest))
            throw new ChessException(ErrorCode.ALREADY_IN_ROOM, "Ya estás en esta sala");
        if (status != RoomStatus.WAITING)
            throw new ChessException(ErrorCode.ROOM_FULL, "La sala está completa");
        this.guest = user;
        this.gameId = gameId;
        this.status = RoomStatus.PLAYING;
        return new Game(gameId, host, guest, start, when);
    }

    public boolean hasPlayer(String userId) {
        return host.id().equals(userId) || guest != null && guest.id().equals(userId);
    }

    public void close() {
        status = RoomStatus.CLOSED;
    }

    public String code() {
        return code;
    }

    public User host() {
        return host;
    }

    public Optional<User> guest() {
        return Optional.ofNullable(guest);
    }

    public Position start() {
        return start;
    }

    public Optional<String> gameId() {
        return Optional.ofNullable(gameId);
    }

    public RoomStatus status() {
        return status;
    }
}
