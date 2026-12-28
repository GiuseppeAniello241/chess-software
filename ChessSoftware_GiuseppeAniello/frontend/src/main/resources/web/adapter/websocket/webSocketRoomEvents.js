import {RoomEvents} from "../../application/port/roomEvents.js";

const RETRY_MS = 2000;
const NOT_ALLOWED = 1008;

export class WebSocketRoomEvents extends RoomEvents {

    constructor(server) {
        super();
        // http pasa a ws y https a wss
        this.server = server.replace(/^http/, "ws");
    }

    subscribe(code, userId, listener) {
        const url = `${this.server}/rooms/${encodeURIComponent(code)}/events?userId=${encodeURIComponent(userId)}`;
        let socket;
        let retry;
        let active = true;

        const open = () => {
            socket = new WebSocket(url);
            socket.onopen = () => active && listener("ONLINE");
            socket.onmessage = message => {
                const {type, data} = JSON.parse(message.data);
                if (active) listener(type, data);
            };
            // si se corta la conexión se intenta abrir otra vez
            socket.onclose = event => {
                if (!active || event.code === NOT_ALLOWED) return;
                listener("OFFLINE");
                retry = setTimeout(open, RETRY_MS);
            };
        };

        open();
        return () => {
            active = false;
            clearTimeout(retry);
            socket.close();
        };
    }
}
