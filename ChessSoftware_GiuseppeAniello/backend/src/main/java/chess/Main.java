package chess;

import chess.adapter.random.RandomCodeGenerator;
import chess.adapter.rest.ErrorHandler;
import chess.adapter.rest.GameRoutes;
import chess.adapter.rest.RoomRoutes;
import chess.adapter.rest.UserRoutes;
import chess.adapter.sqlite.Database;
import chess.adapter.sqlite.SqliteGameRepository;
import chess.adapter.sqlite.SqliteRoomRepository;
import chess.adapter.sqlite.SqliteUserRepository;
import chess.adapter.websocket.WebSocketNotifier;
import chess.application.GameService;
import chess.application.RoomService;
import chess.application.UserService;
import chess.application.port.out.GameRepository;
import chess.application.port.out.RoomRepository;
import chess.application.port.out.UserRepository;
import io.javalin.Javalin;

public class Main {

    public static void main(String[] args) {
        Settings settings = Settings.from(System.getenv());

        Database database = new Database(settings.database());
        UserRepository users = new SqliteUserRepository(database);
        RoomRepository rooms = new SqliteRoomRepository(database);
        GameRepository games = new SqliteGameRepository(database);
        WebSocketNotifier notifier = new WebSocketNotifier();

        UserService userService = new UserService(users);
        RoomService roomService = new RoomService(users, rooms, games, new RandomCodeGenerator(), notifier);
        GameService gameService = new GameService(users, rooms, games, notifier);

        Javalin.create(config -> {
            config.startup.showJavalinBanner = false;
            // la página está en otro puerto y el navegador pide permiso para llamar aquí
            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> rule.allowHost(settings.webOrigin())));
            new UserRoutes(userService).addTo(config);
            new RoomRoutes(roomService, roomService, roomService).addTo(config);
            new GameRoutes(gameService, gameService, gameService).addTo(config);
            new ErrorHandler().addTo(config);
            notifier.addTo(config, roomService);
        }).start(settings.port());
        System.out.println("Servidor en http://localhost:" + settings.port());
    }
}
