import {piecesOf} from "../../model/position.js";

// se usa el mismo dibujo para los dos colores y se pinta con CSS
const DRAWINGS = {k: "♚", q: "♛", r: "♜", b: "♝", n: "♞", p: "♟"};
const NAMES = {k: "rey", q: "dama", r: "torre", b: "alfil", n: "caballo", p: "peón"};
// evita que el navegador cambie la pieza por un emoji
const AS_TEXT = "\uFE0E";

// Dibuja un tablero. No sabe nada de reglas ni de turnos.
export class Board {

    constructor(element, onClick = () => {}) {
        this.element = element;
        this.onClick = onClick;
    }

    draw({fen, color = "WHITE", selected = null, targets = [], lastMove = null, check = false}) {
        const pieces = piecesOf(fen);
        const turn = fen.split(" ")[1];
        const focused = this.element.contains(document.activeElement) ? document.activeElement.dataset.square : null;

        this.element.replaceChildren(...squaresFor(color).map((square, i) => {
            const piece = pieces.get(square);
            const cell = document.createElement("button");
            cell.dataset.square = square;
            if (i % 8 === 0) cell.dataset.rank = square[1];
            if (i >= 56) cell.dataset.file = square[0];
            cell.className = isLight(square) ? "light" : "dark";
            cell.classList.toggle("selected", square === selected);
            cell.classList.toggle("target", targets.includes(square));
            cell.classList.toggle("last", square === lastMove?.from || square === lastMove?.to);
            cell.classList.toggle("check", check && piece === (turn === "w" ? "K" : "k"));
            cell.setAttribute("aria-label", describe(square, piece));
            if (piece) cell.append(drawPiece(piece));
            cell.addEventListener("click", () => this.onClick(square));
            return cell;
        }));
        if (focused) this.element.querySelector(`[data-square=${focused}]`).focus();
    }
}

// el jugador ve sus piezas abajo
function squaresFor(color) {
    const squares = [..."87654321"].flatMap(rank => [..."abcdefgh"].map(file => file + rank));
    return color === "WHITE" ? squares : squares.reverse();
}

function isLight(square) {
    return ("abcdefgh".indexOf(square[0]) + Number(square[1])) % 2 === 0;
}

function isWhite(piece) {
    return piece === piece.toUpperCase();
}

function drawPiece(piece) {
    const drawing = document.createElement("span");
    drawing.className = isWhite(piece) ? "white-piece" : "black-piece";
    drawing.textContent = DRAWINGS[piece.toLowerCase()] + AS_TEXT;
    return drawing;
}

function describe(square, piece) {
    if (!piece) return square;
    return `${square}, ${NAMES[piece.toLowerCase()]} ${isWhite(piece) ? "de blancas" : "de negras"}`;
}
