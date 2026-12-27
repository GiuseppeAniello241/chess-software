package chess.domain;

import java.util.List;

interface Movement {

    // casillas a las que puede ir la pieza, sin mirar todavía si el rey queda en jaque
    List<Square> targets(Position position, Square from);
}
