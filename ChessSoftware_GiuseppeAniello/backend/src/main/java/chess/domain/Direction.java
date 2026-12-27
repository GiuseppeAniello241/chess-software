package chess.domain;

import java.util.List;
import java.util.stream.Stream;

record Direction(int files, int ranks) {

    static final List<Direction> STRAIGHT = List.of(
            new Direction(0, 1), new Direction(0, -1), new Direction(1, 0), new Direction(-1, 0));

    static final List<Direction> DIAGONAL = List.of(
            new Direction(1, 1), new Direction(1, -1), new Direction(-1, 1), new Direction(-1, -1));

    static final List<Direction> ALL = Stream.concat(STRAIGHT.stream(), DIAGONAL.stream()).toList();

    // los saltos en L del caballo
    static final List<Direction> KNIGHT = List.of(
            new Direction(1, 2), new Direction(2, 1), new Direction(2, -1), new Direction(1, -2),
            new Direction(-1, -2), new Direction(-2, -1), new Direction(-2, 1), new Direction(-1, 2));
}
