package chess.domain;

import java.time.Instant;

public record PlayedMove(Move move, Instant playedAt) {
}
