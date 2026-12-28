const REASONS = {CHECKMATE: "jaque mate", STALEMATE: "rey ahogado", RESIGNATION: "abandono"};

// el final visto desde fuera, para el histórico
export function describeResult({status, result, reason}) {
    if (status === "IN_PROGRESS") return "Sin terminar";
    if (result === "DRAW") return `Tablas por ${REASONS[reason]}`;
    return `Ganan ${result === "WHITE_WINS" ? "blancas" : "negras"} por ${REASONS[reason]}`;
}

// el final visto por uno de los jugadores
export function describeEnd({result, reason}, color) {
    if (result === "DRAW") return `Tablas por ${REASONS[reason]}.`;
    const won = result === `${color}_WINS`;
    return `Has ${won ? "ganado" : "perdido"} por ${REASONS[reason]}.`;
}
