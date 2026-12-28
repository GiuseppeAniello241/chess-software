package chess.adapter.rest;

import chess.application.port.in.RegisterUser;
import chess.domain.User;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

public class UserRoutes {

    private final RegisterUser registerUser;

    public UserRoutes(RegisterUser registerUser) {
        this.registerUser = registerUser;
    }

    public void addTo(JavalinConfig config) {
        config.routes.post("/users", this::register);
    }

    private void register(Context ctx) {
        User user = registerUser.register(Requests.body(ctx, UserRequest.class).name());
        ctx.status(HttpStatus.CREATED).json(new UserJson(user.id(), user.name()));
    }

    record UserRequest(String name) {
    }

    record UserJson(String id, String name) {
    }
}
