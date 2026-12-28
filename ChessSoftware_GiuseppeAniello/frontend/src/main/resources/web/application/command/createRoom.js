import {followRoom} from "../followRoom.js";

export class CreateRoom {

    constructor(service, events, session) {
        this.service = service;
        this.events = events;
        this.session = session;
    }

    async execute() {
        const room = await this.service.createRoom(this.session.user.id);
        followRoom(this.service, this.events, this.session, room, "WHITE");
    }
}
