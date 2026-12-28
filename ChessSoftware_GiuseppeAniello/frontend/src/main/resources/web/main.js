import {HttpChessService} from "./adapter/http/httpChessService.js";
import {InMemoryChessService} from "./adapter/memory/inMemoryChessService.js";
import {InMemoryRoomEvents} from "./adapter/memory/inMemoryRoomEvents.js";
import {TabStore} from "./adapter/storage/tabStore.js";
import {GameView} from "./adapter/ui/gameView.js";
import {HistoryView} from "./adapter/ui/historyView.js";
import {LobbyView} from "./adapter/ui/lobbyView.js";
import {MessageView} from "./adapter/ui/messageView.js";
import {ReplayView} from "./adapter/ui/replayView.js";
import {SignInView} from "./adapter/ui/signInView.js";
import {WaitingView} from "./adapter/ui/waitingView.js";
import {WebSocketRoomEvents} from "./adapter/websocket/webSocketRoomEvents.js";
import {CreateRoom} from "./application/command/createRoom.js";
import {JoinRoom} from "./application/command/joinRoom.js";
import {OpenReplay} from "./application/command/openReplay.js";
import {PlayMove} from "./application/command/playMove.js";
import {ResignGame} from "./application/command/resignGame.js";
import {ResumeGame} from "./application/command/resumeGame.js";
import {ReturnToRoom} from "./application/command/returnToRoom.js";
import {SignIn} from "./application/command/signIn.js";
import {GameSession} from "./model/gameSession.js";
import {Replay} from "./model/replay.js";

// con ?demo en la dirección se usan los adaptadores en memoria y no hace falta el servidor
const demo = new URLSearchParams(location.search).has("demo");
const {service, events} = demo ? inMemory() : await connected();
const session = new GameSession();
const replay = new Replay();
const store = new TabStore();
const message = new MessageView();

function inMemory() {
    const events = new InMemoryRoomEvents();
    return {service: new InMemoryChessService(events), events};
}

async function connected() {
    const {server} = await (await fetch("config.json")).json();
    return {service: new HttpChessService(server), events: new WebSocketRoomEvents(server)};
}

async function run(command) {
    try {
        await command.execute();
        message.clear();
    } catch (error) {
        message.show(error.message);
        // el servidor ya no conoce a este usuario, hay que registrarse otra vez
        if (error.code === "UNKNOWN_USER") signOut();
    }
}

function signOut() {
    session.leave();
    session.signIn(null);
}

const actions = {
    signIn: name => run(new SignIn(service, session, name)),
    createRoom: () => run(new CreateRoom(service, events, session)),
    joinRoom: code => run(new JoinRoom(service, events, session, code)),
    play: move => run(new PlayMove(service, session, move)),
    resign: () => run(new ResignGame(service, session)),
    openReplay: game => run(new OpenReplay(service, replay, game)),
    resumeGame: () => run(new ResumeGame(service, events, session, replay)),
    leave: () => session.leave()
};

async function restore() {
    const {user, code, color} = store.load();
    if (user) session.signIn(user);
    if (user && code) await run(new ReturnToRoom(service, events, session, code, color));
    session.subscribe(() => store.save(session));
}

// la demostración se pierde al recargar, así que no se guarda nada
if (!demo) await restore();
document.querySelector("#demo-notice").hidden = !demo;

new SignInView(session, actions);
new LobbyView(session, replay, actions, () => service.waitingRooms());
new HistoryView(session, replay, actions, () => service.games());
new WaitingView(session, actions);
new GameView(session, actions);
new ReplayView(replay, actions);
