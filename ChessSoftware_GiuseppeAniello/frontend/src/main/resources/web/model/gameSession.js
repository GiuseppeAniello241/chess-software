// Lo que el jugador está haciendo ahora: su sala, su color y la partida.
// Las vistas se apuntan con subscribe y se repintan cuando algo cambia.
export class GameSession {

    #observers = new Set();
    #stopListening = () => {};

    constructor() {
        this.user = null;
        this.#clear();
    }

    subscribe(observer) {
        this.#observers.add(observer);
        return () => this.#observers.delete(observer);
    }

    signIn(user) {
        this.user = user;
        this.#notify();
    }

    enter(room, color, stopListening) {
        this.leave();
        this.room = room;
        this.color = color;
        this.#stopListening = stopListening;
        this.#notify();
    }

    // al salir se deja de escuchar la sala
    leave() {
        this.#stopListening();
        this.#clear();
        this.#notify();
    }

    updateRoom(room) {
        this.room = room;
        this.#notify();
    }

    updateGame(game) {
        this.game = game;
        this.#notify();
    }

    setRivalConnected(connected) {
        this.rivalConnected = connected;
        this.#notify();
    }

    setOnline(online) {
        this.online = online;
        this.#notify();
    }

    isPlaying() {
        return this.game?.status === "IN_PROGRESS";
    }

    isMyTurn() {
        return this.isPlaying() && this.game.turn === this.color;
    }

    // casillas a las que puedo mover desde aquí, según la lista que envía el servidor
    targetsFrom(square) {
        if (!this.isMyTurn()) return [];
        return this.game.legalMoves.filter(move => move.from === square).map(move => move.to);
    }

    #clear() {
        this.#stopListening = () => {};
        this.room = null;
        this.color = null;
        this.game = null;
        this.rivalConnected = false;
        this.online = true;
    }

    #notify() {
        this.#observers.forEach(observer => observer(this));
    }
}
