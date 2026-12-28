package chess.adapter.rest;

import chess.application.port.in.FindGames;
import chess.application.port.in.PlayMove;
import chess.application.port.in.Resign;
import chess.domain.Game;
import chess.domain.Move;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

public class GameRoutes {

    private final FindGames findGames;
    private final PlayMove playMove;
    private final Resign resign;

    public GameRoutes(FindGames findGames, PlayMove playMove, Resign resign) {
        this.findGames = findGames;
        this.playMove = playMove;
        this.resign = resign;
    }

    public void addTo(JavalinConfig config) {
        config.routes.get("/games", ctx -> ctx.json(findGames.all().stream().map(GameSummaryJson::from).toList()));
        config.routes.get("/games/{id}", ctx -> ctx.json(GameJson.from(findGame(ctx))));
        config.routes.get("/games/{id}/moves", ctx -> ctx.json(GameMovesJson.from(findGame(ctx))));
        config.routes.post("/games/{id}/moves", this::play);
        config.routes.post("/games/{id}/resignation", this::resign);
    }

    private Game findGame(Context ctx) {
        return findGames.byId(ctx.pathParam("id"));
    }

    private void play(Context ctx) {
        Move move = Requests.body(ctx, MoveJson.class).toMove();
        Game game = playMove.play(Requests.userId(ctx), ctx.pathParam("id"), move);
        ctx.status(HttpStatus.CREATED).json(GameJson.from(game));
    }

    private void resign(Context ctx) {
        ctx.json(GameJson.from(resign.resign(Requests.userId(ctx), ctx.pathParam("id"))));
    }
}
