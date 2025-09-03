DROP TABLE IF EXISTS trips;
CREATE TABLE IF NOT EXISTS trips (
    trip_id INTEGER PRIMARY KEY AUTOINCREMENT,
    gear_list TEXT,
    notes TEXT,
    start_date DATE,
    end_date DATE
);

DROP TABLE IF EXISTS cultural_content;
CREATE TABLE IF NOT EXISTS cultural_content (
    content_id INTEGER PRIMARY KEY AUTOINCREMENT,
    image VARCHAR(255),
    text_info TEXT,
    url VARCHAR(255),
    campsite INTEGER,
    hut INTEGER,
    track INTEGER,
    FOREIGN KEY (campsite) REFERENCES campsites(camp_id),
    FOREIGN KEY (hut) REFERENCES huts(hut_id),
    FOREIGN KEY (track) REFERENCES tracks(track_id)
);

DROP TABLE IF EXISTS campsites;
CREATE TABLE IF NOT EXISTS campsites (
    camp_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(64),
    description TEXT,
    longitude REAL,
    latitude REAL,
    place VARCHAR(128),
    region VARCHAR(128),
    bookable INTEGER,
    facilities VARCHAR(255),
    category VARCHAR(16),
    activities VARCHAR(255),
    accessible_vehicles VARCHAR(64),
    UNIQUE (longitude, latitude)
);

DROP TABLE IF EXISTS huts;
CREATE TABLE IF NOT EXISTS huts (
    hut_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(64),
    description TEXT,
    longitude REAL,
    latitude REAL,
    place VARCHAR(128),
    region VARCHAR(128),
    bookable INTEGER,
    facilities VARCHAR(255),
    UNIQUE (longitude, latitude)
);

DROP TABLE IF EXISTS tracks;
CREATE TABLE IF NOT EXISTS tracks (
    track_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(64),
    description TEXT,
    longitude REAL,
    latitude REAL,
    difficulty VARCHAR(64),
    completion_time VARCHAR(64),
    UNIQUE (longitude, latitude)
);

DROP TABLE IF EXISTS trip_tracks;
CREATE TABLE IF NOT EXISTS trip_tracks (
    trip INTEGER,
    track INTEGER,
    FOREIGN KEY (trip) REFERENCES trips(trip_id),
    FOREIGN KEY (track) REFERENCES tracks(track_id)
);