package com.example.musiclibrary.user.controller;

import com.example.musiclibrary.user.dto.LoginRequest;
import com.example.musiclibrary.user.model.Users;
import com.example.musiclibrary.user.security.JwtUtil;
import com.example.musiclibrary.user.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // REGISTER (copy from monolith)
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Users user) {
        Users saved = userService.addUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // LOGIN → returns JWT
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest request) {
        ResponseEntity<String> result =
                userService.loginUser(request.getUsername(), request.getPassword());

        if (result.getStatusCode().is2xxSuccessful()) {
            Optional<Users> userOpt = userService.findByUsername(request.getUsername());
            if (userOpt.isPresent()) {
                Users user = userOpt.get();

                String token = JwtUtil.generateToken(
                        user.getUserName(),
                        user.getUserId(),
                        "USER"
                );

                Map<String, Object> response = new HashMap<>();
                response.put("message", "USER_LOGIN_SUCCESS");
                response.put("userId", user.getUserId());
                response.put("userName", user.getUserName());
                response.put("firstName", user.getFirstName());
                response.put("token", token);

                return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("INVALID_CREDENTIALS");
    }

    // GET USER BY ID (for dashboard welcome text)
    @GetMapping("/{userId}")
    public ResponseEntity<?> getUser(@PathVariable Integer userId) {
        Optional<Users> userOpt = userService.getUserById(userId);
        return userOpt.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // (Optional) UPDATE
    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable Integer userId,
                                        @RequestBody Users updated) {
        try {
            Users saved = userService.updateUser(userId, updated);
            return ResponseEntity.ok(saved);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteUser(
            @PathVariable Integer userId,
            @RequestHeader("Authorization") String token) {

        return userService.deleteUser(userId, token);
    }


    // (Optional) all users
    @GetMapping
    public List<Users> getAllUsers() {
        return userService.getAllUsers();
    }
    
 // INTERNAL endpoint for other services (notifications) – no auth
    @GetMapping("/internal/all")
    public List<Users> getAllUsersInternal() {
        return userService.getAllUsers();
    }

}
