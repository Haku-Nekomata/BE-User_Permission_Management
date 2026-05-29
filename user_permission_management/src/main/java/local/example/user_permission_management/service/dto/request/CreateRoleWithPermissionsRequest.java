package local.example.user_permission_management.service.dto.request;

import java.util.List;
import java.util.ArrayList;

public class CreateRoleWithPermissionsRequest {

    private String roleName;
    private String description;
    private List<PermissionRequest> permissions;

    public CreateRoleWithPermissionsRequest() {
        this.permissions = new ArrayList<>();
    }

    public CreateRoleWithPermissionsRequest(String roleName, String description, List<PermissionRequest> permissions) {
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

    public void addPermission(PermissionRequest permission) {
        if (this.permissions == null) {
            this.permissions = new ArrayList<>();
        }
        this.permissions.add(permission);
    }
}