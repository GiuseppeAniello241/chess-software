package chess.domain;

import java.util.HashMap;
import java.util.Map;

// Lee y escribe posiciones en FEN, la notación estándar.
// Los campos de enroque y captura al paso van siempre vacíos porque esas reglas no están incluidas.
class Fen {

    private static final String UNUSED_FIELDS = "- - 0 1";

    private Fen() {
    }

    static Position parse(String fen) {
        String[] fields = fen == null ? new String[0] : fen.split(" ", 3);
        if (fields.length != 3 || !fields[2].equals(UNUSED_FIELDS))
            throw new IllegalArgumentException("Posición incorrecta: " + fen);
        return new Position(parsePieces(fields[0]), parseTurn(fields[1]));
    }

    static String format(Position position) {
        String turn = position.turn() == Color.WHITE ? "w" : "b";
        return formatPieces(position) + " " + turn + " " + UNUSED_FIELDS;
    }

    private static Map<Square, Piece> parsePieces(String text) {
        String[] rows = text.split("/", -1);
        if (rows.length != 8) throw new IllegalArgumentException("El tablero debe tener 8 filas");
        Map<Square, Piece> pieces = new HashMap<>();
        // la primera fila del texto es la 8
        for (int i = 0; i < 8; i++) parseRow(rows[i], 7 - i, pieces);
        requireOneKing(pieces, Color.WHITE);
        requireOneKing(pieces, Color.BLACK);
        return pieces;
    }

    private static void parseRow(String row, int rank, Map<Square, Piece> pieces) {
        int file = 0;
        for (char symbol : row.toCharArray()) {
            // un número indica cuántas casillas vacías hay seguidas
            if (symbol >= '1' && symbol <= '8') file += symbol - '0';
            else pieces.put(new Square(file++, rank), Piece.of(symbol));
        }
        if (file != 8) throw new IllegalArgumentException("Fila incorrecta: " + row);
    }

    private static void requireOneKing(Map<Square, Piece> pieces, Color color) {
        long kings = pieces.values().stream().filter(piece -> piece.is(PieceType.KING, color)).count();
        if (kings != 1) throw new IllegalArgumentException("Tiene que haber un rey de cada color");
    }

    private static Color parseTurn(String text) {
        return switch (text) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException("Turno incorrecto: " + text);
        };
    }

    private static String formatPieces(Position position) {
        StringBuilder text = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            text.append(formatRow(position, rank));
            if (rank > 0) text.append('/');
        }
        return text.toString();
    }

    private static String formatRow(Position position, int rank) {
        StringBuilder row = new StringBuilder();
        int empty = 0;
        for (int file = 0; file < 8; file++) {
            Piece piece = position.pieceAt(new Square(file, rank)).orElse(null);
            if (piece == null) {
                empty++;
                continue;
            }
            if (empty > 0) row.append(empty);
            empty = 0;
            row.append(piece.symbol());
        }
        if (empty > 0) row.append(empty);
        return row.toString();
    }
}
