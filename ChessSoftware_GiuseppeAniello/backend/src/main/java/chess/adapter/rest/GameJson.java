package chess.adapter.rest;

import chess.domain.Game;
import chess.domain.GameStatus;
import chess.domain.Position;
import chess.domain.Reason;
import chess.domain.Result;

import java.util.List;

public record GameJson(String id, String white, String black, String position, String turn, boolean check,
                       String status, String result, String reason, MoveJson lastMove, List<MoveJson> legalMoves) {

    public static GameJson from(Game game) {
        Position position = game.position();
        return new GameJson(
                game.id(),
                game.white().name(),
                game.black().name(),
                position.toFen(),
                position.turn().name(),
                position.isCheck(),
                game.status().name(),
                game.result().map(Result::name).orElse(null),
                game.reason().map(Reason::name).orElse(null),
                game.moves().isEmpty() ? null : MoveJson.from(game.moves().getLast().move()),
                legalMoves(game));
    }

    private static List<MoveJson> legalMoves(Game game) {
        if (game.status() == GameStatus.FINISHED) return List.of();
        return game.position().legalMoves().stream().map(MoveJson::from).toList();
    }
}
