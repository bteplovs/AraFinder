--Note: This is a placeholder table
CREATE TABLE IF NOT EXISTS point
(
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    name      VARCHAR(255) NOT NULL,
    latitude  DOUBLE       NOT NULL,
    longitude DOUBLE       NOT NULL
);

