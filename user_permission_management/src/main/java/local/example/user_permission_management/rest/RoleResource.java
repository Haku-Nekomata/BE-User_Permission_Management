package local.example.user_permission_management.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import local.example.user_permission_management.service.RoleService;
import local.example.user_permission_management.service.UserService;
import local.example.user_permission_management.service.dto.request.CreateRoleWithPermissionsRequest;
import local.example.user_permission_management.service.dto.request.UpdateRoleRequest;
import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.dto.response.RoleResponse;

@RestController
@RequestMapping("/api/v1/roles")
public class RoleResource {
    private final RoleService roleService;
    private final UserService userService;

    public RoleResource(RoleService roleService, UserService userService) {
        this.roleService = roleService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<RoleResponse> createRole(@RequestBody CreateRoleWithPermissionsRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.roleService.save(req));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse> getAllRole(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(this.roleService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoleResponse> getRole(@PathVariable("id") Long id) {
        return ResponseEntity.ok(this.roleService.findOne(id));
    }

    @GetMapping("/{roleId}/users")
    public ResponseEntity<PaginationResponse> getUserListByRole(
            @PathVariable Long roleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(this.userService.findByRoleId(roleId, page, size));
    }

    @PostMapping("/{roleId}/add-user/{userId}")
    public ResponseEntity<Void> addUserToRole(
            @PathVariable Long roleId,
            @PathVariable Long userId) {
        this.userService.assignRoleToUser(userId, roleId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{roleId}/remove-user/{userId}")
    public ResponseEntity<Void> removeUserFromRole(
            @PathVariable Long roleId,
            @PathVariable Long userId) {
        this.userService.removeRoleFromUser(userId, roleId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleResponse> updateRole(@PathVariable("id") Long id, @RequestBody UpdateRoleRequest req) {
        return ResponseEntity.ok(this.roleService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable("id") Long id) {
        this.roleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
