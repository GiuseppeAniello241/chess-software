package chess.adapter.sqlite;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Reúne lo común a los repositorios: abrir la conexión y lanzar consultas
public class Database {

    private final String url;

    public Database(Path file) {
        createFolder(file.toAbsolutePath().getParent());
        this.url = "jdbc:sqlite:" + file;
        createTables();
    }

    void update(String sql, Object... values) {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = prepare(connection, sql, values)) {
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error al guardar en la base de datos", e);
        }
    }

    <T> List<T> query(String sql, RowReader<T> reader, Object... values) {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = prepare(connection, sql, values);
             ResultSet row = statement.executeQuery()) {
            List<T> results = new ArrayList<>();
            while (row.next()) results.add(reader.read(row));
            return results;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al leer la base de datos", e);
        }
    }

    private PreparedStatement prepare(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) statement.setObject(i + 1, values[i]);
        return statement;
    }

    private void createTables() {
        for (String sql : readSchema().split(";"))
            if (!sql.isBlank()) update(sql);
    }

    private static String readSchema() {
        try (InputStream file = Database.class.getResourceAsStream("/schema.sql")) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void createFolder(Path folder) {
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    interface RowReader<T> {
        T read(ResultSet row) throws SQLException;
    }
}
