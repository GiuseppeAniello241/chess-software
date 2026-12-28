const KEY = "chess";

// sessionStorage es distinto en cada pestaña, así se puede jugar con dos en el mismo ordenador
export class TabStore {

    load() {
        return JSON.parse(sessionStorage.getItem(KEY)) ?? {};
    }

    save({user, room, color}) {
        sessionStorage.setItem(KEY, JSON.stringify({user, code: room?.code, color}));
    }
}
