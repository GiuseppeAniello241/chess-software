import {describeResult} from "./texts.js";

export class HistoryView {

    constructor(session, replay, actions, loadGames) {
        this.section = document.querySelector("#history");
        this.rows = document.querySelector("#saved-games");
        this.empty = document.querySelector("#no-games");
        this.session = session;
        this.replay = replay;
        this.actions = actions;
        this.loadGames = loadGames;
        session.subscribe(() => this.show());
        replay.subscribe(() => this.show());
        this.show();
    }

    show() {
        const wasHidden = this.section.hidden;
        this.section.hidden = !this.session.user || this.session.room !== null || this.replay.game !== null;
        if (wasHidden && !this.section.hidden) this.refresh();
    }

    async refresh() {
        try {
            const games = await this.loadGames();
            this.rows.replaceChildren(...games.map(game => this.row(game)));
            this.empty.hidden = games.length > 0;
        } catch {
            this.rows.replaceChildren();
            this.empty.hidden = false;
        }
    }

    row(game) {
        const row = document.createElement("tr");
        const button = document.createElement("button");
        button.textContent = "Repasar";
        button.className = "secondary";
        button.addEventListener("click", () => this.actions.openReplay(game));
        const date = new Date(game.startedAt).toLocaleString("es", {dateStyle: "short", timeStyle: "short"});
        [date, game.white, game.black, game.moves, describeResult(game)]
            .forEach(text => row.insertCell().textContent = text);
        row.insertCell().append(button);
        return row;
    }
}
