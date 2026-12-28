package chess.adapter.rest;

import chess.domain.Game;
import chess.domain.Reason;
import chess.domain.Result;

// Datos que se muestran en el histórico
public record GameSummaryJson(String id, String white, String black, String status, String result, String reason,
                              int moves, String startedAt) {

    static GameSummaryJson from(Game game) {
        return new GameSummaryJson(
                game.id(),
                game.white().name(),
                game.black().name(),
                game.status().name(),
                game.result().map(Result::name).orElse(null),
                game.reason().map(Reason::name).orElse(null),
                game.moves().size(),
                game.startedAt().toString());
    }
}
