package chess.adapter.rest;

import chess.domain.Move;

public record MoveJson(String from, String to) {

    static MoveJson from(Move move) {
        return new MoveJson(move.from().toString(), move.to().toString());
    }

    Move toMove() {
        return Move.of(from, to);
    }
}
