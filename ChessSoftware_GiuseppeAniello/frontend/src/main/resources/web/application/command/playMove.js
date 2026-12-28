export class PlayMove {

    constructor(service, session, move) {
        this.service = service;
        this.session = session;
        this.move = move;
    }

    async execute() {
        const {user, game} = this.session;
        this.session.updateGame(await this.service.play(user.id, game.id, this.move));
    }
}
