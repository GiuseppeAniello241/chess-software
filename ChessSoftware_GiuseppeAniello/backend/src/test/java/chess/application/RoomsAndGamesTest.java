package chess.application;

import chess.application.port.out.GameRepository;
import chess.application.port.out.RoomNotifier;
import chess.application.port.out.RoomRepository;
import chess.application.port.out.UserRepository;
import chess.domain.ChessException;
import chess.domain.ErrorCode;
import chess.domain.Game;
import chess.domain.Move;
import chess.domain.Result;
import chess.domain.Room;
import chess.domain.RoomStatus;
import chess.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RoomsAndGamesTest {

    private final List<String> notices = new ArrayList<>();
    private RoomService rooms;
    private GameService games;
    private String ana;
    private String luis;

    // los repositorios en memoria sustituyen a la base de datos
    @BeforeEach
    void setUp() {
        UserRepository userRepository = new InMemoryUsers();
        RoomRepository roomRepository = new InMemoryRooms();
        GameRepository gameRepository = new InMemoryGames();
        RoomNotifier notifier = new RoomNotifier() {
            @Override
            public void playerJoined(Room room) {
                notices.add("joined");
            }

            @Override
            public void gameUpdated(Room room, Game game) {
                notices.add("updated");
            }
        };
        rooms = new RoomService(userRepository, roomRepository, gameRepository, () -> "ABCD", notifier);
        games = new GameService(userRepository, roomRepository, gameRepository, notifier);
        UserService users = new UserService(userRepository);
        ana = users.register("Ana").id();
        luis = users.register("Luis").id();
    }

    @Test
    void twoPlayersMeetInARoomAndPlay() {
        String gameId = startGame();
        games.play(ana, gameId, Move.of("e2", "e4"));
        games.play(luis, gameId, Move.of("e7", "e5"));

        assertEquals(2, games.byId(gameId).moves().size());
        assertEquals(List.of("joined", "updated", "updated"), notices);
    }

    @Test
    void resigningFinishesTheGameAndClosesTheRoom() {
        String gameId = startGame();
        games.resign(ana, gameId);

        assertEquals(Optional.of(Result.BLACK_WINS), games.byId(gameId).result());
        assertEquals(RoomStatus.CLOSED, rooms.byCode("ABCD").status());
        assertEquals(1, games.all().size());
    }

    @Test
    void wrongRequestsAreRejected() {
        String gameId = startGame();

        assertError(ErrorCode.NOT_YOUR_TURN, () -> games.play(luis, gameId, Move.of("e7", "e5")));
        assertError(ErrorCode.ILLEGAL_MOVE, () -> games.play(ana, gameId, Move.of("e2", "e5")));
        assertError(ErrorCode.GAME_NOT_FOUND, () -> games.byId("otra"));
        assertError(ErrorCode.ROOM_NOT_FOUND, () -> rooms.join(luis, "ZZZZ"));
        assertTrue(games.byId(gameId).moves().isEmpty());
    }

    private String startGame() {
        Room room = rooms.create(ana);
        return rooms.join(luis, room.code()).gameId().orElseThrow();
    }

    private void assertError(ErrorCode expected, Runnable action) {
        assertEquals(expected, assertThrows(ChessException.class, action::run).code());
    }

    private static class InMemoryUsers implements UserRepository {
        private final Map<String, User> users = new LinkedHashMap<>();

        @Override
        public void save(User user) {
            users.put(user.id(), user);
        }

        @Override
        public Optional<User> find(String id) {
            return Optional.ofNullable(users.get(id));
        }
    }

    private static class InMemoryRooms implements RoomRepository {
        private final Map<String, Room> rooms = new LinkedHashMap<>();

        @Override
        public void save(Room room) {
            rooms.put(room.code(), room);
        }

        @Override
        public Optional<Room> find(String code) {
            return Optional.ofNullable(rooms.get(code));
        }

        @Override
        public Optional<Room> findByGame(String gameId) {
            return rooms.values().stream()
                    .filter(room -> room.gameId().equals(Optional.of(gameId)))
                    .findFirst();
        }

        @Override
        public List<Room> findWaiting() {
            return rooms.values().stream().filter(room -> room.status() == RoomStatus.WAITING).toList();
        }
    }

    private static class InMemoryGames implements GameRepository {
        private final Map<String, Game> games = new LinkedHashMap<>();

        @Override
        public void save(Game game) {
            games.put(game.id(), game);
        }

        @Override
        public Optional<Game> find(String id) {
            return Optional.ofNullable(games.get(id));
        }

        @Override
        public List<Game> findAll() {
            return List.copyOf(games.values());
        }
    }
}
