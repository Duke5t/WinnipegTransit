use cs3380;
ALTER USER brules
WITH DEFAULT_SCHEMA = brules;

DROP TABLE IF EXISTS brules.Spanning;
DROP TABLE IF EXISTS brules.PassedUp;
DROP TABLE IF EXISTS brules.OnTimePerformance;
DROP TABLE IF EXISTS brules.Boardings;
DROP TABLE IF EXISTS brules.FullBus;
DROP TABLE IF EXISTS brules.Route;
DROP TABLE IF EXISTS brules.Weather;

DROP TABLE IF EXISTS Spanning;
DROP TABLE IF EXISTS PassedUp;
DROP TABLE IF EXISTS OnTimePerformance;
DROP TABLE IF EXISTS Boardings;
DROP TABLE IF EXISTS FullBus;
DROP TABLE IF EXISTS Route;
DROP TABLE IF EXISTS Weather;

-- CREATE TABLE dbo.Routes (
--     routeNumber INT PRIMARY KEY
-- );

-- SELECT DB_NAME();

CREATE TABLE Route (
    routeNumber CHAR(30) NOT NULL,
    name CHAR(100),
    destination CHAR(100),
    PRIMARY KEY(routeNumber)
);

CREATE TABLE Weather (
    weatherDate DATE NOT NULL,
    meanTemperature REAL,
    precipitationSum REAL,
    rainSum REAL,
    snowfallSum REAL,
    PRIMARY KEY(weatherDate)
);

CREATE TABLE FullBus (
    passUpID INTEGER NOT NULL,
    location CHAR(100),
    passUpType CHAR(100),
    date DATE,
    time TIME,
    routeNumber CHAR(30),
    PRIMARY KEY(passUpID),
    FOREIGN KEY (date) REFERENCES Weather(weatherDate),
    FOREIGN KEY (routeNumber) REFERENCES ROUTE(routeNumber)
);

-- I dont think this table needs to exist after changes.
-- CREATE TABLE PassedUp (
--     date DATE,
--     time TIME,
--     routeNumber INTEGER,
--     passUpID INTEGER,
--     PRIMARY KEY(routeNumber, passUpID),
--     FOREIGN KEY (routeNumber) references Route(routeNumber),
--     FOREIGN KEY (passUpID) references FullBus(passUpID)
-- );

CREATE TABLE Boardings (
    sID INTEGER IDENTITY(1,1) PRIMARY KEY,
    startDate DATE,
    endDate DATE,
    stopNumber INTEGER,
    timeOfDay CHAR(20),
    averageBoardings REAL,
    averageAlightings REAL,
    routeNumber CHAR(30),
    FOREIGN KEY (routeNumber) references Route(routeNumber)
);

CREATE TABLE Spanning (
    sID INTEGER NOT NULL,
    weatherDate DATE NOT NULL,
    PRIMARY KEY (sID, weatherDate),
    FOREIGN KEY (sID) REFERENCES Boardings(sID),
    FOREIGN KEY (weatherDate) REFERENCES Weather(weatherDate)
);

CREATE TABLE OnTimePerformance (
    performanceID CHAR(250) NOT NULL,
    dayType CHAR(25),
    date DATE,
    lateStops INTEGER,
    onTimeStops INTEGER,
    earlyStops INTEGER,
    routeNumber CHAR(30),

    PRIMARY KEY(performanceID),
    FOREIGN KEY(date) REFERENCES Weather(weatherDate),
    FOREIGN KEY(routeNumber) REFERENCES Route(routeNumber)
)

-- INSERT INTO Route values(12, 'first', 'union');
-- SELECT * FROM Route;