package local.example.user_permission_management.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import local.example.user_permission_management.domain.Roles;
import local.example.user_permission_management.repository.RoleRepository;
import local.example.user_permission_management.repository.UserRepository;
import local.example.user_permission_management.rest.error.BadRequestAlertException;
import local.example.user_permission_management.rest.error.ForbiddenException;
import local.example.user_permission_management.rest.error.NotFoundAlertException;
import local.example.user_permission_management.security.SecurityService;
import local.example.user_permission_management.service.RoleService;
import local.example.user_permission_management.service.dto.request.CreateRoleWithPermissionsRequest;
import local.example.user_permission_management.service.dto.request.PermissionRequest;
import local.example.user_permission_management.service.dto.request.UpdateRoleRequest;
import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.dto.response.PermissionResponse;
import local.example.user_permission_management.service.dto.response.RoleResponse;
import local.example.user_permission_management.service.mapper.RoleMapper;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    private final UserRepository userRepository;

    public RoleServiceImpl(RoleRepository roleRepository, RoleMapper roleMapper, UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
        this.userRepository = userRepository;
    }

    @Override
    public RoleResponse save(CreateRoleWithPermissionsRequest req) {
        validateRoleInfo(req.getRoleName());
        if (roleRepository.existsByName(req.getRoleName())) {
            throw new BadRequestAlertException("Role already exists");
        }
        Roles role = new Roles();
        role.setRoleName(req.getRoleName());
        role.setDescription(req.getDescription());
        role.setCreatedBy(SecurityService.getCurrentUserName().orElse("SYSTEM"));
        long generatedId = roleRepository.saveFullRole(role, req.getPermissions());
        role.setId(generatedId);
        return this.roleMapper.roleToRoleResponse(role);
    }

    @Override
    public RoleResponse update(long id, UpdateRoleRequest req) {
        Roles currentRole = findRoleById(id);
        if (currentRole.isAdmin()) {
            throw new ForbiddenException("System administrator role cannot be modified");
        }
        validateRoleInfo(req.getRoleName());
        if (roleRepository.existsByNameAndIdNot(req.getRoleName(), id))
            throw new BadRequestAlertException("Role already exists");
        currentRole.setRoleName(req.getRoleName());
        currentRole.setDescription(req.getDescription());
        currentRole.setUpdatedBy(SecurityService.getCurrentUserName().orElse("SYSTEM"));
        this.roleRepository.update(currentRole);
        if (req.getPermissions() != null) {
            this.roleRepository.updatePermissionsBatch(id, req.getPermissions());
        }
        return this.roleMapper.roleToRoleResponse(currentRole);
    }

    @Override
    public void delete(long id) {
        Roles currentRole = findRoleById(id);
        if (currentRole.isAdmin()) {
            throw new ForbiddenException("System administrator role cannot be modified");
        }
        if (userRepository.countByRoleId(id) > 0) {
            throw new BadRequestAlertException("Cannot delete role that has active members");
        }
        this.roleRepository.deleteById(id);
    }

    private Roles findRoleById(long id) {
        return this.roleRepository.findById(id)
                .orElseThrow(() -> new NotFoundAlertException("Role not found"));
    }

    @Override
    public RoleResponse findOne(long id) {
        Roles role = this.roleRepository.findById(id)
                .orElseThrow(() -> new NotFoundAlertException("Role not found"));
        RoleResponse res = this.roleMapper.roleToRoleResponse(role);
        List<PermissionResponse> permissions = roleRepository.findPermissionsByRoleId(id);
        res.setPermissions(permissions);
        return res;
    }

    @Override
    public PaginationResponse findAll(int page, int size) {
        if (page < 1)
            page = 1;
        if (size < 1)
            size = 10;
        int offset = (page - 1) * size;
        List<Roles> listRoles = this.roleRepository.findAllWithLimitOffset(offset, size);
        long totalElements = this.roleRepository.countAll();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        PaginationResponse.Meta meta = new PaginationResponse.Meta();
        meta.setPage(page);
        meta.setSize(size);
        meta.setTotalElements(totalElements);
        meta.setTotalPages(totalPages);
        List<RoleResponse> rolesDtoList = listRoles.stream()
                .map(item -> this.roleMapper.roleToRoleResponse(item))
                .toList();
        PaginationResponse res = new PaginationResponse();
        res.setMeta(meta);
        res.setResult(rolesDtoList);
        return res;
    }

    @Override
    public void updatePermissions(long roleId, List<PermissionRequest> requests) {
        findRoleById(roleId);
        if (requests != null && !requests.isEmpty()) {
            roleRepository.updatePermissionsBatch(roleId, requests);
        }
    }

    private void validateRoleInfo(String roleName) {
        if (roleName == null || roleName.trim().isEmpty()) {
            throw new BadRequestAlertException("Role name cannot be blank");
        }
        if (roleName.length() < 2 || roleName.length() > 60) {
            throw new BadRequestAlertException("Role name must be between 2 and 60 characters");
        }
    }
}
