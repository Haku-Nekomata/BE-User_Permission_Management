package local.example.user_permission_management.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import local.example.user_permission_management.domain.Users;
import local.example.user_permission_management.rest.error.BadRequestAlertException;
import local.example.user_permission_management.rest.error.NotFoundAlertException;
import local.example.user_permission_management.security.SecurityService;
import local.example.user_permission_management.service.AuthService;
import local.example.user_permission_management.service.UserService;
import local.example.user_permission_management.service.dto.request.UserLoginRequest;
import local.example.user_permission_management.service.dto.response.UserLoginResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserService userService;
    private final SecurityService securityService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            UserService userService,
            SecurityService securityService,
            PasswordEncoder passwordEncoder) {

        this.userService = userService;
        this.securityService = securityService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserLoginResponse login(UserLoginRequest req) {

        UserLoginResponse res = new UserLoginResponse();

        Users currentUser = this.userService.getUserByUsername(req.getEmail());

        boolean isMatch = this.passwordEncoder.matches(
                req.getPassword(),
                currentUser.getPassword());

        if (!isMatch) {
            throw new NotFoundAlertException(
                    "Invalid email or password");
        }

        if (!currentUser.isActive()) {
            throw new BadRequestAlertException(
                    "Your account has been disabled");
        }

        String roleName = currentUser.getRoleName();

        UserLoginResponse.UserInfo userInfo = new UserLoginResponse.UserInfo(
                currentUser.getId(),
                currentUser.getEmail(),
                currentUser.getRoleId(),
                roleName);

        res.setUser(userInfo);

        String accessToken = this.securityService.createAccessToken(userInfo);

        res.setAccessToken(accessToken);

        return res;
    }
}