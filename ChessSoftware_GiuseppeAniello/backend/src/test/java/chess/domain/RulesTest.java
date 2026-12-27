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

    @Test
    void detectsCheckmate() {
        Position position = Position.fromFen("4R1k1/5ppp/8/8/8/8/8/6K1 b - - 0 1");

        assertTrue(position.isCheckmate());
        assertFalse(position.isStalemate());
    }

    @Test
    void detectsStalemate() {
        Position position = Position.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1");

        assertTrue(position.isStalemate());
        assertFalse(position.isCheckmate());
    }

    @Test
    void pawnBecomesQueen() {
        Position position = Position.fromFen("8/P3k3/8/8/8/8/8/4K3 w - - 0 1").play(Move.of("a7", "a8"));

        assertEquals("Q7/4k3/8/8/8/8/8/4K3 b - - 0 1", position.toFen());
    }

    @Test
    void playsAShortGameUntilCheckmate() {
        Position position = Position.initial()
                .play(Move.of("f2", "f3"))
                .play(Move.of("e7", "e5"))
                .play(Move.of("g2", "g4"))
                .play(Move.of("d8", "h4"));

        assertTrue(position.isCheckmate());
    }
}
