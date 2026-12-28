export class ResignGame {

    constructor(service, session) {
        this.service = service;
        this.session = session;
    }

    async execute() {
        const {user, game} = this.session;
        this.session.updateGame(await this.service.resign(user.id, game.id));
    }
}
