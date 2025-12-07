package com.example.musiclibrary.playlist.service;

import com.example.musiclibrary.playlist.client.UserClient;
import com.example.musiclibrary.playlist.client.SongClient;
import com.example.musiclibrary.playlist.dto.PlaylistSongDetailsDTO;
import com.example.musiclibrary.playlist.dto.SongView;
import com.example.musiclibrary.playlist.model.Playlist;
import com.example.musiclibrary.playlist.model.PlaylistSong;
import com.example.musiclibrary.playlist.repository.PlaylistRepository;
import com.example.musiclibrary.playlist.repository.PlaylistSongRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistSongRepository playlistSongRepository;
    private final UserClient userClient;
    private final SongClient songClient;

    public PlaylistService(
            PlaylistRepository playlistRepository,
            PlaylistSongRepository playlistSongRepository,
            UserClient userClient,
            SongClient songClient
    ) {
        this.playlistRepository = playlistRepository;
        this.playlistSongRepository = playlistSongRepository;
        this.userClient = userClient;
        this.songClient = songClient;
    }

    // ---------------------------------------------------------
    // CREATE PLAYLIST
    // ---------------------------------------------------------
    public Playlist createPlaylist(Integer userId, String name, String genre, String token) {

        if (!userClient.userExists(userId, token)) {
            throw new EntityNotFoundException("USER_NOT_FOUND");
        }

        Playlist p = new Playlist();
        p.setUserId(userId);
        p.setPlaylistName(name);
        p.setGenre(genre);
        p.setCreatedAt(LocalDateTime.now());

        return playlistRepository.save(p);
    }

    // ---------------------------------------------------------
    // GET ALL PLAYLISTS FOR USER
    // ---------------------------------------------------------
    public List<Playlist> getPlaylistsForUser(Integer userId,String token) {

        if (!userClient.userExists(userId,token)) {
            throw new EntityNotFoundException("USER_NOT_FOUND");
        }

        return playlistRepository.findByUserId(userId);
    }

    // ---------------------------------------------------------
    // ADD SONG TO PLAYLIST
    // ---------------------------------------------------------
    public PlaylistSong addSongToPlaylist(Integer playlistId, Integer libraryId) {

        if (!playlistRepository.existsById(playlistId)) {
            throw new EntityNotFoundException("PLAYLIST_NOT_FOUND");
        }

        // Use libraryId for existence check too
        if (!songClient.songExists(libraryId)) {
            throw new EntityNotFoundException("SONG_NOT_FOUND");
        }

        PlaylistSong ps = new PlaylistSong();
        ps.setPlaylistId(playlistId);
        ps.setSongId(libraryId);   // this matches FK to SongsLibrary.LibraryId

        return playlistSongRepository.save(ps);
    }


    // ---------------------------------------------------------
    // FETCH RAW SONGS FOR PLAYLIST
    // ---------------------------------------------------------
    public List<SongView> getSongsForPlaylist(Integer playlistId) {

        if (!playlistRepository.existsById(playlistId)) {
            throw new EntityNotFoundException("PLAYLIST_NOT_FOUND");
        }

        List<PlaylistSong> links = playlistSongRepository.findByPlaylistId(playlistId);

        List<Integer> songIds = links.stream()
                .map(PlaylistSong::getSongId)
                .toList();

        if (songIds.isEmpty()) return List.of();

        return songClient.getSongsByIds(songIds);
    }

    // ---------------------------------------------------------
    // FETCH DETAILED SONGS FOR PLAYLIST
    // ---------------------------------------------------------
    public List<PlaylistSongDetailsDTO> getSongDetailsForPlaylist(Integer playlistId) {

        if (!playlistRepository.existsById(playlistId)) {
            throw new EntityNotFoundException("PLAYLIST_NOT_FOUND");
        }

        List<PlaylistSong> links = playlistSongRepository.findByPlaylistId(playlistId);

        List<Integer> songIds = links.stream()
                .map(PlaylistSong::getSongId)
                .toList();

        if (songIds.isEmpty()) return List.of();

        List<SongView> songs = songClient.getSongsByIds(songIds);

        // Map by songId for fast lookup
        Map<Integer, SongView> songMap = new HashMap<>();
        for (SongView s : songs) {
            songMap.put(s.getSongId(), s);
        }

        // build final DTO list
        List<PlaylistSongDetailsDTO> result = new ArrayList<>();

        for (PlaylistSong link : links) {
            SongView s = songMap.get(link.getSongId());
            if (s == null) continue;

            PlaylistSongDetailsDTO dto = new PlaylistSongDetailsDTO();
            dto.setLinkId(link.getId());
            dto.setSongId(s.getSongId());
            dto.setSongName(s.getSongName());
            dto.setSinger(s.getSinger());
            dto.setMusicDirector(s.getMusicDirector());
            dto.setAlbumName(s.getAlbumName());

            result.add(dto);
        }

        return result;
    }

    // ---------------------------------------------------------
    // DELETE SINGLE SONG FROM PLAYLIST
    // ---------------------------------------------------------
    public void deletePlaylistSong(Integer linkId) {

        if (!playlistSongRepository.existsById(linkId)) {
            throw new EntityNotFoundException("PLAYLIST_SONG_NOT_FOUND");
        }

        playlistSongRepository.deleteById(linkId);
    }

    // ---------------------------------------------------------
    // DELETE ALL SONGS IN PLAYLIST
    // ---------------------------------------------------------
    public void deleteSongsByPlaylistId(Integer playlistId) {

        if (!playlistRepository.existsById(playlistId)) {
            throw new EntityNotFoundException("PLAYLIST_NOT_FOUND");
        }

        playlistSongRepository.deleteByPlaylistId(playlistId);
    }

    // ---------------------------------------------------------
    // DELETE PLAYLIST (AND ITS SONGS)
    // ---------------------------------------------------------
    @Transactional
    public boolean deletePlaylist(Integer playlistId) {

        if (!playlistRepository.existsById(playlistId)) {
            return false;
        }

        playlistSongRepository.deleteByPlaylistId(playlistId);
        playlistRepository.deleteById(playlistId);

        return true;
    }
}

