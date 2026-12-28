package chess.domain;

public record User(String id, String name) {

    private static final int MAX_NAME = 20;

    public User {
        if (name == null || name.isBlank() || name.length() > MAX_NAME)
            throw new IllegalArgumentException("El nombre debe tener entre 1 y " + MAX_NAME + " caracteres");
    }
}
