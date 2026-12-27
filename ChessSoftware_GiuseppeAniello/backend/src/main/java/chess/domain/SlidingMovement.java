package chess.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Torre, alfil y dama se mueven igual, solo cambian las direcciones
class SlidingMovement implements Movement {

    private final List<Direction> directions;

    SlidingMovement(List<Direction> directions) {
        this.directions = directions;
    }

    @Override
    public List<Square> targets(Position position, Square from) {
        List<Square> targets = new ArrayList<>();
        for (Direction direction : directions) addTargets(position, from, direction, targets);
        return targets;
    }

    private void addTargets(Position position, Square from, Direction direction, List<Square> targets) {
        Optional<Square> next = from.offset(direction.files(), direction.ranks());
        // avanza hasta salirse del tablero o encontrar una pieza
        while (next.isPresent()) {
            Square square = next.get();
            if (position.isEmpty(square) || position.areRivals(from, square)) targets.add(square);
            if (!position.isEmpty(square)) return;
            next = square.offset(direction.files(), direction.ranks());
        }
    }
}
