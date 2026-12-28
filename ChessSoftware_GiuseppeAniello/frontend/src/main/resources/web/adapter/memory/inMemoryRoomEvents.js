import {RoomEvents} from "../../application/port/roomEvents.js";

export class InMemoryRoomEvents extends RoomEvents {

    #listeners = new Map();

    subscribe(code, userId, listener) {
        this.#listeners.set(code, listener);
        setTimeout(() => this.send(code, "ONLINE"));
        return () => this.#listeners.delete(code);
    }

    send(code, type, data) {
        this.#listeners.get(code)?.(type, data);
    }
}
