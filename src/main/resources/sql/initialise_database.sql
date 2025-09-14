DROP TABLE IF EXISTS trips;
CREATE TABLE IF NOT EXISTS trips (
    trip_id INTEGER PRIMARY KEY AUTOINCREMENT,
    trip_name VARCHAR(255) NOT NULL,
    gear_list TEXT,
    notes TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    route INTEGER,
    is_completed INTEGER CHECK (bookable in (0,1)),
    FOREIGN KEY (route) REFERENCES routes(route_id)
);

DROP TABLE IF EXISTS cultural_content;
CREATE TABLE IF NOT EXISTS cultural_content (
    content_id INTEGER PRIMARY KEY AUTOINCREMENT,
    image VARCHAR(255),
    text_info TEXT,
    url VARCHAR(255) UNIQUE,
    campsite INTEGER,
    hut INTEGER,
    route INTEGER,
    FOREIGN KEY (campsite) REFERENCES campsites(camp_id),
    FOREIGN KEY (hut) REFERENCES huts(hut_id),
    FOREIGN KEY (route) REFERENCES routes(route_id)
);

DROP TABLE IF EXISTS campsites;
CREATE TABLE IF NOT EXISTS campsites (
    camp_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(64) NOT NULL UNIQUE,
    description TEXT,
    longitude REAL NOT NULL,
    latitude REAL NOT NULL,
    place VARCHAR(128),
    region VARCHAR(128) NOT NULL,
    bookable INTEGER CHECK (bookable in (0,1)),
    facilities VARCHAR(255) NOT NULL,
    category VARCHAR(16),
    activities VARCHAR(255),
    accessible_vehicles VARCHAR(64),
    webpage VARCHAR(255) UNIQUE,
    thumbnail VARCHAR(225),
    UNIQUE (longitude, latitude)
);

DROP TABLE IF EXISTS huts;
CREATE TABLE IF NOT EXISTS huts (
    hut_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(64) NOT NULL UNIQUE,
    description TEXT,
    longitude REAL NOT NULL,
    latitude REAL NOT NULL,
    place VARCHAR(128),
    region VARCHAR(128) NOT NULL,
    bookable INTEGER CHECK (bookable in (0,1)),
    facilities VARCHAR(255),
    url VARCHAR(255) UNIQUE,
    thumbnail VARCHAR(225),
    UNIQUE (longitude, latitude)
);

DROP TABLE IF EXISTS routes;
CREATE TABLE IF NOT EXISTS routes (
    route_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(64) NOT NULL UNIQUE,
    description TEXT,
    longitude REAL NOT NULL,
    latitude REAL NOT NULL,
    difficulty VARCHAR(64) NOT NULL,
    completion_time VARCHAR(64),
    url VARCHAR(255) UNIQUE,
    thumbnail VARCHAR(225),
    UNIQUE (longitude, latitude)
);

