import {followRoom} from "../followRoom.js";

// Vuelve a la sala en la que se estaba antes de recargar la página
export class ReturnToRoom {

    constructor(service, events, session, code, color) {
        this.service = service;
        this.events = events;
        this.session = session;
        this.code = code;
        this.color = color;
    }

    async execute() {
        const room = await this.service.room(this.code);
        followRoom(this.service, this.events, this.session, room, this.color);
    }
}
