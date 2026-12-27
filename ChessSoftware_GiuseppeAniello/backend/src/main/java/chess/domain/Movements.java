package chess.domain;

import java.util.Map;

// Relaciona cada tipo de pieza con su forma de moverse
class Movements {

    private static final Map<PieceType, Movement> BY_TYPE = Map.of(
            PieceType.KING, new StepMovement(Direction.ALL),
            PieceType.QUEEN, new SlidingMovement(Direction.ALL),
            PieceType.ROOK, new SlidingMovement(Direction.STRAIGHT),
            PieceType.BISHOP, new SlidingMovement(Direction.DIAGONAL),
            PieceType.KNIGHT, new StepMovement(Direction.KNIGHT),
            PieceType.PAWN, new PawnMovement());

    private Movements() {
    }

    static Movement of(PieceType type) {
        return BY_TYPE.get(type);
    }
}
