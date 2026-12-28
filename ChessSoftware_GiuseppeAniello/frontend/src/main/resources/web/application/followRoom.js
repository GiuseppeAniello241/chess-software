// Entra en una sala y mantiene la sesión al día con los avisos que llegan.
export function followRoom(service, events, session, room, color) {
    const refresh = async () => {
        const current = await service.room(room.code);
        session.updateRoom(current);
        if (current.gameId) session.updateGame(await service.game(current.gameId));
    };

    const handlers = {
        ONLINE: () => {
            session.setOnline(true);
            // puede haber cambiado algo mientras no había conexión
            return refresh();
        },
        OFFLINE: () => session.setOnline(false),
        PLAYER_JOINED: refresh,
        GAME_UPDATED: game => session.updateGame(game),
        PLAYER_CONNECTION: ({connected}) => session.setRivalConnected(connected)
    };

    let active = true;
    const stop = events.subscribe(room.code, session.user.id, async (type, data) => {
        if (!active) return;
        try {
            await handlers[type]?.(data);
        } catch (error) {
            console.warn("No se ha podido actualizar la partida", error);
        }
    });

    session.enter(room, color, () => {
        active = false;
        stop();
    });
}
