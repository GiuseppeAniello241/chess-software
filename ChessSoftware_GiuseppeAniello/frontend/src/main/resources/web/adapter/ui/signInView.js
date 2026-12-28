export class SignInView {

    constructor(session, actions) {
        this.section = document.querySelector("#sign-in");
        this.userName = document.querySelector("#user-name");
        this.section.querySelector("form").addEventListener("submit", event => {
            event.preventDefault();
            actions.signIn(event.target.elements.name.value);
        });
        session.subscribe(() => this.show(session));
        this.show(session);
    }

    show({user}) {
        this.section.hidden = user !== null;
        this.userName.textContent = user?.name ?? "";
    }
}
