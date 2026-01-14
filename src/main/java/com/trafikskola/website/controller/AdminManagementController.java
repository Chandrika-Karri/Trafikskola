package com.trafikskola.website.controller;

import com.trafikskola.website.dto.CreateAdminRequest;
import com.trafikskola.website.model.Role;
import com.trafikskola.website.model.User;
import com.trafikskola.website.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admins") // notice different path from /api/admin/bookings
@CrossOrigin
@PreAuthorize("hasRole('SUPER_ADMIN')") // Only SUPER_ADMIN can access these endpoints
public class AdminManagementController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminManagementController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Create a new admin (only SUPER_ADMIN)
    @PostMapping
    public ResponseEntity<String> createAdmin(@RequestBody User newAdmin) {
        newAdmin.setRole(Role.ADMIN);
        newAdmin.setPassword(passwordEncoder.encode(newAdmin.getPassword()));
        userRepository.save(newAdmin);
        return ResponseEntity.ok("Admin created successfully");
    }

    // List all admins (only SUPER_ADMIN)
    @GetMapping
    public List<User> getAllAdmins(@RequestHeader("Authorization") String token) {

        return userRepository.findByRole(Role.ADMIN);
    }

    // Super Admin can update an admin
    @PutMapping("/{id}")
    public ResponseEntity<String> updateAdmin(@PathVariable Long id, @RequestBody User updatedAdmin) {
        User admin = userRepository.findByIdAndRole(id, Role.ADMIN)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        admin.setName(updatedAdmin.getName());
        admin.setEmail(updatedAdmin.getEmail());
        if (updatedAdmin.getPassword() != null && !updatedAdmin.getPassword().isEmpty()) {
            admin.setPassword(passwordEncoder.encode(updatedAdmin.getPassword()));
        }
        userRepository.save(admin);
        return ResponseEntity.ok("Admin updated successfully");
    }

    // Super Admin can delete an admin
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAdmin(@PathVariable Long id, Authentication authentication) {
        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        User admin = userRepository.findByIdAndRole(id, Role.ADMIN)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // 🔒 PROTECTION: prevent self-delete
        if (admin.getId().equals(currentUser.getId())) {
            return ResponseEntity
                    .badRequest()
                    .body("You cannot delete your own admin account");
        }
        userRepository.delete(admin);
        return ResponseEntity.ok("Admin deleted successfully");
    }
}
