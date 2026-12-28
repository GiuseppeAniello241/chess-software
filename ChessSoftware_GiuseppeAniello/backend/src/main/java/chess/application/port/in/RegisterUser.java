package chess.application.port.in;

import chess.domain.User;

public interface RegisterUser {

    User register(String name);
}
