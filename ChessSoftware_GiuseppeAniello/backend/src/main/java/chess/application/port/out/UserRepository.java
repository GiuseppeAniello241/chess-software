package chess.application.port.out;

import chess.domain.User;

import java.util.Optional;

public interface UserRepository {

    void save(User user);

    Optional<User> find(String id);
}
