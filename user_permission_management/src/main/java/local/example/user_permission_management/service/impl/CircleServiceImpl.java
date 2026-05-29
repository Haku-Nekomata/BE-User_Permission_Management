package local.example.user_permission_management.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import local.example.user_permission_management.domain.Circles;
import local.example.user_permission_management.domain.Users;
import local.example.user_permission_management.repository.CircleRepository;
import local.example.user_permission_management.repository.UserRepository;
import local.example.user_permission_management.rest.error.NotFoundAlertException;
import local.example.user_permission_management.security.SecurityService;
import local.example.user_permission_management.service.CircleService;
import local.example.user_permission_management.service.dto.request.UpdateCircleRequest;
import local.example.user_permission_management.service.dto.request.CreateCircleRequest;
import local.example.user_permission_management.service.dto.response.CircleResponse;
import local.example.user_permission_management.service.mapper.CircleMapper;

@Service
public class CircleServiceImpl implements CircleService {
    private final CircleRepository circleRepository;
    private final UserRepository userRepository;
    private final CircleMapper circleMapper;

    public CircleServiceImpl(CircleRepository circleRepository,
            UserRepository userRepository,
            CircleMapper circleMapper) {
        this.circleRepository = circleRepository;
        this.userRepository = userRepository;
        this.circleMapper = circleMapper;
    }

    @Override
    public CircleResponse save(CreateCircleRequest req) {
        Circles circle = circleMapper.toCircles(req);
        circle.setCreatedBy(SecurityService.getCurrentUserLogin().orElse("SYSTEM"));
        circleRepository.save(circle);
        return circleMapper.toCircleResponse(circle);
    }

    @Override
    public List<CircleResponse> findAll() {
        return circleRepository.findAll().stream()
                .map(circleMapper::toCircleResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CircleResponse update(long id, UpdateCircleRequest req) {
        Circles circle = circleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Circle not found"));

        circle.setCircleName(req.getCircleName());
        circle.setDescription(req.getDescription());
        circle.setUpdatedBy(SecurityService.getCurrentUserLogin().orElse("SYSTEM"));

        circleRepository.update(circle);
        return circleMapper.toCircleResponse(circle);
    }

    @Override
    public void delete(long id) {
        // if (userRepository.countByCircleId(id) > 0) {
        // throw new RuntimeException("Cannot delete circle that has active members");
        // }
        findCircleById(id);
        circleRepository.deleteById(id);
    }

    private Circles findCircleById(long id) {
        return this.circleRepository.findById(id)
                .orElseThrow(() -> new NotFoundAlertException("Circle not found"));
    }

    @Override
    public void addUserToCircle(long circleId, long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setCircleId(circleId);
        userRepository.update(user);
    }

    @Override
    public void removeUserFromCircle(long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setCircleId(null);
        userRepository.update(user);
    }
}
