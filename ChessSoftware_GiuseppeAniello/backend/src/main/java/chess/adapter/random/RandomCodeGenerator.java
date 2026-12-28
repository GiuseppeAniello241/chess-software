package chess.adapter.random;

import chess.application.port.out.RoomCodeGenerator;

import java.security.SecureRandom;
import java.util.Random;
import java.util.stream.Collectors;

public class RandomCodeGenerator implements RoomCodeGenerator {

    // sin 0, O, 1 ni I para que el código no se lea mal
    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 5;

    private final Random random = new SecureRandom();

    @Override
    public String next() {
        return random.ints(LENGTH, 0, LETTERS.length())
                .mapToObj(i -> String.valueOf(LETTERS.charAt(i)))
                .collect(Collectors.joining());
    }
}
