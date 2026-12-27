package chess.domain;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class Position {

    private static final String INITIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w - - 0 1";

    private final Map<Square, Piece> pieces;
    private final Color turn;

    // se copia el mapa para que la posición no cambie desde fuera
    Position(Map<Square, Piece> pieces, Color turn) {
        this.pieces = Map.copyOf(pieces);
        this.turn = turn;
    }

    public static Position initial() {
        return fromFen(INITIAL);
    }

    public static Position fromFen(String fen) {
        return Fen.parse(fen);
    }

    public String toFen() {
        return Fen.format(this);
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    boolean isEmpty(Square square) {
        return !pieces.containsKey(square);
    }

    boolean areRivals(Square one, Square other) {
        return !isEmpty(one) && !isEmpty(other) && pieces.get(one).color() != pieces.get(other).color();
    }

    public Color turn() {
        return turn;
    }

    public boolean isCheck() {
        return isInCheck(turn);
    }

    public boolean isCheckmate() {
        return isCheck() && legalMoves().isEmpty();
    }

    // rey ahogado: no hay jaque pero tampoco jugadas posibles
    public boolean isStalemate() {
        return !isCheck() && legalMoves().isEmpty();
    }

    public List<Move> legalMoves() {
        return squaresOf(turn)
                .flatMap(from -> targetsFrom(from).stream().map(to -> new Move(from, to)))
                .filter(this::keepsKingSafe)
                .toList();
    }

    public Position play(Move move) {
        if (!legalMoves().contains(move)) throw new IllegalMoveException(move);
        return after(move);
    }

    // no se puede dejar al propio rey en jaque
    private boolean keepsKingSafe(Move move) {
        return !after(move).isInCheck(turn);
    }

    // devuelve la posición que queda tras la jugada, esta no cambia
    private Position after(Move move) {
        Map<Square, Piece> next = new HashMap<>(pieces);
        Piece piece = next.remove(move.from());
        next.put(move.to(), isPromotion(piece, move.to()) ? new Piece(PieceType.QUEEN, turn) : piece);
        return new Position(next, turn.opposite());
    }

    // el peón que llega a la última fila se convierte siempre en dama
    private boolean isPromotion(Piece piece, Square to) {
        return piece.type() == PieceType.PAWN && (to.rank() == 0 || to.rank() == 7);
    }

    private boolean isInCheck(Color color) {
        Square king = squaresOf(color)
                .filter(square -> pieces.get(square).type() == PieceType.KING)
                .findFirst()
                .orElseThrow();
        return squaresOf(color.opposite()).anyMatch(square -> targetsFrom(square).contains(king));
    }

    private Stream<Square> squaresOf(Color color) {
        return pieces.keySet().stream().filter(square -> pieces.get(square).color() == color);
    }

    private List<Square> targetsFrom(Square square) {
        return Movements.of(pieces.get(square).type()).targets(this, square);
    }
}
