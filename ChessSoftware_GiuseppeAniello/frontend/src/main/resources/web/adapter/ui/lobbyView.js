const REFRESH_MS = 3000;
const INITIAL_POSITION = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w";

export class LobbyView {

    constructor(session, replay, actions, loadRooms) {
        this.section = document.querySelector("#lobby");
        this.rows = document.querySelector("#waiting-rooms");
        this.empty = document.querySelector("#no-rooms");
        this.session = session;
        this.replay = replay;
        this.actions = actions;
        this.loadRooms = loadRooms;

        document.querySelector("#create-room").addEventListener("click", () => actions.createRoom());
        document.querySelector("#join-form").addEventListener("submit", event => {
            event.preventDefault();
            actions.joinRoom(event.target.elements.code.value);
            event.target.reset();
        });

        session.subscribe(() => this.show());
        replay.subscribe(() => this.show());
        this.show();
        // la lista se vuelve a pedir cada poco mientras se ve esta pantalla
        setInterval(() => this.refresh(), REFRESH_MS);
    }

    show() {
        const {user, room} = this.session;
        const wasHidden = this.section.hidden;
        this.section.hidden = user === null || room !== null || this.replay.game !== null;
        if (wasHidden) this.refresh();
    }

    async refresh() {
        if (this.section.hidden) return;
        try {
            const rooms = await this.loadRooms();
            this.rows.replaceChildren(...rooms.map(room => this.row(room)));
            this.empty.hidden = rooms.length > 0;
        } catch {
            this.rows.replaceChildren();
            this.empty.hidden = false;
        }
    }

    row({code, host, start}) {
        const row = document.createElement("tr");
        const button = document.createElement("button");
        button.textContent = "Unirse";
        button.addEventListener("click", () => this.actions.joinRoom(code));
        row.insertCell().textContent = code;
        row.insertCell().textContent = host;
        row.insertCell().textContent = start.startsWith(INITIAL_POSITION) ? "Desde el principio" : "Desde una jugada guardada";
        row.insertCell().append(button);
        return row;
    }
}
