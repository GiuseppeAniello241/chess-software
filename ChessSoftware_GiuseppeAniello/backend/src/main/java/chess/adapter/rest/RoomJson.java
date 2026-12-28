package chess.adapter.rest;

import chess.domain.Room;
import chess.domain.User;

// No incluye los identificadores de los usuarios, solo sus nombres
public record RoomJson(String code, String host, String guest, String status, String start, String gameId) {

    public static RoomJson from(Room room) {
        return new RoomJson(
                room.code(),
                room.host().name(),
                room.guest().map(User::name).orElse(null),
                room.status().name(),
                room.start().toFen(),
                room.gameId().orElse(null));
    }
}
