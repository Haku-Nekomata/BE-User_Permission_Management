package local.example.user_permission_management.service;

import local.example.user_permission_management.service.dto.response.ProfileResponse;

public interface ProfileService {
    ProfileResponse getProfile(long currentUserId);
}
