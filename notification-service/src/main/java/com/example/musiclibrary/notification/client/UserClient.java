package com.example.musiclibrary.notification.client;

import com.example.musiclibrary.notification.model.UsersView;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {

    private final RestTemplate restTemplate;
    private final String baseUrl = "http://localhost:7101/api/users";

    public UserClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // ---------------------------
    // CHECK IF USER EXISTS
    // ---------------------------
    public boolean userExists(Integer userId) {
        try {
            UsersView user = restTemplate.getForObject(
                    baseUrl + "/" + userId,
                    UsersView.class
            );
            return user != null && user.getUserId() != null;
        } catch (Exception ex) {
            return false;
        }
    }

    // ---------------------------
    // GET ALL USERS (for broadcast)
    // ---------------------------
    public UsersView[] getAllUsers(String bearerToken) {
        try {
            ResponseEntity<UsersView[]> response = restTemplate.getForEntity(
                    baseUrl + "/internal/all",      // <-- use internal endpoint
                    UsersView[].class
            );
            return response.getBody();
        } catch (Exception ex) {
            System.out.println("❌ Failed to get users: " + ex.getMessage());
            return new UsersView[0];
        }
    }

    // ---------------------------
    // GET USER BY ID
    // ---------------------------
    public UsersView getUserById(Integer userId, String bearerToken) {
        try {
            return restTemplate.getForObject(
                    baseUrl + "/" + userId,        // <-- correct path with id
                    UsersView.class
            );
        } catch (Exception ex) {
            return null;
        }
    }
}

