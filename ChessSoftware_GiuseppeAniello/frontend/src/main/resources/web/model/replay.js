// Partida guardada que se está repasando y la jugada por la que se va
export class Replay {

    #observers = new Set();

    constructor() {
        this.game = null;
        this.start = null;
        this.moves = [];
        this.ply = 0;
    }

    subscribe(observer) {
        this.#observers.add(observer);
        return () => this.#observers.delete(observer);
    }

    open(game, start, moves) {
        this.game = game;
        this.start = start;
        this.moves = moves;
        this.ply = 0;
        this.#notify();
    }

    close() {
        this.game = null;
        this.#notify();
    }

    // la posición 0 es la inicial y la n la que queda tras la jugada n
    goTo(ply) {
        this.ply = Math.min(Math.max(ply, 0), this.moves.length);
        this.#notify();
    }

    position() {
        return this.ply === 0 ? this.start : this.moves[this.ply - 1].position;
    }

    lastMove() {
        return this.ply === 0 ? null : this.moves[this.ply - 1];
    }

    // si la partida acabó en el tablero, su última posición no se puede seguir jugando
    canResume() {
        const endedOnBoard = ["CHECKMATE", "STALEMATE"].includes(this.game.reason);
        return !(endedOnBoard && this.ply === this.moves.length);
    }

    #notify() {
        this.#observers.forEach(observer => observer(this));
    }
}
