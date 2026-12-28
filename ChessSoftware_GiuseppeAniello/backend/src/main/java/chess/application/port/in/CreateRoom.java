package chess.application.port.in;

import chess.domain.Room;

public interface CreateRoom {

    Room create(String userId);
}
