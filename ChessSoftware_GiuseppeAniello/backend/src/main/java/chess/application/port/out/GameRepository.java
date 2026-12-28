package chess.application.port.out;

import chess.domain.Game;

import java.util.List;
import java.util.Optional;

public interface GameRepository {

    void save(Game game);

    Optional<Game> find(String id);

    List<Game> findAll();
}
