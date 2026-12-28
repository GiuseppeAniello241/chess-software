package chess.application.port.in;

import chess.domain.Game;

import java.util.List;

public interface FindGames {

    List<Game> all();

    Game byId(String gameId);
}
