package chess.application.port.in;

import chess.domain.Room;

public interface JoinRoom {

    Room join(String userId, String code);
}
