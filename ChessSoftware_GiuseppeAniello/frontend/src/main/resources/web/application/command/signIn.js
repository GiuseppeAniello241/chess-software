export class SignIn {

    constructor(service, session, name) {
        this.service = service;
        this.session = session;
        this.name = name;
    }

    async execute() {
        this.session.signIn(await this.service.register(this.name));
    }
}
