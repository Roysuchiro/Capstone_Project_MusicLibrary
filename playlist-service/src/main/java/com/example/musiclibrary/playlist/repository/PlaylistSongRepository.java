package com.example.musiclibrary.playlist.repository;

import com.example.musiclibrary.playlist.model.PlaylistSong;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaylistSongRepository extends JpaRepository<PlaylistSong, Integer> {
    List<PlaylistSong> findByPlaylistId(Integer playlistId);
    void deleteByPlaylistId(Integer playlistId);

}
