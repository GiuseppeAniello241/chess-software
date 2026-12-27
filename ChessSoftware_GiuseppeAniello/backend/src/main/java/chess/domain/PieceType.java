package chess.domain;

import java.util.Arrays;

public enum PieceType {
    KING('k'), QUEEN('q'), ROOK('r'), BISHOP('b'), KNIGHT('n'), PAWN('p');

    private final char symbol;

    PieceType(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    public static PieceType of(char symbol) {
        return Arrays.stream(values())
                .filter(type -> type.symbol == symbol)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pieza desconocida: " + symbol));
    }
}
