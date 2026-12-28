const REASONS = {CHECKMATE: "jaque mate", STALEMATE: "rey ahogado", RESIGNATION: "abandono"};

// el final visto por uno de los jugadores
export function describeEnd({result, reason}, color) {
    if (result === "DRAW") return `Tablas por ${REASONS[reason]}.`;
    const won = result === `${color}_WINS`;
    return `Has ${won ? "ganado" : "perdido"} por ${REASONS[reason]}.`;
}
