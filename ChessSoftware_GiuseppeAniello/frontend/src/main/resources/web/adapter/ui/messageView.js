export class MessageView {

    constructor() {
        this.element = document.querySelector("#message");
    }

    show(text) {
        this.element.textContent = text;
        this.element.hidden = false;
    }

    clear() {
        this.element.hidden = true;
    }
}
