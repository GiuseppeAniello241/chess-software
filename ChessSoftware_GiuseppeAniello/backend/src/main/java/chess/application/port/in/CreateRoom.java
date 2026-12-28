package chess.application.port.in;

import chess.domain.Room;

public interface CreateRoom {

    Room create(String userId);

    // la partida nueva empieza en la posición que tenía otra después de tantas jugadas
    Room createFrom(String userId, String gameId, int ply);
}
