package chess.adapter.sqlite;

import chess.application.port.out.GameRepository;
import chess.domain.Color;
import chess.domain.Game;
import chess.domain.Move;
import chess.domain.PlayedMove;
import chess.domain.Position;
import chess.domain.Reason;
import chess.domain.Result;
import chess.domain.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class SqliteGameRepository implements GameRepository {

    private static final String SELECT = """
            SELECT games.*, white.name AS white_name, black.name AS black_name
            FROM games
            JOIN users white ON white.id = games.white_id
            JOIN users black ON black.id = games.black_id
            """;

    private final Database database;

    public SqliteGameRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(Game game) {
        saveNewMoves(game);
        database.update("""
                        INSERT INTO games (id, white_id, black_id, start_fen, status, result, reason, started_at, finished_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT (id) DO UPDATE SET
                            status = excluded.status, result = excluded.result,
                            reason = excluded.reason, finished_at = excluded.finished_at
                        """,
                game.id(),
                game.white().id(),
                game.black().id(),
                game.positionAt(0).toFen(),
                game.status().name(),
                game.result().map(Result::name).orElse(null),
                game.reason().map(Reason::name).orElse(null),
                game.startedAt().toString(),
                game.finishedAt().map(Instant::toString).orElse(null));
    }

    @Override
    public Optional<Game> find(String id) {
        return database.query(SELECT + "WHERE games.id = ?", this::readGame, id).stream().findFirst();
    }

    @Override
    public List<Game> findAll() {
        return database.query(SELECT + "ORDER BY games.started_at DESC", this::readGame);
    }

    private void saveNewMoves(Game game) {
        List<PlayedMove> moves = game.moves();
        for (int i = movesOf(game.id()).size(); i < moves.size(); i++) {
            PlayedMove played = moves.get(i);
            database.update("INSERT INTO moves (game_id, ply, from_square, to_square, played_at) VALUES (?, ?, ?, ?, ?)",
                    game.id(), i + 1,
                    played.move().from().toString(), played.move().to().toString(),
                    played.playedAt().toString());
        }
    }

    private List<PlayedMove> movesOf(String gameId) {
        return database.query("SELECT * FROM moves WHERE game_id = ? ORDER BY ply",
                row -> new PlayedMove(
                        Move.of(row.getString("from_square"), row.getString("to_square")),
                        Instant.parse(row.getString("played_at"))),
                gameId);
    }

    // el tablero no se guarda, se vuelven a hacer las jugadas desde el principio
    private Game readGame(ResultSet row) throws SQLException {
        User white = new User(row.getString("white_id"), row.getString("white_name"));
        User black = new User(row.getString("black_id"), row.getString("black_name"));
        Game game = new Game(row.getString("id"), white, black,
                Position.fromFen(row.getString("start_fen")),
                Instant.parse(row.getString("started_at")));
        for (PlayedMove played : movesOf(game.id())) {
            User player = game.position().turn() == Color.WHITE ? white : black;
            game.play(player, played.move(), played.playedAt());
        }
        if (Reason.RESIGNATION.name().equals(row.getString("reason"))) {
            User loser = Result.WHITE_WINS.name().equals(row.getString("result")) ? black : white;
            game.resign(loser, Instant.parse(row.getString("finished_at")));
        }
        return game;
    }
}
