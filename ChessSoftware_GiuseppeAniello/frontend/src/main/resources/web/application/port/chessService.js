// Puerto con todo lo que la página puede pedir al servidor.
// JavaScript no tiene interfaces, así que los adaptadores heredan de esta clase.
export class ChessService {

    register(name) { throw new Error("Sin implementar"); }

    waitingRooms() { throw new Error("Sin implementar"); }

    room(code) { throw new Error("Sin implementar"); }

    // from es opcional: {gameId, ply} para empezar desde una jugada guardada
    createRoom(userId, from) { throw new Error("Sin implementar"); }

    joinRoom(userId, code) { throw new Error("Sin implementar"); }

    games() { throw new Error("Sin implementar"); }

    game(gameId) { throw new Error("Sin implementar"); }

    moves(gameId) { throw new Error("Sin implementar"); }

    play(userId, gameId, move) { throw new Error("Sin implementar"); }

    resign(userId, gameId) { throw new Error("Sin implementar"); }
}

// Error con el código que envía el servidor y un mensaje para mostrar
export class ChessError extends Error {

    constructor(code, message) {
        super(message);
        this.code = code;
    }
}
