import {followRoom} from "../followRoom.js";

export class JoinRoom {

    constructor(service, events, session, code) {
        this.service = service;
        this.events = events;
        this.session = session;
        this.code = code;
    }

    async execute() {
        const room = await this.service.joinRoom(this.session.user.id, this.code.trim().toUpperCase());
        followRoom(this.service, this.events, this.session, room, "BLACK");
    }
}
