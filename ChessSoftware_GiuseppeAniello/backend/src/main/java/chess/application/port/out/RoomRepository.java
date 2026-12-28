package chess.application.port.out;

import chess.domain.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    void save(Room room);

    Optional<Room> find(String code);

    Optional<Room> findByGame(String gameId);

    List<Room> findWaiting();
}
