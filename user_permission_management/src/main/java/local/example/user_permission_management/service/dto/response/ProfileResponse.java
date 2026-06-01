package local.example.user_permission_management.service.dto.response;

import java.util.List;

public class ProfileResponse {
    private UserResponse user;
    private List<PermissionResponse> permissions;

    public ProfileResponse() {
    }

    public ProfileResponse(
            UserResponse user,
            List<PermissionResponse> permissions) {
        this.user = user;
        this.permissions = permissions;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }

    public List<PermissionResponse> getPermissions() {
        return permissions;
    }

    public void setPermissions(
            List<PermissionResponse> permissions) {
        this.permissions = permissions;
    }
}
