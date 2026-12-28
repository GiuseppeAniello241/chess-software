import {ChessError, ChessService} from "../../application/port/chessService.js";
import {SCRIPT, START} from "./demoGame.js";

const RIVAL = "Rival de prueba";
const RIVAL_DELAY_MS = 1200;

// Sustituye al servidor en el modo de demostración.
// No conoce las reglas, solo deja seguir una partida ya preparada.
export class InMemoryChessService extends ChessService {

    #events;
    #userName;
    #rooms = new Map();
    #games = new Map();

    constructor(events) {
        super();
        this.#events = events;
        const example = this.#newGame("Ana", "Luis", 0);
        example.ply = SCRIPT.length;
    }

    async register(name) {
        this.#userName = name;
        return {id: "demo", name};
    }

    async waitingRooms() {
        return [];
    }

    async room(code) {
        return {...this.#find(this.#rooms, code, "ROOM_NOT_FOUND", "No existe la sala")};
    }

    async createRoom(userId, from) {
        const first = from ? this.#game(from.gameId).first + from.ply : 0;
        const room = {
            code: `DEMO${this.#rooms.size + 1}`, host: this.#userName, guest: null,
            status: "WAITING", start: positionAt(first), gameId: null
        };
        this.#rooms.set(room.code, room);
        setTimeout(() => this.#rivalJoins(room, first), RIVAL_DELAY_MS);
        return {...room};
    }

    async joinRoom(userId, code) {
        return this.room(code);
    }

    async games() {
        return [...this.#games.values()].reverse().map(game => ({
            ...this.#state(game), moves: game.ply - game.first, startedAt: game.startedAt
        }));
    }

    async game(gameId) {
        return this.#state(this.#game(gameId));
    }

    async moves(gameId) {
        const {first, ply} = this.#game(gameId);
        return {start: positionAt(first), moves: SCRIPT.slice(first, ply)};
    }

    async play(userId, gameId, {from, to}) {
        const game = this.#game(gameId);
        const expected = SCRIPT[game.ply];
        if (from !== expected.from || to !== expected.to)
            throw new ChessError("ILLEGAL_MOVE", "Esa jugada no está en la partida de demostración");
        game.ply++;
        this.#rivalPlays(game);
        return this.#state(game);
    }

    async resign(userId, gameId) {
        const game = this.#game(gameId);
        game.resigned = true;
        return this.#state(game);
    }

    #rivalJoins(room, first) {
        const game = this.#newGame(room.host, RIVAL, first);
        game.code = room.code;
        Object.assign(room, {guest: RIVAL, status: "PLAYING", gameId: game.id});
        this.#events.send(room.code, "PLAYER_JOINED", {...room});
        this.#events.send(room.code, "PLAYER_CONNECTION", {connected: true});
        this.#rivalPlays(game);
    }

    // el rival lleva negras, le tocan las jugadas impares
    #rivalPlays(game) {
        if (game.ply % 2 === 0 || game.ply === SCRIPT.length) return;
        setTimeout(() => {
            if (game.resigned) return;
            game.ply++;
            this.#events.send(game.code, "GAME_UPDATED", this.#state(game));
        }, RIVAL_DELAY_MS);
    }

    #newGame(white, black, first) {
        const id = String(this.#games.size + 1);
        const game = {id, white, black, first, ply: first, resigned: false, startedAt: new Date().toISOString()};
        this.#games.set(id, game);
        return game;
    }

    #state({id, white, black, first, ply, resigned}) {
        const mate = ply === SCRIPT.length;
        const finished = mate || resigned;
        const next = SCRIPT[ply];
        return {
            id, white, black,
            position: positionAt(ply),
            turn: ply % 2 === 0 ? "WHITE" : "BLACK",
            check: mate,
            status: finished ? "FINISHED" : "IN_PROGRESS",
            result: mate ? "WHITE_WINS" : resigned ? "BLACK_WINS" : null,
            reason: mate ? "CHECKMATE" : resigned ? "RESIGNATION" : null,
            lastMove: ply > first ? SCRIPT[ply - 1] : null,
            legalMoves: finished ? [] : [{from: next.from, to: next.to}]
        };
    }

    #game(id) {
        return this.#find(this.#games, id, "GAME_NOT_FOUND", "No existe la partida");
    }

    #find(items, id, code, message) {
        if (!items.has(id)) throw new ChessError(code, `${message} ${id}`);
        return items.get(id);
    }
}

function positionAt(ply) {
    return ply === 0 ? START : SCRIPT[ply - 1].position;
}
