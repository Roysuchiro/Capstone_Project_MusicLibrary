-- PLAYLISTS: one row per playlist
CREATE TABLE Playlists (
    PlaylistId INT AUTO_INCREMENT PRIMARY KEY,
    UserId INT NOT NULL,
    PlaylistName VARCHAR(150) NOT NULL,
    CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (UserId) REFERENCES Users(UserId)
);

-- PLAYLIST_SONGS: links playlists to songs
CREATE TABLE PlaylistSongs (
    Id INT AUTO_INCREMENT PRIMARY KEY,
    PlaylistId INT NOT NULL,
    SongId INT NOT NULL,
    FOREIGN KEY (PlaylistId) REFERENCES Playlists(PlaylistId),
    FOREIGN KEY (SongId) REFERENCES SongsLibrary(LibraryId)
);
