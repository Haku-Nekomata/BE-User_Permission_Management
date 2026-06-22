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
import local.example.user_permission_management.service.CircleService;
import local.example.user_permission_management.service.UserService;
import local.example.user_permission_management.service.dto.request.CreateCircleRequest;
import local.example.user_permission_management.service.dto.request.UpdateCircleRequest;
import local.example.user_permission_management.service.dto.response.CircleResponse;
import local.example.user_permission_management.service.dto.response.PaginationResponse;

@RestController
@RequestMapping("/api/v1/circles")
public class CircleResource {
    private final CircleService circleService;
    private final UserService userService;

    public CircleResource(CircleService circleService, UserService userService) {
        this.circleService = circleService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<CircleResponse> createCircle(@RequestBody CreateCircleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.circleService.save(req));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse> getAllCircle(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(this.circleService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CircleResponse> getCircle(@PathVariable("id") Long id) {
        return ResponseEntity.ok(this.circleService.findOne(id));
    }

    @GetMapping("/{circleId}/users")
    public ResponseEntity<PaginationResponse> getUserListByCircle(
            @PathVariable Long circleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(this.userService.findByCircleId(circleId, page, size));
    }

    @PostMapping("/{circleId}/add-user/{userId}")
    public ResponseEntity<Void> addUserToCircle(
            @PathVariable Long circleId,
            @PathVariable Long userId) {
        this.userService.assignCircleToUser(userId, circleId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{circleId}/remove-user/{userId}")
    public ResponseEntity<Void> removeUserFromCircle(
            @PathVariable Long circleId,
            @PathVariable Long userId) {
        this.userService.removeCircleFromUser(userId, circleId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CircleResponse> updateCircle(@PathVariable("id") Long id,
            @RequestBody UpdateCircleRequest req) {
        return ResponseEntity.ok(this.circleService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCircle(@PathVariable("id") Long id) {
        this.circleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}