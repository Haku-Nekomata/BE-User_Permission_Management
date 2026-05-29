package local.example.user_permission_management.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import local.example.user_permission_management.security.SecurityService;
import local.example.user_permission_management.service.UserService;
import local.example.user_permission_management.service.dto.request.UpdateProfileRequest;
import local.example.user_permission_management.service.dto.response.UserResponse;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileResource {

    private final UserService userService;

    public ProfileResource(UserService userService) {
        this.userService = userService;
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