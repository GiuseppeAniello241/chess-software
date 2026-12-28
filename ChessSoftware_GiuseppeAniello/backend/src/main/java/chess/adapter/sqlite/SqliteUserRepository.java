package chess.adapter.sqlite;

import chess.application.port.out.UserRepository;
import chess.domain.User;

import java.util.Optional;

public class SqliteUserRepository implements UserRepository {

    private final Database database;

    public SqliteUserRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(User user) {
        database.update("INSERT INTO users (id, name) VALUES (?, ?)", user.id(), user.name());
    }

    @Override
    public Optional<User> find(String id) {
        return database.query("SELECT id, name FROM users WHERE id = ?",
                row -> new User(row.getString("id"), row.getString("name")), id).stream().findFirst();
    }
}
