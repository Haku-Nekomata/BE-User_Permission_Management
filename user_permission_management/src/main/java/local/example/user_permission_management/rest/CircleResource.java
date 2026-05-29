package local.example.user_permission_management.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import local.example.user_permission_management.service.CircleService;
import local.example.user_permission_management.service.dto.request.CreateCircleRequest;
import local.example.user_permission_management.service.dto.request.UpdateCircleRequest;
import local.example.user_permission_management.service.dto.response.CircleResponse;

@RestController
@RequestMapping("/api/v1/circles")
public class CircleResource {
    private final CircleService circleService;

    public CircleResource(CircleService circleService) {
        this.circleService = circleService;
    }

    @PostMapping
    public ResponseEntity<CircleResponse> create(@RequestBody CreateCircleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(circleService.save(req));
    }

    @GetMapping
    public ResponseEntity<List<CircleResponse>> getAll() {
        return ResponseEntity.ok(circleService.findAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CircleResponse> updateCircle(@PathVariable Long id, @RequestBody UpdateCircleRequest req) {
        return ResponseEntity.ok(circleService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCircle(@PathVariable Long id) {
        circleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{circleId}/users/{userId}")
    public ResponseEntity<Void> addUser(@PathVariable Long circleId, @PathVariable Long userId) {
        circleService.addUserToCircle(circleId, userId);
        return ResponseEntity.ok().build();
    }
}