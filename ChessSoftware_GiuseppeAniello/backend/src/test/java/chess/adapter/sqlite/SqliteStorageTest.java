package chess.adapter.sqlite;

import chess.domain.Game;
import chess.domain.Move;
import chess.domain.Position;
import chess.domain.Reason;
import chess.domain.Result;
import chess.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SqliteStorageTest {

    @TempDir
    Path folder;

    @Test
    void gamesAreKeptWhenTheDatabaseIsOpenedAgain() {
        User ana = new User("1", "Ana");
        User luis = new User("2", "Luis");
        Game game = new Game("g1", ana, luis, Position.initial(), Instant.now());
        saveUsersAndGame(ana, luis, game);

        game.play(ana, Move.of("e2", "e4"), Instant.now());
        open().save(game);
        game.play(luis, Move.of("e7", "e5"), Instant.now());
        game.resign(luis, Instant.now());
        open().save(game);

        Game saved = open().find("g1").orElseThrow();
        assertEquals(game.moves(), saved.moves());
        assertEquals(game.position().toFen(), saved.position().toFen());
        assertEquals(Optional.of(Result.WHITE_WINS), saved.result());
        assertEquals(Optional.of(Reason.RESIGNATION), saved.reason());
        assertEquals(1, open().findAll().size());
    }

    private void saveUsersAndGame(User white, User black, Game game) {
        SqliteUserRepository users = new SqliteUserRepository(database());
        users.save(white);
        users.save(black);
        open().save(game);
    }

    // cada llamada abre el fichero de nuevo, como al reiniciar el servidor
    private SqliteGameRepository open() {
        return new SqliteGameRepository(database());
    }

    private Database database() {
        return new Database(folder.resolve("chess.db"));
    }
}
