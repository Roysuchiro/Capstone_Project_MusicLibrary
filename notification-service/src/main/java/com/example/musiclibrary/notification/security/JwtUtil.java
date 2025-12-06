package com.example.musiclibrary.notification.security; // <-- change per service

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtil {

    // SAME SECRET in ALL services
    private static final String SECRET = "THIS_IS_A_VERY_LONG_SECRET_KEY_FOR_JWT_32+_CHARS";
    private static final SecretKey SECRET_KEY =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    private static final long EXPIRATION_MS = 24 * 60 * 60 * 1000; // 24 hours

    public static String generateToken(String username, Integer id, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);
        claims.put("role", role);

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    public static Claims getAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(SECRET_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static String extractUsername(String token) {
        return getAllClaims(token).getSubject();
    }

    public static Integer extractId(String token) {
        return getAllClaims(token).get("id", Integer.class);
    }

    public static String extractRole(String token) {
        return getAllClaims(token).get("role", String.class);
    }

    public static boolean isTokenValid(String token, String expectedUsername) {
        Claims claims = getAllClaims(token);
        String username = claims.getSubject();
        Date exp = claims.getExpiration();
        return username.equals(expectedUsername) && exp.after(new Date());
    }
}

