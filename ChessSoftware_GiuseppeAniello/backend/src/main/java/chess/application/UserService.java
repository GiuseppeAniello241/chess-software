package chess.application;

import chess.application.port.in.RegisterUser;
import chess.application.port.out.UserRepository;
import chess.domain.User;

import java.util.UUID;

public class UserService implements RegisterUser {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Override
    public User register(String name) {
        User user = new User(UUID.randomUUID().toString(), name == null ? null : name.trim());
        users.save(user);
        return user;
    }
}
