package chess.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Game {

    private final String id;
    private final User white;
    private final User black;
    private final Instant startedAt;
    private final List<PlayedMove> moves = new ArrayList<>();
    // la primera es la inicial y luego hay una por jugada
    private final List<Position> positions = new ArrayList<>();
    private Result result;
    private Reason reason;
    private Instant finishedAt;

    public Game(String id, User white, User black, Position start, Instant startedAt) {
        this.id = id;
        this.white = white;
        this.black = black;
        this.startedAt = startedAt;
        this.positions.add(start);
    }

    public void play(User user, Move move, Instant when) {
        Color color = colorOf(user);
        requireInProgress();
        if (position().turn() != color)
            throw new ChessException(ErrorCode.NOT_YOUR_TURN, "No es tu turno");
        positions.add(position().play(move));
        moves.add(new PlayedMove(move, when));
        if (position().isCheckmate()) finish(Result.winFor(color), Reason.CHECKMATE, when);
        else if (position().isStalemate()) finish(Result.DRAW, Reason.STALEMATE, when);
    }

    public void resign(User user, Instant when) {
        Color color = colorOf(user);
        requireInProgress();
        finish(Result.winFor(color.opposite()), Reason.RESIGNATION, when);
    }

    private Color colorOf(User user) {
        if (user.equals(white)) return Color.WHITE;
        if (user.equals(black)) return Color.BLACK;
        throw new ChessException(ErrorCode.NOT_A_PLAYER, "No juegas en esta partida");
    }

    private void requireInProgress() {
        if (status() == GameStatus.FINISHED)
            throw new ChessException(ErrorCode.GAME_FINISHED, "La partida ya ha terminado");
    }

    private void finish(Result result, Reason reason, Instant when) {
        this.result = result;
        this.reason = reason;
        this.finishedAt = when;
    }

    public String id() {
        return id;
    }

    public User white() {
        return white;
    }

    public User black() {
        return black;
    }

    public Position position() {
        return positions.getLast();
    }

    // posición que había después de tantas jugadas, 0 es la inicial
    public Position positionAt(int ply) {
        if (ply < 0 || ply >= positions.size())
            throw new IllegalArgumentException("La partida no tiene la jugada " + ply);
        return positions.get(ply);
    }

    public List<PlayedMove> moves() {
        return List.copyOf(moves);
    }

    public GameStatus status() {
        return result == null ? GameStatus.IN_PROGRESS : GameStatus.FINISHED;
    }

    public Optional<Result> result() {
        return Optional.ofNullable(result);
    }

    public Optional<Reason> reason() {
        return Optional.ofNullable(reason);
    }

    public Instant startedAt() {
        return startedAt;
    }

    public Optional<Instant> finishedAt() {
        return Optional.ofNullable(finishedAt);
    }
}
