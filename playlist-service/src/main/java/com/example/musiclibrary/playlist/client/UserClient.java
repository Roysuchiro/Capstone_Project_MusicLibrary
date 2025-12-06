package com.example.musiclibrary.playlist.client;

import com.example.musiclibrary.playlist.dto.UsersView;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {

    private final RestTemplate restTemplate;

    private final String BASE_URL = "http://localhost:7101/api/users";

    public UserClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // ---------------------------------------
    // CHECK IF USER EXISTS (with Bearer Token)
    // ---------------------------------------
    public boolean userExists(Integer userId, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();

            if (token != null && !token.isBlank()) {
                if (token.startsWith("Bearer ")) {
                    headers.set("Authorization", token);
                } else {
                    headers.setBearerAuth(token); // adds "Bearer " prefix
                }
            }

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<UsersView> response = restTemplate.exchange(
                    BASE_URL + "/" + userId,
                    HttpMethod.GET,
                    entity,
                    UsersView.class
            );

            return response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null;

        } catch (Exception ex) {
            return false;
        }
    }


    // ----------------------------------------------------
    // GET USER BY ID (Authorization optional)
    // ----------------------------------------------------
    public UsersView getUserById(Integer userId) {
        try {
            ResponseEntity<UsersView> response = restTemplate.getForEntity(
                    BASE_URL + "/" + userId,
                    UsersView.class
            );
            return response.getBody();
        } catch (Exception ex) {
            return null;
        }
    }
}

