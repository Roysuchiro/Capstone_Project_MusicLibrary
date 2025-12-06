package com.example.musiclibrary.song.service;

import com.example.musiclibrary.song.model.SongsLibrary;
import com.example.musiclibrary.song.model.SongsLibrary.SongStatus;
import com.example.musiclibrary.song.model.SongsLibrary.SongType;
import com.example.musiclibrary.song.repository.SongsLibraryRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SongService {

    private final SongsLibraryRepository songsRepository;

    public SongService(SongsLibraryRepository songsRepository) {
        this.songsRepository = songsRepository;
    }

    // ----------------------------------------------------------
    // ADD SONG (Admin-service will trigger notifications)
    // ----------------------------------------------------------
    public SongsLibrary addSong(SongsLibrary song) {

        // Set defaults like monolith
        if (song.getSongStatus() == null) {
            song.setSongStatus(SongStatus.AVAILABLE);
        }
        if (song.getSongType() == null) {
            song.setSongType(SongType.FREE);
        }

        // Generate new songId (monolith logic)
        Integer maxSongId = songsRepository.findMaxSongId();
        int nextSongId = (maxSongId == null) ? 1 : maxSongId + 1;

        song.setSongId(nextSongId);

        // Save into DB
        return songsRepository.save(song);
    }

    // ----------------------------------------------------------
    // GET AVAILABLE SONGS
    // ----------------------------------------------------------
    public List<SongsLibrary> getAvailableSongs() {
        return songsRepository.findBySongStatus(SongStatus.AVAILABLE);
    }

    // ----------------------------------------------------------
    // GET FREE SONGS
    // ----------------------------------------------------------
    public List<SongsLibrary> getFreeSongs() {
        return songsRepository.findBySongType(SongType.FREE);
    }

    // ----------------------------------------------------------
    // GET ALL SONGS
    // ----------------------------------------------------------
    public List<SongsLibrary> getAllSongs() {
        return songsRepository.findAll();
    }

    // ----------------------------------------------------------
    // DELETE SONG
    // ----------------------------------------------------------
    public void deleteSong(Integer id) {
        if (!songsRepository.existsById(id)) {
            throw new EntityNotFoundException("Song not found");
        }
        songsRepository.deleteById(id);
    }

    // ----------------------------------------------------------
    // UPDATE SONG STATUS (AVAILABLE / NOTAVAILABLE)
    // ----------------------------------------------------------
    public SongsLibrary updateSongStatus(Integer songId, String status) {

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        SongsLibrary song = songsRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found"));

        SongStatus newStatus;

        try {
            newStatus = SongStatus.valueOf(status.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        song.setSongStatus(newStatus);
        return songsRepository.save(song);
    }
}

