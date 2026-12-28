package chess.application;

import chess.application.port.in.CreateRoom;
import chess.application.port.in.FindRooms;
import chess.application.port.in.JoinRoom;
import chess.application.port.out.GameRepository;
import chess.application.port.out.RoomCodeGenerator;
import chess.application.port.out.RoomNotifier;
import chess.application.port.out.RoomRepository;
import chess.application.port.out.UserRepository;
import chess.domain.ChessException;
import chess.domain.ErrorCode;
import chess.domain.Game;
import chess.domain.Position;
import chess.domain.Room;
import chess.domain.User;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class RoomService implements CreateRoom, JoinRoom, FindRooms {

    private final UserRepository users;
    private final RoomRepository rooms;
    private final GameRepository games;
    private final RoomCodeGenerator codes;
    private final RoomNotifier notifier;

    public RoomService(UserRepository users, RoomRepository rooms, GameRepository games,
                       RoomCodeGenerator codes, RoomNotifier notifier) {
        this.users = users;
        this.rooms = rooms;
        this.games = games;
        this.codes = codes;
        this.notifier = notifier;
    }

    @Override
    public synchronized Room create(String userId) {
        return create(userWith(userId), Position.initial());
    }

    @Override
    public synchronized Room createFrom(String userId, String gameId, int ply) {
        User host = userWith(userId);
        Game game = games.find(gameId)
                .orElseThrow(() -> new ChessException(ErrorCode.GAME_NOT_FOUND, "No existe la partida " + gameId));
        Position start = game.positionAt(ply);
        if (start.legalMoves().isEmpty())
            throw new IllegalArgumentException("En esa posición la partida ya ha terminado");
        return create(host, start);
    }

    private Room create(User host, Position start) {
        Room room = new Room(unusedCode(), host, start);
        rooms.save(room);
        return room;
    }

    // synchronized para que dos personas no entren a la vez en la misma sala
    @Override
    public synchronized Room join(String userId, String code) {
        User user = userWith(userId);
        Room room = byCode(code);
        Game game = room.join(user, UUID.randomUUID().toString(), Instant.now());
        games.save(game);
        rooms.save(room);
        notifier.playerJoined(room);
        return room;
    }

    @Override
    public List<Room> waiting() {
        return rooms.findWaiting();
    }

    @Override
    public Room byCode(String code) {
        return rooms.find(code)
                .orElseThrow(() -> new ChessException(ErrorCode.ROOM_NOT_FOUND, "No existe la sala " + code));
    }

    private User userWith(String id) {
        return users.find(id)
                .orElseThrow(() -> new ChessException(ErrorCode.UNKNOWN_USER, "Usuario no registrado"));
    }

    private String unusedCode() {
        String code = codes.next();
        while (rooms.find(code).isPresent()) code = codes.next();
        return code;
    }
}
