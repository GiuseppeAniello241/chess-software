package chess.application.port.out;

import chess.domain.Game;
import chess.domain.Room;

public interface RoomNotifier {

    void playerJoined(Room room);

    void gameUpdated(Room room, Game game);
}
