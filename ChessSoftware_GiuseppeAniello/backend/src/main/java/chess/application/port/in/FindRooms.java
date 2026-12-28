package chess.application.port.in;

import chess.domain.Room;

import java.util.List;

public interface FindRooms {

    List<Room> waiting();

    Room byCode(String code);
}
