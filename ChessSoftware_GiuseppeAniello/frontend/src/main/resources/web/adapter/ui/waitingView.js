export class WaitingView {

    constructor(session, actions) {
        this.section = document.querySelector("#waiting");
        this.code = document.querySelector("#room-code");
        this.copy = document.querySelector("#copy-code");
        this.copy.addEventListener("click", () => this.copyCode());
        document.querySelector("#leave-waiting").addEventListener("click", () => actions.leave());
        session.subscribe(() => this.show(session));
        this.show(session);
    }

    show({room}) {
        this.section.hidden = room?.status !== "WAITING";
        this.code.textContent = room?.code ?? "";
        this.copy.textContent = "Copiar código";
    }

    async copyCode() {
        await navigator.clipboard.writeText(this.code.textContent);
        this.copy.textContent = "Copiado";
    }
}
