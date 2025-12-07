package com.example.musiclibrary.playlist.controller;

import com.example.musiclibrary.playlist.dto.PlaylistSongDetailsDTO;
import com.example.musiclibrary.playlist.model.Playlist;
import com.example.musiclibrary.playlist.model.PlaylistSong;
import com.example.musiclibrary.playlist.service.PlaylistService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@CrossOrigin(origins = "*")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    // --------------------------------------------------------------------
    // CREATE PLAYLIST
    // --------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createPlaylist(
    		@RequestHeader("Authorization") String token,
            @RequestParam Integer userId,
            @RequestParam String name,
            @RequestParam(required = false) String genre) {

        try {
            Playlist p = playlistService.createPlaylist(userId, name, genre,token);
            return ResponseEntity.ok(p);
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("USER_NOT_FOUND");
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("PLAYLIST_CREATE_FAILED");
        }
    }

    // --------------------------------------------------------------------
    // GET ALL PLAYLISTS FOR USER
    // --------------------------------------------------------------------
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserPlaylists(@RequestHeader("Authorization") String token, @PathVariable Integer userId) {

        try {
            List<Playlist> list = playlistService.getPlaylistsForUser(userId,token);
            return ResponseEntity.ok(list);
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("USER_NOT_FOUND");
        }
    }

 // --------------------------------------------------------------------
 // ADD SONG TO PLAYLIST
 // --------------------------------------------------------------------
    @PostMapping("/{playlistId}/songs")
    public ResponseEntity<?> addSongToPlaylist(
            @PathVariable Integer playlistId,
            @RequestParam Integer songId) {

        try {
            PlaylistSong ps = playlistService.addSongToPlaylist(playlistId, songId);
            return ResponseEntity.ok(ps);
        } catch (EntityNotFoundException ex) {
            System.out.println("EntityNotFoundException in controller: " + ex.getMessage());
            String msg = ex.getMessage();

            if ("SONG_NOT_FOUND".equals(msg)) {
                return ResponseEntity.status(404).body("Song not found or not available");
            }
            if ("PLAYLIST_NOT_FOUND".equals(msg)) {
                return ResponseEntity.status(404).body("Playlist not found");
            }
            return ResponseEntity.status(404).body(msg);
        } catch (Exception ex) {
            ex.printStackTrace(); // <-- see the real cause
            return ResponseEntity.status(500).body("SONG_ADD_FAILED");
        }
    }


    // --------------------------------------------------------------------
    // REMOVE ONE SONG (DELETE PlaylistSong link)
    // --------------------------------------------------------------------
    @DeleteMapping("/songs/{id}")
    public ResponseEntity<?> removeSongFromPlaylist(@PathVariable Integer id) {
        try {
            playlistService.deletePlaylistSong(id);
            return ResponseEntity.ok("SONG_REMOVED_FROM_PLAYLIST");
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("PLAYLIST_SONG_NOT_FOUND");
        }
    }

    // --------------------------------------------------------------------
    // CLEAR ALL SONGS FROM PLAYLIST
    // --------------------------------------------------------------------
    @DeleteMapping("/{playlistId}/songs/all")
    public ResponseEntity<?> clearPlaylist(@PathVariable Integer playlistId) {
        try {
            playlistService.deleteSongsByPlaylistId(playlistId);
            return ResponseEntity.ok("PLAYLIST_SONGS_CLEARED");
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("PLAYLIST_NOT_FOUND");
        }
    }

    // --------------------------------------------------------------------
    // DELETE PLAYLIST
    // --------------------------------------------------------------------
    @DeleteMapping("/{playlistId}")
    public ResponseEntity<?> deletePlaylist(@PathVariable Integer playlistId) {
        boolean deleted = playlistService.deletePlaylist(playlistId);

        return deleted
                ? ResponseEntity.ok("PLAYLIST_DELETED")
                : ResponseEntity.status(404).body("PLAYLIST_NOT_FOUND");
    }

    // --------------------------------------------------------------------
    // GET RAW PLAYLIST SONGS (List<SongView>)
    // --------------------------------------------------------------------
    @GetMapping("/{playlistId}/songs")
    public ResponseEntity<?> getPlaylistSongs(@PathVariable Integer playlistId) {
        try {
            return ResponseEntity.ok(playlistService.getSongsForPlaylist(playlistId));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("PLAYLIST_NOT_FOUND");
        }
    }

    // --------------------------------------------------------------------
    // GET SONG DETAILS FOR PLAYLIST
    // --------------------------------------------------------------------
    @GetMapping("/{playlistId}/songs/details")
    public ResponseEntity<?> getPlaylistSongDetails(@PathVariable Integer playlistId) {
        try {
            List<PlaylistSongDetailsDTO> list = playlistService.getSongDetailsForPlaylist(playlistId);
            return ResponseEntity.ok(list);
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("PLAYLIST_NOT_FOUND");
        }
    }
}

