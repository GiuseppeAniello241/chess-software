package chess.adapter.sqlite;

import chess.application.port.out.RoomRepository;
import chess.domain.Position;
import chess.domain.Room;
import chess.domain.RoomStatus;
import chess.domain.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SqliteRoomRepository implements RoomRepository {

    private static final String SELECT = """
            SELECT rooms.*, host.name AS host_name, guest.name AS guest_name
            FROM rooms
            JOIN users host ON host.id = rooms.host_id
            LEFT JOIN users guest ON guest.id = rooms.guest_id
            """;

    private final Database database;

    public SqliteRoomRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(Room room) {
        database.update("""
                        INSERT INTO rooms (code, host_id, guest_id, status, start_fen, game_id)
                        VALUES (?, ?, ?, ?, ?, ?)
                        ON CONFLICT (code) DO UPDATE SET
                            guest_id = excluded.guest_id, status = excluded.status, game_id = excluded.game_id
                        """,
                room.code(),
                room.host().id(),
                room.guest().map(User::id).orElse(null),
                room.status().name(),
                room.start().toFen(),
                room.gameId().orElse(null));
    }

    @Override
    public Optional<Room> find(String code) {
        return database.query(SELECT + "WHERE code = ?", this::readRoom, code).stream().findFirst();
    }

    @Override
    public Optional<Room> findByGame(String gameId) {
        return database.query(SELECT + "WHERE game_id = ?", this::readRoom, gameId).stream().findFirst();
    }

    @Override
    public List<Room> findWaiting() {
        return database.query(SELECT + "WHERE status = ? ORDER BY rooms.rowid", this::readRoom, RoomStatus.WAITING.name());
    }

    private Room readRoom(ResultSet row) throws SQLException {
        String guestId = row.getString("guest_id");
        return new Room(
                row.getString("code"),
                new User(row.getString("host_id"), row.getString("host_name")),
                Position.fromFen(row.getString("start_fen")),
                guestId == null ? null : new User(guestId, row.getString("guest_name")),
                row.getString("game_id"),
                RoomStatus.valueOf(row.getString("status")));
    }
}
