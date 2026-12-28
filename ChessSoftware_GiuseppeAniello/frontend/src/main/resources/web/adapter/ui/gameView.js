import {Board} from "./board.js";
import {describeEnd} from "./texts.js";

export class GameView {

    constructor(session, actions) {
        this.section = document.querySelector("#game");
        this.players = document.querySelector("#players");
        this.status = document.querySelector("#game-status");
        this.connection = document.querySelector("#connection");
        this.resign = document.querySelector("#resign");
        this.leave = document.querySelector("#leave-game");
        this.board = new Board(document.querySelector("#board"), square => this.click(square));
        this.session = session;
        this.actions = actions;
        this.selected = null;
        this.confirming = false;
        this.resign.addEventListener("click", () => this.clickResign());
        this.leave.addEventListener("click", () => actions.leave());
        session.subscribe(() => {
            this.selected = null;
            this.confirming = false;
            this.show();
        });
        this.show();
    }

    // el primer clic elige la pieza y el segundo el destino
    click(square) {
        if (this.selected && this.session.targetsFrom(this.selected).includes(square)) {
            this.actions.play({from: this.selected, to: square});
            return;
        }
        this.selected = this.session.targetsFrom(square).length > 0 ? square : null;
        this.show();
    }

    // hay que pulsar dos veces para no abandonar sin querer
    clickResign() {
        if (this.confirming) {
            this.actions.resign();
            return;
        }
        this.confirming = true;
        this.show();
    }

    show() {
        const {game, color} = this.session;
        this.section.hidden = game === null;
        if (!game) return;
        this.players.textContent = `${game.white} (blancas) contra ${game.black} (negras)`;
        this.status.textContent = this.describe(game);
        this.connection.textContent = this.describeConnection();
        this.resign.hidden = !this.session.isPlaying();
        this.resign.textContent = this.confirming ? "Confirmar abandono" : "Abandonar";
        this.leave.hidden = this.session.isPlaying();
        this.board.draw({
            fen: game.position,
            color,
            selected: this.selected,
            targets: this.selected ? this.session.targetsFrom(this.selected) : [],
            lastMove: game.lastMove,
            check: game.check
        });
    }

    describe(game) {
        if (!this.session.isPlaying()) return describeEnd(game, this.session.color);
        const check = game.check ? " Hay jaque." : "";
        return (this.session.isMyTurn() ? "Te toca mover." : "Le toca a tu rival.") + check;
    }

    describeConnection() {
        if (!this.session.isPlaying()) return "";
        if (!this.session.online) return "Sin conexión con el servidor. Intentando volver...";
        return this.session.rivalConnected ? "" : "Tu rival está desconectado. La partida sigue abierta.";
    }
}
