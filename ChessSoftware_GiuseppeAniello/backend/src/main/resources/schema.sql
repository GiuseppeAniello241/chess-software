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

CREATE TABLE IF NOT EXISTS games (
    id          TEXT PRIMARY KEY,
    white_id    TEXT NOT NULL REFERENCES users (id),
    black_id    TEXT NOT NULL REFERENCES users (id),
    start_fen   TEXT NOT NULL,
    status      TEXT NOT NULL,
    result      TEXT,
    reason      TEXT,
    started_at  TEXT NOT NULL,
    finished_at TEXT
);

CREATE TABLE IF NOT EXISTS moves (
    game_id     TEXT NOT NULL REFERENCES games (id),
    ply         INTEGER NOT NULL,
    from_square TEXT NOT NULL,
    to_square   TEXT NOT NULL,
    played_at   TEXT NOT NULL,
    PRIMARY KEY (game_id, ply)
);
