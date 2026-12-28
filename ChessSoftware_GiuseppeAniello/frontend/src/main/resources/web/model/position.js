// Convierte el tablero en FEN en un mapa de casilla a pieza, por ejemplo e1 -> K
export function piecesOf(fen) {
    const pieces = new Map();
    fen.split(" ")[0].split("/").forEach((row, i) => {
        let file = 0;
        for (const symbol of row) {
            if (/\d/.test(symbol)) file += Number(symbol);
            else pieces.set("abcdefgh"[file++] + (8 - i), symbol);
        }
    });
    return pieces;
}
