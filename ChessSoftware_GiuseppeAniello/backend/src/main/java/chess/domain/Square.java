package chess.domain;

import java.util.Optional;

// file es la columna (a-h) y rank la fila (1-8), las dos empezando en 0
public record Square(int file, int rank) {

    public Square {
        if (!isInside(file, rank)) throw new IllegalArgumentException("Casilla fuera del tablero");
    }

    public static Square of(String name) {
        if (name == null || !name.matches("[a-h][1-8]"))
            throw new IllegalArgumentException("Casilla incorrecta: " + name);
        return new Square(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    public Optional<Square> offset(int files, int ranks) {
        return isInside(file + files, rank + ranks)
                ? Optional.of(new Square(file + files, rank + ranks))
                : Optional.empty();
    }

    private static boolean isInside(int file, int rank) {
        return file >= 0 && file < 8 && rank >= 0 && rank < 8;
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }
}
