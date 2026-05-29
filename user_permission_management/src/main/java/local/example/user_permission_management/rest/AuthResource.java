package local.example.user_permission_management.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import local.example.user_permission_management.service.AuthService;
import local.example.user_permission_management.service.dto.request.UserLoginRequest;
import local.example.user_permission_management.service.dto.response.UserLoginResponse;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthResource {

    private final AuthService authService;

    public AuthResource(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<UserLoginResponse> login(@RequestBody UserLoginRequest req) {
        return ResponseEntity.ok(this.authService.login(req));
    }

    // @PostMapping("/refresh")
    // public ResponseEntity<UserLoginResponse> postMethodName(@RequestBody
    // RefreshTokenRequest req) {
    // return ResponseEntity.ok(this.authService.refresh(req));
    // }

}
