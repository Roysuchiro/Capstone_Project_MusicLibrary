package com.example.musiclibrary.admin.controller;

import com.example.musiclibrary.admin.dto.AdminProfileUpdateDTO;
import com.example.musiclibrary.admin.dto.LoginRequest;
import com.example.musiclibrary.admin.dto.SongDTO;
import com.example.musiclibrary.admin.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:8080")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ---------------- ADMIN LOGIN ----------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        return adminService.loginAdmin(request.getUsername(), request.getPassword());
    }

    // ---------------- DELETE USER (ADMIN ONLY) ----------------
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(
            @PathVariable Integer userId,
            @RequestHeader("Authorization") String token) {

        return adminService.deleteUser(userId, token);
    }

    // ---------------- PROMOTE USER ----------------
    @PutMapping("/users/{userId}/promote")
    public ResponseEntity<?> promoteUser(
            @PathVariable Integer userId,
            @RequestHeader("Authorization") String token) {

        return adminService.promoteUser(userId, token);
    }

    // ---------------- DEMOTE USER ----------------
    @PutMapping("/users/{userId}/demote")
    public ResponseEntity<?> demoteUser(
            @PathVariable Integer userId,
            @RequestHeader("Authorization") String token) {

        return adminService.demoteUser(userId, token);
    }

    // ---------------- ADD SONG ----------------
    @PostMapping("/songs")
    public ResponseEntity<?> addSong(
            @RequestBody SongDTO songDto,
            @RequestHeader("Authorization") String token) {

        return adminService.addSongAsAdmin(songDto, token);
    }

    // ---------------- GET ALL SONGS ----------------
    @GetMapping("/songs")
    public ResponseEntity<?> getAllSongs(
            @RequestHeader("Authorization") String token) {

        return adminService.getAllSongsAsAdmin(token);
    }

    // ---------------- UPDATE SONG STATUS ----------------
    @PutMapping("/songs/{songId}/status")
    public ResponseEntity<?> updateSongStatus(
            @PathVariable Integer songId,
            @RequestParam String status,
            @RequestHeader("Authorization") String token) {

        return adminService.updateSongStatus(songId, status, token);
    }

    // ---------------- DELETE SONG ----------------
    @DeleteMapping("/songs/{songId}")
    public ResponseEntity<?> deleteSong(
            @PathVariable Integer songId,
            @RequestHeader("Authorization") String token) {

        return adminService.deleteSong(songId, token);
    }
    
 // GET all admins
    @GetMapping
    public ResponseEntity<?> getAllAdmins(@RequestHeader("Authorization") String token) {
        // optional: validate role from token here if desired
        return ResponseEntity.ok(adminService.getAllAdmins());
    }
    
 // GET all users for admin UI
    @GetMapping("/users/all")
    public ResponseEntity<?> getAllUsers(@RequestHeader("Authorization") String token) {
        // delegate to UserClient in AdminService
        return adminService.getAllUsers(token);
    }
    
    // ---------------- GET OWN ADMIN PROFILE ----------------
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String token) {
        return adminService.getOwnProfile(token);
    }

    // ---------------- UPDATE OWN ADMIN PROFILE ----------------
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestHeader("Authorization") String token,
            @RequestBody AdminProfileUpdateDTO dto) {
        return adminService.updateOwnProfile(token, dto);
    }

    
}
