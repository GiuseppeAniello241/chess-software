package chess.domain;

import java.util.ArrayList;
import java.util.List;

class PawnMovement implements Movement {

    @Override
    public List<Square> targets(Position position, Square from) {
        Color color = position.pieceAt(from).orElseThrow().color();
        // las blancas suben por el tablero y las negras bajan
        int forward = color == Color.WHITE ? 1 : -1;
        int startRank = color == Color.WHITE ? 1 : 6;

        List<Square> targets = new ArrayList<>();
        addAdvances(position, from, forward, from.rank() == startRank, targets);
        addCapture(position, from, -1, forward, targets);
        addCapture(position, from, 1, forward, targets);
        return targets;
    }

    private void addAdvances(Position position, Square from, int forward, boolean first, List<Square> targets) {
        int steps = first ? 2 : 1;
        for (int step = 1; step <= steps; step++) {
            Square square = from.offset(0, forward * step).orElse(null);
            // de frente no puede capturar ni saltar piezas
            if (square == null || !position.isEmpty(square)) return;
            targets.add(square);
        }
    }

    private void addCapture(Position position, Square from, int side, int forward, List<Square> targets) {
        from.offset(side, forward)
                .filter(square -> position.areRivals(from, square))
                .ifPresent(targets::add);
    }
}
