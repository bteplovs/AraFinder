DROP TABLE IF EXISTS trips;
--SPLIT
CREATE TABLE IF NOT EXISTS trips (
    tripNumber INTEGER PRIMARY KEY AUTOINCREMENT,
    gearList TEXT,
    notes TEXT,
    startDate DATE,
    endDate Date
);
--SPLIT
DROP TABLE IF EXISTS culturalContent;
--SPLIT
CREATE TABLE IF NOT EXISTS culturalContent (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    image BLOB,
    textInfo TEXT,
    URL VARCHAR(255),
    mapElement INTEGER,
    FOREIGN KEY (mapElement) REFERENCES mapElement(elementID)
);
--SPLIT
DROP TABLE IF EXISTS mapElement;
--SPLIT
CREATE TABLE IF NOT EXISTS mapElement (
    elementID INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(255),
    description TEXT,
    longitude REAL,
    latitude REAL,
    difficulty VARCHAR(64),
    completionTime VARCHAR(64),
    place VARCHAR(128),
    region VARCHAR(128),
    bookable INTEGER,
    facilities VARCHAR(255),
    category VARCHAR(16),
    activities VARCHAR(255),
    accessibleVehicles VARCHAR(64),
    elementType VARCHAR(16),
    UNIQUE (longitude, latitude)
);
--SPLIT
DROP TABLE IF EXISTS tripTracks;
--SPLIT
CREATE TABLE IF NOT EXISTS tripTracks (
    trip INTEGER,
    mapElement INTEGER,
    FOREIGN KEY (trip) REFERENCES trips(tripNumber),
    FOREIGN KEY (mapElement) REFERENCES mapElement(elementID)
);