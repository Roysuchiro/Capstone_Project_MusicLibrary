package com.example.musiclibrary.admin.client;

import org.springframework.http.*;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;

@Component
public class SongClient {

    private final RestTemplate restTemplate;
    private final String BASE_URL = "http://localhost:7103/api/songs";

    public SongClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;

        // IMPORTANT: Prevent RestTemplate from throwing exceptions on 4xx/5xx
        this.restTemplate.setErrorHandler(new DefaultResponseErrorHandler() {
            @Override
            public void handleError(ClientHttpResponse response) throws IOException {
                // Do nothing — allow controller to receive the real response
            }
        });
    }

    private HttpHeaders authHeaders(String token) {
        if (token != null && !token.startsWith("Bearer "))
            token = "Bearer " + token;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    // -----------------------------------------
    // ADD SONG
    // -----------------------------------------
    public ResponseEntity<String> addSong(Object songDto, String token) {
        HttpEntity<Object> entity = new HttpEntity<>(songDto, authHeaders(token));

        return restTemplate.exchange(
                BASE_URL + "/add",
                HttpMethod.POST,
                entity,
                String.class
        );
    }

    // -----------------------------------------
    // GET ALL SONGS
    // -----------------------------------------
    public ResponseEntity<String> getAllSongs(String token) {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders(token));

        return restTemplate.exchange(
                BASE_URL + "/all",
                HttpMethod.GET,
                entity,
                String.class
        );
    }

    // -----------------------------------------
    // UPDATE SONG STATUS
    // -----------------------------------------
    public ResponseEntity<String> updateSongStatus(Integer id, String status, String token) {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders(token));

        return restTemplate.exchange(
                BASE_URL + "/" + id + "/status?status=" + status,
                HttpMethod.PUT,
                entity,
                String.class
        );
    }

    // -----------------------------------------
    // DELETE SONG
    // -----------------------------------------
    public ResponseEntity<String> deleteSong(Integer id, String token) {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders(token));

        return restTemplate.exchange(
                BASE_URL + "/" + id,
                HttpMethod.DELETE,
                entity,
                String.class
        );
    }
}

