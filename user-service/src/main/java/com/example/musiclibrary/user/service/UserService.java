package com.example.musiclibrary.user.service;

import com.example.musiclibrary.user.model.Users;
import com.example.musiclibrary.user.repository.UsersRepository;
import com.example.musiclibrary.user.security.JwtUtil;
import com.example.musiclibrary.user.security.JwtUtil;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Users addUser(Users user) {
    	 String normalizedUsername = user.getUserName().toLowerCase();
         String normalizedEmail = user.getEmail().toLowerCase();

         // check duplicate username
         if (usersRepository.existsByUserNameIgnoreCase(normalizedUsername)) {
             throw new IllegalArgumentException("USERNAME_ALREADY_EXISTS");
         }

         // check duplicate email
         if (usersRepository.existsByEmailIgnoreCase(normalizedEmail)) {
             throw new IllegalArgumentException("EMAIL_ALREADY_EXISTS");
         }

         user.setUserName(normalizedUsername);
         user.setEmail(normalizedEmail);
         user.setPassword(passwordEncoder.encode(user.getPassword()));
         user.setStatus(Users.UserStatus.YES);

         return usersRepository.save(user);
    }

    public List<Users> getAllUsers() {
        return usersRepository.findAll();
    }

    public Optional<Users> findByUsername(String username) {
        return usersRepository.findByUserName(username.toLowerCase());
    }

    public ResponseEntity<String> loginUser(String username, String rawPassword) {
        Optional<Users> userOpt = findByUsername(username);
        if (userOpt.isPresent() &&
                passwordEncoder.matches(rawPassword, userOpt.get().getPassword())) {
            return ResponseEntity.ok("USER_LOGIN_SUCCESS");
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("INVALID_CREDENTIALS");
    }
    public boolean deactivateUser(Integer userId) {
        Optional<Users> opt = usersRepository.findById(userId);
        if (opt.isEmpty()) {
            return false;
        }
        Users u = opt.get();
        u.setStatus(Users.UserStatus.NO);
        usersRepository.save(u);
        return true;
    }
    
    public ResponseEntity<?> deleteUser(Integer userId, String token) {

        String role = JwtUtil.extractRole(token.replace("Bearer ", ""));

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("ONLY_ADMIN_CAN_DELETE_USERS");
        }

        return usersRepository.findById(userId)
                .map(u -> {
                    usersRepository.delete(u);
                    return ResponseEntity.ok("USER_DELETED");
                })
                .orElse(ResponseEntity.status(404).body("USER_NOT_FOUND"));
    }


    
    public Optional<Users> getUserById(Integer userId) {
        return usersRepository.findById(userId);
    }

    public Users updateUser(Integer userId, Users updated) {
        Users existing = usersRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        if (updated.getUserName() != null &&
                !updated.getUserName().equalsIgnoreCase(existing.getUserName())) {

                if (usersRepository.existsByUserNameIgnoreCase(updated.getUserName())) {
                    throw new IllegalArgumentException("USERNAME_TAKEN");
                }
                existing.setUserName(updated.getUserName().toLowerCase());
            }
        
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        existing.setMobile(updated.getMobile());
        // do NOT overwrite password/status/role here

        return usersRepository.save(existing);
    }


}

