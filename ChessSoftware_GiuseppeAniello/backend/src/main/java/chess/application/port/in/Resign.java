package chess.application.port.in;

import chess.domain.Game;

public interface Resign {

    Game resign(String userId, String gameId);
}
