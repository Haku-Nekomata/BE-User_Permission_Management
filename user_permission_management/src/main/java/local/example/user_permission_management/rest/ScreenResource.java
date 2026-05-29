package local.example.user_permission_management.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import local.example.user_permission_management.service.ScreenService;
import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.dto.response.ScreenResponse;

@RestController
@RequestMapping("/api/v1/screens")
public class ScreenResource {
    private final ScreenService screenService;

    public ScreenResource(ScreenService screenService) {
        this.screenService = screenService;
    }

    @GetMapping
    public ResponseEntity<PaginationResponse> getAllScreens(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                screenService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScreenResponse> getScreen(
            @PathVariable long id) {

        return ResponseEntity.ok(
                screenService.findOne(id));
    }
}
