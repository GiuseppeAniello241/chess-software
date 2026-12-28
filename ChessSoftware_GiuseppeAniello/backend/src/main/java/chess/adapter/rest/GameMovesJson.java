package chess.adapter.rest;

import chess.domain.Game;
import chess.domain.PlayedMove;

import java.util.List;
import java.util.stream.IntStream;

// Todas las jugadas con la posición que queda tras cada una, para poder repasar la partida
public record GameMovesJson(String start, List<PlayedMoveJson> moves) {

    static GameMovesJson from(Game game) {
        List<PlayedMoveJson> moves = IntStream.rangeClosed(1, game.moves().size())
                .mapToObj(ply -> playedMove(game, ply))
                .toList();
        return new GameMovesJson(game.positionAt(0).toFen(), moves);
    }

    private static PlayedMoveJson playedMove(Game game, int ply) {
        PlayedMove played = game.moves().get(ply - 1);
        return new PlayedMoveJson(
                played.move().from().toString(),
                played.move().to().toString(),
                played.playedAt().toString(),
                game.positionAt(ply).toFen());
    }

    public record PlayedMoveJson(String from, String to, String playedAt, String position) {
    }
}
