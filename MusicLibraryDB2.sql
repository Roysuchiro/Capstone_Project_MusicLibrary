-- Drop the database if it already exists
DROP DATABASE IF EXISTS music_library;

-- Create new database
CREATE DATABASE music_library;

-- Use the database
USE music_library;

-----------------------------------------------------------
-- ADMIN TABLE
-----------------------------------------------------------

CREATE TABLE Admin (
    AdminId INT AUTO_INCREMENT PRIMARY KEY,
    AdminName VARCHAR(100) NOT NULL,
    UserName VARCHAR(50) NOT NULL UNIQUE,
    Password VARCHAR(255) NOT NULL,
    Email VARCHAR(100) NOT NULL UNIQUE,
    MobileNo VARCHAR(15) NOT NULL,
    AdminStatus ENUM('YES','NO') NOT NULL DEFAULT 'YES'
);

-----------------------------------------------------------
-- SONGS LIBRARY TABLE
-----------------------------------------------------------

CREATE TABLE SongsLibrary (
    LibraryId INT AUTO_INCREMENT PRIMARY KEY,
    SongId INT NOT NULL,
    SongName VARCHAR(150) NOT NULL,
    MusicDirector VARCHAR(100),
    Singer VARCHAR(150),
    ReleaseDate DATE,
    AlbumName VARCHAR(150),
    SongType ENUM('FREE','PREMIUM') NOT NULL DEFAULT 'FREE',
    SongStatus ENUM('AVAILABLE','NOTAVAILABLE') NOT NULL DEFAULT 'AVAILABLE'
);

-----------------------------------------------------------
-- USERS TABLE (FIXED)
-- Ensures no NOT NULL fields are missing during insert
-----------------------------------------------------------

CREATE TABLE Users (
    UserId INT AUTO_INCREMENT PRIMARY KEY,
    FirstName VARCHAR(100) NOT NULL,
    LastName VARCHAR(100),                   -- NULL allowed
    UserName VARCHAR(50) NOT NULL UNIQUE,
    Password VARCHAR(255) NOT NULL,
    Email VARCHAR(100) NOT NULL UNIQUE,
    Mobile VARCHAR(15) NOT NULL,
    Address1 VARCHAR(255),
    Address2 VARCHAR(255),
    City VARCHAR(100),
    State VARCHAR(100),
    ZipCode VARCHAR(20),
    Country VARCHAR(100),
    Status ENUM('YES','NO') NOT NULL DEFAULT 'YES'
);

alter table SongsLibrary
modify column SongId int not null auto_increment;