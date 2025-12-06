package com.example.musiclibrary.playlist.model;

import jakarta.persistence.*;

@Entity
@Table(name = "PlaylistSongs")
public class PlaylistSong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "PlaylistId", nullable = false)
    private Integer playlistId;

    @Column(name = "SongId", nullable = false)
    private Integer songId;

    // getters/setters

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getPlaylistId() { return playlistId; }
    public void setPlaylistId(Integer playlistId) { this.playlistId = playlistId; }

    public Integer getSongId() { return songId; }
    public void setSongId(Integer songId) { this.songId = songId; }
}
