package com.example.musiclibrary.song.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.musiclibrary.song.model.SongsLibrary;

@Repository
public interface SongsLibraryRepository extends JpaRepository<SongsLibrary, Integer> {
    List<SongsLibrary> findBySongStatus(SongsLibrary.SongStatus status);
    List<SongsLibrary> findBySongType(SongsLibrary.SongType type);
    List<SongsLibrary> findBySongStatusAndSongType(SongsLibrary.SongStatus status, SongsLibrary.SongType type);
    @Query("SELECT MAX(s.songId) FROM SongsLibrary s")
    Integer findMaxSongId();
    List<SongsLibrary> findBySongIdIn(List<Integer> songIds);

}
