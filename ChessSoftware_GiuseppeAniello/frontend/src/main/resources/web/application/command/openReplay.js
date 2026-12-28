export class OpenReplay {

    constructor(service, replay, game) {
        this.service = service;
        this.replay = replay;
        this.game = game;
    }

    async execute() {
        const {start, moves} = await this.service.moves(this.game.id);
        this.replay.open(this.game, start, moves);
    }
}
