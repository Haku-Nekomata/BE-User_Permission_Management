package local.example.user_permission_management.service.mapper;

import org.springframework.stereotype.Component;
import local.example.user_permission_management.domain.Roles;
import local.example.user_permission_management.service.dto.request.CreateRoleWithPermissionsRequest;
import local.example.user_permission_management.service.dto.response.RoleResponse;

@Component
public class RoleMapper {
    public Roles toRoles(CreateRoleWithPermissionsRequest req) {
        if (req == null) {
            return null;
        }
        Roles role = new Roles();
        role.setRoleName(req.getRoleName());
        role.setDescription(req.getDescription());
        return role;
    }

    public RoleResponse roleToRoleResponse(Roles role) {
        if (role == null) {
            return null;
        }
        RoleResponse response = new RoleResponse();
        response.setId(role.getId());
        response.setRoleName(role.getRoleName());
        response.setDescription(role.getDescription());
        response.setCreatedAt(role.getCreatedAt());
        response.setCreatedBy(role.getCreatedBy());
        response.setUpdatedAt(role.getUpdatedAt());
        response.setUpdatedBy(role.getUpdatedBy());
        response.setAdmin(role.isAdmin());
        return response;
    }
}