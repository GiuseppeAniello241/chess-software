package chess.application;

import chess.application.port.in.FindGames;
import chess.application.port.in.PlayMove;
import chess.application.port.in.Resign;
import chess.application.port.out.GameRepository;
import chess.application.port.out.RoomNotifier;
import chess.application.port.out.RoomRepository;
import chess.application.port.out.UserRepository;
import chess.domain.ChessException;
import chess.domain.ErrorCode;
import chess.domain.Game;
import chess.domain.GameStatus;
import chess.domain.Move;
import chess.domain.Room;
import chess.domain.User;

import java.time.Instant;
import java.util.List;

public class GameService implements PlayMove, Resign, FindGames {

    private final UserRepository users;
    private final RoomRepository rooms;
    private final GameRepository games;
    private final RoomNotifier notifier;

    public GameService(UserRepository users, RoomRepository rooms, GameRepository games, RoomNotifier notifier) {
        this.users = users;
        this.rooms = rooms;
        this.games = games;
        this.notifier = notifier;
    }

    // synchronized para que las jugadas se procesen de una en una
    @Override
    public synchronized Game play(String userId, String gameId, Move move) {
        User user = userWith(userId);
        Game game = byId(gameId);
        game.play(user, move, Instant.now());
        return saveAndNotify(game);
    }

    @Override
    public synchronized Game resign(String userId, String gameId) {
        User user = userWith(userId);
        Game game = byId(gameId);
        game.resign(user, Instant.now());
        return saveAndNotify(game);
    }

    @Override
    public List<Game> all() {
        return games.findAll();
    }

    @Override
    public Game byId(String gameId) {
        return games.find(gameId)
                .orElseThrow(() -> new ChessException(ErrorCode.GAME_NOT_FOUND, "No existe la partida " + gameId));
    }

    // primero se guarda y después se avisa, así nadie recibe una jugada que no existe
    private Game saveAndNotify(Game game) {
        games.save(game);
        Room room = rooms.findByGame(game.id()).orElseThrow();
        if (game.status() == GameStatus.FINISHED) {
            room.close();
            rooms.save(room);
        }
        notifier.gameUpdated(room, game);
        return game;
    }

    private User userWith(String id) {
        return users.find(id)
                .orElseThrow(() -> new ChessException(ErrorCode.UNKNOWN_USER, "Usuario no registrado"));
    }
}
