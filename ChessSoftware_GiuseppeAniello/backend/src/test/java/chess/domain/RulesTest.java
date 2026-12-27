package chess.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RulesTest {

    @Test
    void playsALegalMove() {
        Position position = Position.initial().play(Move.of("e2", "e4"));

        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b - - 0 1", position.toFen());
    }

    @Test
    void rejectsIllegalMoves() {
        Position position = Position.initial();

        assertThrows(IllegalMoveException.class, () -> position.play(Move.of("e2", "e5")));
        assertThrows(IllegalMoveException.class, () -> position.play(Move.of("e7", "e5")));
        assertThrows(IllegalMoveException.class, () -> position.play(Move.of("e4", "e5")));
    }

    @Test
    void kingCannotBeLeftInCheck() {
        // el alfil de e2 tapa la torre negra, así que no puede moverse
        Position position = Position.fromFen("4r1k1/8/8/8/8/8/4B3/4K3 w - - 0 1");

        assertFalse(position.isCheck());
        assertThrows(IllegalMoveException.class, () -> position.play(Move.of("e2", "d3")));
    }
}
