package com.example.musiclibrary.admin.service;

import com.example.musiclibrary.admin.client.NotificationClient;
import com.example.musiclibrary.admin.client.SongClient;
import com.example.musiclibrary.admin.client.UserClient;
import com.example.musiclibrary.admin.dto.SongDTO;
import com.example.musiclibrary.admin.model.Admin;
import com.example.musiclibrary.admin.repository.AdminRepository;
import com.example.musiclibrary.admin.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import com.example.musiclibrary.admin.dto.AdminProfileUpdateDTO;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserClient userClient;
    private final SongClient songClient;
    private final NotificationClient notificationClient;

    private final ObjectMapper mapper = new ObjectMapper();

    public AdminService(AdminRepository adminRepository,
                        PasswordEncoder passwordEncoder,
                        UserClient userClient,
                        SongClient songClient,
                        NotificationClient notificationClient) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.userClient = userClient;
        this.songClient = songClient;
        this.notificationClient = notificationClient;
    }

    // =============================================================
    // ADD ADMIN (From Controller)
    // =============================================================
    public ResponseEntity<?> addAdminFromController(Object adminObj) {
        try {
            Admin admin = mapper.convertValue(adminObj, Admin.class);
            return ResponseEntity.ok(addAdmin(admin));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("INVALID_ADMIN_DATA");
        }
    }

    // =============================================================
    // ADD ADMIN (Internal)
    // =============================================================
    public Admin addAdmin(Admin admin) {
        admin.setUserName(admin.getUserName().toLowerCase());
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        admin.setAdminStatus(Admin.AdminStatus.YES);
        return adminRepository.save(admin);
    }

    // =============================================================
    // LOGIN ADMIN
    // =============================================================
    public ResponseEntity<?> loginAdmin(String username, String rawPassword) {

        Optional<Admin> adminOpt = adminRepository.findByUserName(username.toLowerCase());
        if (adminOpt.isEmpty())
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("INVALID_CREDENTIALS");

        Admin admin = adminOpt.get();

        if (!passwordEncoder.matches(rawPassword, admin.getPassword()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("INVALID_CREDENTIALS");

        // JWT token with role = ADMIN
        String token = JwtUtil.generateToken(admin.getUserName(), admin.getAdminId(), "ADMIN");

        return ResponseEntity.ok(
                Map.of(
                        "message", "ADMIN_LOGIN_SUCCESS",
                        "adminId", admin.getAdminId(),
                        "userName", admin.getUserName(),
                        "token", token
                )
        );
    }

    // =============================================================
    // GET ALL ADMINS
    // =============================================================
    public java.util.List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    // =============================================================
    // PROMOTE USER TO ADMIN
    // =============================================================
    public ResponseEntity<?> promoteUser(Integer userId, String token) {

        ResponseEntity<String> userRes = userClient.getUser(userId, token);

        if (!userRes.getStatusCode().is2xxSuccessful())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("USER_NOT_FOUND");

        String json = userRes.getBody();
        String username = UserClient.extractField(json, "userName");
        String first = UserClient.extractField(json, "firstName");
        String last = UserClient.extractField(json, "lastName");
        String email = UserClient.extractField(json, "email");
        String mobile = UserClient.extractField(json, "mobile");
        String password = UserClient.extractField(json, "password");

        if (adminRepository.existsByUserName(username.toLowerCase()))
            return ResponseEntity.status(HttpStatus.CONFLICT).body("ADMIN_ALREADY_EXISTS");

        Admin admin = new Admin();
        admin.setAdminName(first + " " + last);
        admin.setUserName(username.toLowerCase());
        admin.setEmail(email);
        admin.setMobileNo(mobile);
        admin.setPassword(password);
        admin.setAdminStatus(Admin.AdminStatus.YES);

        adminRepository.save(admin);
        return ResponseEntity.ok("USER_PROMOTED_TO_ADMIN");
    }

    // =============================================================
    // DEMOTE ADMIN TO USER
    // =============================================================
    public ResponseEntity<?> demoteUser(Integer userId, String token) {

        ResponseEntity<String> userRes = userClient.getUser(userId, token);

        if (!userRes.getStatusCode().is2xxSuccessful())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("USER_NOT_FOUND");

        String username = UserClient.extractField(userRes.getBody(), "userName");

        Optional<Admin> adminOpt = adminRepository.findByUserName(username.toLowerCase());
        if (adminOpt.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ADMIN_NOT_FOUND");

        adminRepository.deleteById(adminOpt.get().getAdminId());
        return ResponseEntity.ok("USER_DEMOTED_FROM_ADMIN");
    }

    // =============================================================
    // DELETE USER (via user-service)
    // =============================================================
    public ResponseEntity<?> deleteUser(Integer userId, String token) {

        String role = JwtUtil.extractRole(token.replace("Bearer ", ""));
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("ONLY_ADMIN_CAN_DELETE_USERS");
        }

        return userClient.deleteUser(userId, token);
    }


    // =============================================================
    // ADD SONG (calls song-service + sends notification)
    // =============================================================
    public ResponseEntity<?> addSongAsAdmin(SongDTO songDto, String token) {

        ResponseEntity<String> result = songClient.addSong(songDto, token);

        if (result.getStatusCode().is2xxSuccessful()) {

            System.out.println("🟧 Step 3: Calling NotificationClient.notifyAllUsers");

            String songName = songDto.getSongName();
            String singer = songDto.getMusicDirector();
            String timestamp = LocalDateTime.now().toString();

            notificationClient.notifyAllUsers(
                    "%s by %s is added at %s".formatted(songName, singer, timestamp)
            );
        }

        return result;
    }


    // =============================================================
    // GET ALL SONGS
    // =============================================================
    public ResponseEntity<?> getAllSongsAsAdmin(String token) {
        return songClient.getAllSongs(token);
    }

    // =============================================================
    // UPDATE SONG STATUS
    // =============================================================
    public ResponseEntity<?> updateSongStatus(Integer songId, String status, String token) {
        return songClient.updateSongStatus(songId, status, token);
    }

    // =============================================================
    // DELETE SONG
    // =============================================================
    public ResponseEntity<?> deleteSong(Integer songId, String token) {
        try {
            return songClient.deleteSong(songId, token);
        } 
        catch (HttpClientErrorException.NotFound ex) {
            return ResponseEntity.status(404).body("SONG_NOT_FOUND");
        }
        catch (Exception ex) {
            return ResponseEntity.status(500).body("SONG_DELETE_FAILED");
        }
    }
    
 // in AdminService
 // in AdminService
    public ResponseEntity<?> getAllUsers(String token) {
        try {
            // 1) get all users from user-service
            List<Map<String, Object>> users = userClient.getAllUsersInternal();

            // 2) get all admins from admin DB
            List<Admin> admins = adminRepository.findAll();
            Set<String> adminUsernames = admins.stream()
                    .map(a -> a.getUserName().toLowerCase())
                    .collect(Collectors.toSet());

            // 3) mark isAdmin flag on each user
            for (Map<String, Object> u : users) {
                Object usernameObj = u.get("userName");
                String username = usernameObj != null ? usernameObj.toString().toLowerCase() : "";
                boolean isAdmin = adminUsernames.contains(username);
                u.put("isAdmin", isAdmin);
            }

            // 4) return plain list as JSON
            return ResponseEntity.ok(users);
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("FAILED_TO_FETCH_USERS");
        }
    }
    
    // =============================================================
    // GET OWN ADMIN PROFILE (from JWT)
    // =============================================================
    public ResponseEntity<?> getOwnProfile(String token) {
        try {
            String raw = token.replace("Bearer ", "");
            Integer adminId = JwtUtil.extractId(raw);  // you already put adminId in token
            if (adminId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("INVALID_TOKEN");
            }

            Optional<Admin> opt = adminRepository.findById(adminId);
            if (opt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ADMIN_NOT_FOUND");
            }

            Admin a = opt.get();

            // build a small response map (or a dedicated DTO if you prefer)
            Map<String, Object> body = Map.of(
                    "adminId", a.getAdminId(),
                    "adminName", a.getAdminName(),
                    "userName", a.getUserName(),
                    "email", a.getEmail(),
                    "mobileNo", a.getMobileNo()
            );

            return ResponseEntity.ok(body);
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("PROFILE_LOAD_FAILED");
        }
    }

    // =============================================================
    // UPDATE OWN ADMIN PROFILE (from JWT)
    // =============================================================
    public ResponseEntity<?> updateOwnProfile(String token, AdminProfileUpdateDTO dto) {
        try {
            String raw = token.replace("Bearer ", "");
            Integer adminId = JwtUtil.extractId(raw);
            if (adminId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("INVALID_TOKEN");
            }

            Optional<Admin> opt = adminRepository.findById(adminId);
            if (opt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ADMIN_NOT_FOUND");
            }

            Admin admin = opt.get();

            // username uniqueness check (if userName is changing)
            if (dto.getUserName() != null &&
                !dto.getUserName().equalsIgnoreCase(admin.getUserName()) &&
                adminRepository.existsByUserName(dto.getUserName().toLowerCase())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("USERNAME_TAKEN");
            }

            if (dto.getAdminName() != null && !dto.getAdminName().trim().isEmpty()) {
                admin.setAdminName(dto.getAdminName().trim());
            }
            if (dto.getUserName() != null && !dto.getUserName().trim().isEmpty()) {
                admin.setUserName(dto.getUserName().trim().toLowerCase());
            }
            if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
                admin.setEmail(dto.getEmail().trim());
            }
            if (dto.getMobileNo() != null && !dto.getMobileNo().trim().isEmpty()) {
                admin.setMobileNo(dto.getMobileNo().trim());
            }

            adminRepository.save(admin);
            return ResponseEntity.ok("PROFILE_UPDATED");
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("PROFILE_UPDATE_FAILED");
        }
    }

    
}

