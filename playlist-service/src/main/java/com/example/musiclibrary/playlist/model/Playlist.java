package com.example.musiclibrary.playlist.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Playlists")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PlaylistId")
    private Integer playlistId;

    @Column(name = "UserId", nullable = false)
    private Integer userId;

    @Column(name = "PlaylistName", nullable = false)
    private String playlistName;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt;
    
    @Column(name = "Genre")
    private String genre;
    
    @PrePersist
    public void onCreate() {
        if (createdAt == null)
            createdAt = LocalDateTime.now();
    }

    // getters/setters

    public Integer getPlaylistId() { return playlistId; }
    public void setPlaylistId(Integer playlistId) { this.playlistId = playlistId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getPlaylistName() { return playlistName; }
    public void setPlaylistName(String playlistName) { this.playlistName = playlistName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getGenre() {
        return genre;
    }
    public void setGenre(String genre) {
        this.genre = genre;
    }
}
