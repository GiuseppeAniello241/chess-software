package chess.domain;

public record Piece(PieceType type, Color color) {

    // en FEN las blancas van en mayúscula y las negras en minúscula
    public static Piece of(char symbol) {
        Color color = Character.isUpperCase(symbol) ? Color.WHITE : Color.BLACK;
        return new Piece(PieceType.of(Character.toLowerCase(symbol)), color);
    }

    public char symbol() {
        return color == Color.WHITE ? Character.toUpperCase(type.symbol()) : type.symbol();
    }

    public boolean is(PieceType type, Color color) {
        return this.type == type && this.color == color;
    }
}
