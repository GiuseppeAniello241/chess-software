import {ChessError, ChessService} from "../../application/port/chessService.js";

export class HttpChessService extends ChessService {

    constructor(server) {
        super();
        this.server = server;
    }

    register(name) {
        return this.#post("/users", null, {name});
    }

    waitingRooms() {
        return this.#get("/rooms");
    }

    room(code) {
        return this.#get(`/rooms/${encodeURIComponent(code)}`);
    }

    createRoom(userId, from) {
        return this.#post("/rooms", userId, from && {from});
    }

    joinRoom(userId, code) {
        return this.#post(`/rooms/${encodeURIComponent(code)}/players`, userId);
    }

    games() {
        return this.#get("/games");
    }

    game(gameId) {
        return this.#get(`/games/${gameId}`);
    }

    moves(gameId) {
        return this.#get(`/games/${gameId}/moves`);
    }

    play(userId, gameId, move) {
        return this.#post(`/games/${gameId}/moves`, userId, move);
    }

    resign(userId, gameId) {
        return this.#post(`/games/${gameId}/resignation`, userId);
    }

    #get(path) {
        return this.#send(path, {method: "GET"});
    }

    #post(path, userId, body) {
        const headers = {};
        if (userId) headers["X-User-Id"] = userId;
        if (body) headers["Content-Type"] = "application/json";
        return this.#send(path, {method: "POST", headers, body: body && JSON.stringify(body)});
    }

    async #send(path, options) {
        let response;
        try {
            response = await fetch(this.server + path, options);
        } catch {
            throw new ChessError("SERVER_UNAVAILABLE", "No se puede conectar con el servidor");
        }
        const data = await response.json();
        if (!response.ok) throw new ChessError(data.error, data.message);
        return data;
    }
}
