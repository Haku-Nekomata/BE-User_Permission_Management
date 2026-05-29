package local.example.user_permission_management.service.dto.request;

import java.util.List;

public class UpdateRoleRequest {
    private String roleName;
    private String description;
    private List<PermissionRequest> permissions;

    public UpdateRoleRequest(String roleName, String description, List<PermissionRequest> permissions) {
        this.roleName = roleName;
        this.description = description;
        this.permissions = permissions;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<PermissionRequest> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<PermissionRequest> permissions) {
        this.permissions = permissions;
    }
}
