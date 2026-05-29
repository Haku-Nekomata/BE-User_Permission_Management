package local.example.user_permission_management.service;

import local.example.user_permission_management.service.dto.request.UserLoginRequest;
import local.example.user_permission_management.service.dto.response.UserLoginResponse;

public interface AuthService {

    UserLoginResponse login(UserLoginRequest req);

}
