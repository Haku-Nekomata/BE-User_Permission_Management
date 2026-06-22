package local.example.user_permission_management.repository;

import local.example.user_permission_management.domain.Roles;
import local.example.user_permission_management.service.dto.request.PermissionRequest;
import local.example.user_permission_management.service.dto.response.PermissionResponse;
import java.util.List;
import java.util.Optional;

public interface RoleRepository {
    void save(Roles role);

    void update(Roles role);

    void deleteById(long id);

    Optional<Roles> findById(long id);

    List<Roles> findAll();

    List<Roles> findAllWithLimitOffset(int offset, int limit);

    List<PermissionResponse> findPermissionsByRoleId(long roleId);

    long countAll();

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String roleName, long id);

    boolean checkPermission(Long roleId, String screenCode, String actionType);

    long saveFullRole(Roles role, List<PermissionRequest> permissions);

    void updatePermissionsBatch(long roleId, List<PermissionRequest> requests);
}