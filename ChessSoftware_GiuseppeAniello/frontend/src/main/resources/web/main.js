import {HttpChessService} from "./adapter/http/httpChessService.js";
import {TabStore} from "./adapter/storage/tabStore.js";
import {GameView} from "./adapter/ui/gameView.js";
import {LobbyView} from "./adapter/ui/lobbyView.js";
import {MessageView} from "./adapter/ui/messageView.js";
import {SignInView} from "./adapter/ui/signInView.js";
import {WaitingView} from "./adapter/ui/waitingView.js";
import {WebSocketRoomEvents} from "./adapter/websocket/webSocketRoomEvents.js";
import {CreateRoom} from "./application/command/createRoom.js";
import {JoinRoom} from "./application/command/joinRoom.js";
import {PlayMove} from "./application/command/playMove.js";
import {ResignGame} from "./application/command/resignGame.js";
import {ReturnToRoom} from "./application/command/returnToRoom.js";
import {SignIn} from "./application/command/signIn.js";
import {GameSession} from "./model/gameSession.js";

const {server} = await (await fetch("config.json")).json();
const service = new HttpChessService(server);
const events = new WebSocketRoomEvents(server);
const session = new GameSession();
const store = new TabStore();
const message = new MessageView();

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
    leave: () => session.leave()
};

const {user, code, color} = store.load();
if (user) session.signIn(user);
if (user && code) await run(new ReturnToRoom(service, events, session, code, color));
session.subscribe(() => store.save(session));

new SignInView(session, actions);
new LobbyView(session, actions, () => service.waitingRooms());
new WaitingView(session, actions);
new GameView(session, actions);
