package chess.adapter.rest;

import chess.application.port.in.CreateRoom;
import chess.application.port.in.FindRooms;
import chess.application.port.in.JoinRoom;
import chess.domain.Room;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

public class RoomRoutes {

    private final CreateRoom createRoom;
    private final JoinRoom joinRoom;
    private final FindRooms findRooms;

    public RoomRoutes(CreateRoom createRoom, JoinRoom joinRoom, FindRooms findRooms) {
        this.createRoom = createRoom;
        this.joinRoom = joinRoom;
        this.findRooms = findRooms;
    }

    public void addTo(JavalinConfig config) {
        config.routes.get("/rooms", ctx -> ctx.json(findRooms.waiting().stream().map(RoomJson::from).toList()));
        config.routes.post("/rooms", this::create);
        config.routes.get("/rooms/{code}", ctx -> ctx.json(RoomJson.from(findRooms.byCode(ctx.pathParam("code")))));
        config.routes.post("/rooms/{code}/players", this::join);
    }

    private void create(Context ctx) {
        ctx.status(HttpStatus.CREATED).json(RoomJson.from(createdRoom(ctx)));
    }

    // sin datos la sala empieza desde el principio
    private Room createdRoom(Context ctx) {
        String userId = Requests.userId(ctx);
        if (ctx.body().isBlank()) return createRoom.create(userId);
        StartingPoint from = Requests.body(ctx, NewRoom.class).from();
        if (from == null || from.gameId() == null || from.ply() == null)
            throw new IllegalArgumentException("Falta la partida o la jugada desde la que empezar");
        return createRoom.createFrom(userId, from.gameId(), from.ply());
    }

    private void join(Context ctx) {
        ctx.json(RoomJson.from(joinRoom.join(Requests.userId(ctx), ctx.pathParam("code"))));
    }

    private record NewRoom(StartingPoint from) {
    }

    private record StartingPoint(String gameId, Integer ply) {
    }
}
