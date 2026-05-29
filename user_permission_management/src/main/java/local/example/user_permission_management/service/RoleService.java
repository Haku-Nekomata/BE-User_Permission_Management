package local.example.user_permission_management.service;

import java.util.List;

import local.example.user_permission_management.service.dto.request.CreateRoleWithPermissionsRequest;
import local.example.user_permission_management.service.dto.request.PermissionRequest;
import local.example.user_permission_management.service.dto.request.UpdateRoleRequest;
import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.dto.response.RoleResponse;

public interface RoleService {
    RoleResponse save(CreateRoleWithPermissionsRequest req);

    RoleResponse update(long id, UpdateRoleRequest req);

    void delete(long id);

    RoleResponse findOne(long id);

    PaginationResponse findAll(int page, int size);

    void updatePermissions(long roleId, List<PermissionRequest> requests);
}
