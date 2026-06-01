package local.example.user_permission_management.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import local.example.user_permission_management.security.SecurityService;
import local.example.user_permission_management.service.ProfileService;
import local.example.user_permission_management.service.UserService;
import local.example.user_permission_management.service.dto.request.UpdateProfileRequest;
import local.example.user_permission_management.service.dto.response.ProfileResponse;
import local.example.user_permission_management.service.dto.response.UserResponse;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileResource {
    private final UserService userService;
    private final ProfileService profileService;

    public ProfileResource(UserService userService, ProfileService profileService) {
        this.userService = userService;
        this.profileService = profileService;
    }

    @GetMapping("/auth")
    public ResponseEntity<ProfileResponse> getAuthProfile() {
        long currentUserId = SecurityService.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not found in token"));
        return ResponseEntity.ok(this.profileService.getProfile(currentUserId));
    }

    @GetMapping
    public ResponseEntity<UserResponse> getMyProfile() {
        long currentUserId = SecurityService.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not found in token"));
        return ResponseEntity.ok(this.userService.findOne(currentUserId));
    }

    @PutMapping
    public ResponseEntity<UserResponse> updateMyProfile(@RequestBody UpdateProfileRequest req) {
        long currentUserId = SecurityService.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not found in token"));
        return ResponseEntity.ok(this.userService.updateProfile(currentUserId, req));
    }
}