package local.example.user_permission_management.service;

import local.example.user_permission_management.domain.Users;
import local.example.user_permission_management.service.dto.request.CreateUserRequest;
import local.example.user_permission_management.service.dto.request.UpdateProfileRequest;
import local.example.user_permission_management.service.dto.request.UpdateUserRequest;
import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.dto.response.UserResponse;

public interface UserService {
    UserResponse save(CreateUserRequest req);

    UserResponse adminUpdate(long id, UpdateUserRequest req);

    UserResponse updateProfile(long id, UpdateProfileRequest req);

    PaginationResponse findAll(int page, int size, String search);

    UserResponse findOne(long id);

    void delete(long id);

    Users getUserByUsername(String userName);

    PaginationResponse findByRoleId(Long roleId, int page, int size);

    void assignRoleToUser(long userId, Long roleId);

    void removeRoleFromUser(long userId, Long roleId);

    PaginationResponse findByCircleId(Long circleId, int page, int size);

    void assignCircleToUser(Long userId, Long circleId);

    void removeCircleFromUser(long userId, Long circleId);
}
