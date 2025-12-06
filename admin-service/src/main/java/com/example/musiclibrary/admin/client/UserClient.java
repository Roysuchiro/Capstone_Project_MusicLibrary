package com.example.musiclibrary.admin.client;

import java.util.List;
import java.util.Map;

import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {

    private final RestTemplate restTemplate;
    private final String BASE_URL = "http://localhost:7101/api/users";

    public UserClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // -------------------------------------------------------
    // Helper: ensure token starts with "Bearer "
    // -------------------------------------------------------
    private String formatToken(String token) {
        if (token == null) return null;
        if (token.startsWith("Bearer ")) return token;
        return "Bearer " + token;
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", formatToken(token));
        return headers;
    }

    // -------------------------------------------------------
    // GET user by ID (returns JSON string)
    // -------------------------------------------------------
    public ResponseEntity<String> getUser(Integer userId, String token) {

        HttpEntity<Void> entity = new HttpEntity<>(authHeaders(token));

        return restTemplate.exchange(
                BASE_URL + "/" + userId,
                HttpMethod.GET,
                entity,
                String.class
        );
    }

    // -------------------------------------------------------
    // OLD: GET all users (admin-only secured endpoint, if you still use /all)
    // -------------------------------------------------------
    public ResponseEntity<String> getAllUsers(String token) {

        HttpEntity<Void> entity = new HttpEntity<>(authHeaders(token));

        return restTemplate.exchange(
                BASE_URL + "/all",
                HttpMethod.GET,
                entity,
                String.class
        );
    }

    // -------------------------------------------------------
    // NEW: GET all users via internal open endpoint (no token)
    // Used by AdminService.getAllUsers for admin UI
    // -------------------------------------------------------
    public List<Map<String, Object>> getAllUsersInternal() {
        ResponseEntity<List> res = restTemplate.getForEntity(
                BASE_URL + "/internal/all",
                List.class
        );
        return res.getBody();
    }

    // -------------------------------------------------------
    // DELETE user
    // -------------------------------------------------------
    public ResponseEntity<String> deleteUser(Integer userId, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", formatToken(token));

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return restTemplate.exchange(
                BASE_URL + "/" + userId,
                HttpMethod.DELETE,
                entity,
                String.class
        );
    }

    // -------------------------------------------------------
    // JSON Extractor for promote/demote logic
    // -------------------------------------------------------
    public static String extractField(String json, String field) {
        if (json == null || field == null) return null;

        String pattern = "\"" + field + "\":\"";
        int start = json.indexOf(pattern);

        if (start == -1) return null;

        start += pattern.length();
        int end = json.indexOf("\"", start);

        if (end == -1) return null;

        return json.substring(start, end);
    }
}


