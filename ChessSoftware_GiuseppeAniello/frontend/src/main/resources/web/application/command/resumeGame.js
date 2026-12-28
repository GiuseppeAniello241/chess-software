import {followRoom} from "../followRoom.js";

// Crea una sala que empieza en la jugada que se está viendo en el repaso
export class ResumeGame {

    constructor(service, events, session, replay) {
        this.service = service;
        this.events = events;
        this.session = session;
        this.replay = replay;
    }

    async execute() {
        const {game, ply} = this.replay;
        const room = await this.service.createRoom(this.session.user.id, {gameId: game.id, ply});
        this.replay.close();
        followRoom(this.service, this.events, this.session, room, "WHITE");
    }
}
