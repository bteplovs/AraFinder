CREATE TABLE IF NOT EXISTS trips
(
    trip_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    trip_name     VARCHAR(255) NOT NULL,
    gear_list     TEXT,
    notes         TEXT,
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    walking_route INTEGER,
    is_completed  INTEGER CHECK (is_completed in (0, 1)),
    FOREIGN KEY (walking_route) REFERENCES walking_routes (route_id)
);

CREATE TABLE IF NOT EXISTS cultural_content
(
    content_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    image         VARCHAR(255),
    text_info     VARCHAR(255)      NOT NULL,
    maori_text_info VARCHAR(255)    NOT NULL,
    url           VARCHAR(255),
    campsite      INTEGER,
    hut           INTEGER,
    walking_route INTEGER,
    FOREIGN KEY (campsite) REFERENCES campsites (camp_id),
    FOREIGN KEY (hut) REFERENCES huts (hut_id),
    FOREIGN KEY (walking_route) REFERENCES walking_routes (route_id),
    -- NOTE: check that only one of the fk are set at any given time
    CONSTRAINT chk_single_reference CHECK (
        (campsite IS NOT NULL AND hut IS NULL AND walking_route IS NULL) OR
        (campsite IS NULL AND hut IS NOT NULL AND walking_route IS NULL) OR
        (campsite IS NULL AND hut IS NULL AND walking_route IS NOT NULL)
        )
);

CREATE TABLE IF NOT EXISTS campsites
(
    camp_id             INTEGER PRIMARY KEY AUTOINCREMENT,
    name                VARCHAR(64)  NOT NULL,
    description         TEXT,
    longitude           REAL         NOT NULL,
    latitude            REAL         NOT NULL,
    elevation           REAL         NOT NULL,
    region              VARCHAR(128) NOT NULL,
    place               VARCHAR(128),
    bookable            INTEGER CHECK (bookable in (0, 1)),
    facilities          VARCHAR(255) NOT NULL,
    category            VARCHAR(16),
    activities          VARCHAR(255),
    accessible_vehicles VARCHAR(64),
    webpage             VARCHAR(255),
    thumbnail           VARCHAR(225),
    UNIQUE (longitude, latitude, elevation)
);

CREATE TABLE IF NOT EXISTS huts
(
    hut_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    name        VARCHAR(64)  NOT NULL,
    description TEXT,
    longitude   REAL         NOT NULL,
    latitude    REAL         NOT NULL,
    elevation   REAL         NOT NULL,
    region      VARCHAR(128) NOT NULL,
    place       VARCHAR(128),
    bookable    INTEGER CHECK (bookable in (0, 1)),
    facilities  VARCHAR(255),
    webpage     VARCHAR(255),
    thumbnail   VARCHAR(225),
    UNIQUE (longitude, latitude, elevation)
);

CREATE TABLE IF NOT EXISTS walking_routes
(
    route_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    name        VARCHAR(64)  NOT NULL,
    description TEXT,
    longitude   REAL         NOT NULL,
    latitude    REAL         NOT NULL,
    elevation   REAL         NOT NULL,
    route       TEXT,
    difficulty  VARCHAR(64)  NOT NULL,
    region      VARCHAR(128) NOT NULL,
    minTime     INTEGER,
    maxTime     INTEGER,
    length      INTEGER,
    routeType   VARCHAR(32),
    webpage     VARCHAR(255),
    thumbnail   VARCHAR(225)
);

