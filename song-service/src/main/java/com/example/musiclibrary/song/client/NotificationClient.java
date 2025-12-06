// song-serv/src/main/java/com/example/musiclibrary/song/client/NotificationClient.java
package com.example.musiclibrary.song.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class NotificationClient {

    private final RestTemplate restTemplate;
    private final String baseUrl = "http://localhost:7104/api/notifications";

    public NotificationClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void notifyNewSong(String songName, String artist) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "songName", songName,
                "artist", artist
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        // no response body needed
        restTemplate.postForEntity(baseUrl + "/new-song", entity, Void.class);
    }
}
