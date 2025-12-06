package com.example.musiclibrary.playlist.client;

import com.example.musiclibrary.playlist.dto.SongView;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class SongClient {

    private final RestTemplate restTemplate;
    private final String BASE_URL = "http://localhost:7103/api/songs";

    public SongClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // -----------------------------------------------------------
    // CHECK IF SONG EXISTS (by songId via /bulk?ids=...)
    // -----------------------------------------------------------
   
    public boolean songExists(Integer songId) {
        try {
            String url = BASE_URL + "/bulk?ids=" + songId;
         

            ResponseEntity<List> response =
                    restTemplate.exchange(url, HttpMethod.GET, null, List.class);

            List<?> body = response.getBody();
            boolean exists = response.getStatusCode().is2xxSuccessful()
                    && body != null
                    && !body.isEmpty();

           
            return exists;
        } catch (Exception e) {
            System.out.println("songExists error for " + songId + ": " + e.getMessage());
            return false;
        }
    }


    // -----------------------------------------------------------
    // GET SONGS BY MULTIPLE IDs (via /bulk?ids=1&ids=2...)
    // -----------------------------------------------------------
    public List<SongView> getSongsByIds(List<Integer> songIds) {

        if (songIds == null || songIds.isEmpty()) return List.of();

        // Build URL: /bulk?ids=1&ids=2&ids=3
        StringBuilder sb = new StringBuilder(BASE_URL).append("/bulk?");
        for (int i = 0; i < songIds.size(); i++) {
            if (i > 0) sb.append("&");
            sb.append("ids=").append(songIds.get(i));
        }
        String url = sb.toString();

        ResponseEntity<List> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                List.class
        );

        List<Map<String, Object>> rawList = response.getBody();
        if (rawList == null) return List.of();

        List<SongView> result = new ArrayList<>();

        for (Map<String, Object> map : rawList) {
            SongView s = new SongView();

            Object libIdObj = map.get("libraryId");
            if (libIdObj instanceof Number) {
                s.setLibraryId(((Number) libIdObj).intValue());
            }

            Object idObj = map.get("songId");
            if (idObj instanceof Number) {
                s.setSongId(((Number) idObj).intValue());
            }

            s.setSongName((String) map.get("songName"));
            s.setMusicDirector((String) map.get("musicDirector"));
            s.setSinger((String) map.get("singer"));
            s.setAlbumName((String) map.get("albumName"));

            result.add(s);
        }

        return result;
    }
}


