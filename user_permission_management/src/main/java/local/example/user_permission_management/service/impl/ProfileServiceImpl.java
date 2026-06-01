package local.example.user_permission_management.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import local.example.user_permission_management.repository.RoleRepository;
import local.example.user_permission_management.service.ProfileService;
import local.example.user_permission_management.service.UserService;
import local.example.user_permission_management.service.dto.response.PermissionResponse;
import local.example.user_permission_management.service.dto.response.ProfileResponse;
import local.example.user_permission_management.service.dto.response.UserResponse;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProfileServiceImpl implements ProfileService {

    private final UserService userService;
    private final RoleRepository roleRepository;

    public ProfileServiceImpl(UserService userService, RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
    }

    @Override
    public ProfileResponse getProfile(long currentUserId) {

        UserResponse user = userService.findOne(currentUserId);

        List<PermissionResponse> permissions = this.roleRepository.findPermissionsByRoleId(
                user.getRoleId());

        return new ProfileResponse(
                user,
                permissions);
    }
}
