package com.example.musiclibrary.song.controller;

import com.example.musiclibrary.song.model.SongsLibrary;
import com.example.musiclibrary.song.model.SongsLibrary.SongStatus;
import com.example.musiclibrary.song.model.SongsLibrary.SongType;
import com.example.musiclibrary.song.repository.SongsLibraryRepository;
import com.example.musiclibrary.song.service.SongService;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
@CrossOrigin(origins = "*") // UI / Admin panels can access it
public class SongController {

    private final SongService service;
    private final SongsLibraryRepository songsRepository;

    public SongController(SongService service,SongsLibraryRepository songsRepository) {
        this.service = service;
        this.songsRepository=songsRepository;
    }

    // ------------------------------------------------------------
    // GET ALL SONGS
    // ------------------------------------------------------------
    @GetMapping("/all")
    public ResponseEntity<List<SongsLibrary>> getAllSongs() {
        return ResponseEntity.ok(service.getAllSongs());
    }

    // ------------------------------------------------------------
    // GET AVAILABLE SONGS
    // ------------------------------------------------------------
    @GetMapping("/available")
    public ResponseEntity<List<SongsLibrary>> getAvailableSongs() {
        return ResponseEntity.ok(service.getAvailableSongs());
    }

    // ------------------------------------------------------------
    // GET FREE SONGS
    // ------------------------------------------------------------
    @GetMapping("/free")
    public ResponseEntity<List<SongsLibrary>> getFreeSongs() {
        return ResponseEntity.ok(service.getFreeSongs());
    }

    // ------------------------------------------------------------
    // ADD NEW SONG
    // ------------------------------------------------------------
    @PostMapping("/add")
    public ResponseEntity<SongsLibrary> addSong(@RequestBody SongsLibrary song) {
        SongsLibrary savedSong = service.addSong(song);
        return ResponseEntity.ok(savedSong);
    }

    // ------------------------------------------------------------
    // DELETE SONG
    // ------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSong(@PathVariable Integer id) {
        try {
            service.deleteSong(id);
            return ResponseEntity.ok("Song deleted");
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("Song not found");
        }
    }

    // ------------------------------------------------------------
    // UPDATE SONG STATUS
    // ------------------------------------------------------------
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateSongStatus(
            @PathVariable Integer id,
            @RequestParam String status) {

        try {
            return ResponseEntity.ok(service.updateSongStatus(id, status));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("Song not found");
        }
    }
    
    @GetMapping("/bulk")
    public List<SongsLibrary> getBulkSongs(@RequestParam List<Integer> ids) {
        return songsRepository.findBySongIdIn(ids);
    }

}
