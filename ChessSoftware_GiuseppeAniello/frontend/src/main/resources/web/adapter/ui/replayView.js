import {Board} from "./board.js";
import {describeResult} from "./texts.js";

export class ReplayView {

    constructor(replay, actions) {
        this.section = document.querySelector("#replay");
        this.players = document.querySelector("#replay-players");
        this.result = document.querySelector("#replay-result");
        this.counter = document.querySelector("#replay-counter");
        this.list = document.querySelector("#replay-moves");
        this.board = new Board(document.querySelector("#replay-board"));
        this.replay = replay;

        this.first = this.button("#replay-first", () => replay.goTo(0));
        this.previous = this.button("#replay-previous", () => replay.goTo(replay.ply - 1));
        this.next = this.button("#replay-next", () => replay.goTo(replay.ply + 1));
        this.last = this.button("#replay-last", () => replay.goTo(replay.moves.length));
        this.resume = this.button("#resume-game", () => actions.resumeGame());
        this.button("#replay-close", () => replay.close());
        replay.subscribe(() => this.show());
    }

    button(selector, onClick) {
        const button = document.querySelector(selector);
        button.addEventListener("click", onClick);
        return button;
    }

    show() {
        const {game, moves, ply} = this.replay;
        this.section.hidden = game === null;
        if (!game) return;
        this.players.textContent = `${game.white} (blancas) contra ${game.black} (negras)`;
        this.result.textContent = describeResult(game);
        this.counter.textContent = `Jugada ${ply} de ${moves.length}`;
        this.first.disabled = this.previous.disabled = ply === 0;
        this.next.disabled = this.last.disabled = ply === moves.length;
        this.resume.disabled = !this.replay.canResume();
        this.board.draw({fen: this.replay.position(), lastMove: this.replay.lastMove()});
        this.list.replaceChildren(...moves.map((move, i) => this.item(move, i + 1)));
        this.scrollToCurrent();
    }

    item({from, to}, number) {
        const item = document.createElement("li");
        const button = document.createElement("button");
        button.textContent = `${from}-${to}`;
        button.className = "secondary";
        if (number === this.replay.ply) button.setAttribute("aria-current", "step");
        button.addEventListener("click", () => this.replay.goTo(number));
        item.append(button);
        return item;
    }

    // solo mueve la lista, no la página entera
    scrollToCurrent() {
        const current = this.list.querySelector("[aria-current]");
        this.list.scrollTop = current ? current.offsetTop - this.list.clientHeight / 2 : 0;
    }
}
