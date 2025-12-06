package com.example.musiclibrary.admin.client;

import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class NotificationClient {

    private final RestTemplate restTemplate;
    private final String BASE_URL = "http://localhost:7104/api/notifications";

    public NotificationClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void notifyAllUsers(String message) {
    	
    	String url = BASE_URL + "/broadcast";

        System.out.println("🔴 Sending broadcast to: " + url);

        String json = """
        {
            "message": "%s"
        }
        """.formatted(message);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(json, headers);

        restTemplate.postForEntity(
                BASE_URL + "/broadcast",
                entity,
                String.class
        );
    }

}
