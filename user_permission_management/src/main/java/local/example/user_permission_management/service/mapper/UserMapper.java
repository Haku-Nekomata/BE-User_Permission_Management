package local.example.user_permission_management.service.mapper;

import local.example.user_permission_management.domain.Users;
import local.example.user_permission_management.service.dto.request.CreateUserRequest;
import local.example.user_permission_management.service.dto.response.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public Users createUserRequestToUser(CreateUserRequest req) {
        if (req == null) {
            return null;
        }
        Users user = new Users();
        user.setUserName(req.getUserName());
        user.setEmail(req.getEmail());
        user.setPassword(req.getPassword());
        user.setFullName(req.getFullName());
        user.setGender(req.getGender());
        return user;
    }

    public UserResponse userToUserResponse(Users user) {
        if (user == null) {
            return null;
        }
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUserName(user.getUserName());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setGender(user.getGender());
        response.setAvatar(user.getAvatar());
        response.setActive(user.isActive());
        response.setCreatedAt(user.getCreatedAt());
        response.setCreatedBy(user.getCreatedBy());
        response.setUpdatedAt(user.getUpdatedAt());
        response.setUpdatedBy(user.getUpdatedBy());
        response.setRoleName(user.getRoleName());
        response.setRoleId(user.getRoleId());
        response.setCircleId(user.getCircleId());
        response.setCircleName(user.getCircleName());
        response.setAdmin(user.isAdmin());
        return response;
    }
}