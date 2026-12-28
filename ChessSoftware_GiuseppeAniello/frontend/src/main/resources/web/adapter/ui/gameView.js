import {Board} from "./board.js";

export class GameView {

    constructor(session, actions) {
        this.section = document.querySelector("#game");
        this.players = document.querySelector("#players");
        this.status = document.querySelector("#game-status");
        this.board = new Board(document.querySelector("#board"), square => this.click(square));
        this.session = session;
        this.actions = actions;
        this.selected = null;
        session.subscribe(() => {
            this.selected = null;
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

    show() {
        const {game, color} = this.session;
        this.section.hidden = game === null;
        if (!game) return;
        this.players.textContent = `${game.white} (blancas) contra ${game.black} (negras)`;
        this.status.textContent = this.describe(game);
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
        const check = game.check ? " Hay jaque." : "";
        return (this.session.isMyTurn() ? "Te toca mover." : "Le toca a tu rival.") + check;
    }
}
