CREATE TABLE IF NOT EXISTS users (
    id   TEXT PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS rooms (
    code      TEXT PRIMARY KEY,
    host_id   TEXT NOT NULL REFERENCES users (id),
    guest_id  TEXT REFERENCES users (id),
    status    TEXT NOT NULL,
    start_fen TEXT NOT NULL,
    game_id   TEXT
);
