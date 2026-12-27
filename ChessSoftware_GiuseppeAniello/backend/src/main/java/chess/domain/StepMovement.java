package chess.domain;

import java.util.List;
import java.util.Optional;

// Caballo y rey dan un único paso en cada dirección
class StepMovement implements Movement {

    private final List<Direction> steps;

    StepMovement(List<Direction> steps) {
        this.steps = steps;
    }

    @Override
    public List<Square> targets(Position position, Square from) {
        return steps.stream()
                .map(step -> from.offset(step.files(), step.ranks()))
                .flatMap(Optional::stream)
                .filter(square -> position.isEmpty(square) || position.areRivals(from, square))
                .toList();
    }
}
