package chess.application.port.in;

import chess.domain.Game;
import chess.domain.Move;

public interface PlayMove {

    Game play(String userId, String gameId, Move move);
}
