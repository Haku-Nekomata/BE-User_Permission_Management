package local.example.user_permission_management.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import local.example.user_permission_management.domain.Circles;
import local.example.user_permission_management.repository.CircleRepository;
import local.example.user_permission_management.repository.UserRepository;
import local.example.user_permission_management.rest.error.BadRequestAlertException;
import local.example.user_permission_management.rest.error.NotFoundAlertException;
import local.example.user_permission_management.security.SecurityService;
import local.example.user_permission_management.service.CircleService;
import local.example.user_permission_management.service.dto.request.UpdateCircleRequest;
import local.example.user_permission_management.service.dto.request.CreateCircleRequest;
import local.example.user_permission_management.service.dto.response.CircleResponse;
import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.mapper.CircleMapper;

@Service
public class CircleServiceImpl implements CircleService {
    private final CircleRepository circleRepository;
    private final CircleMapper circleMapper;
    private final UserRepository userRepository;

    public CircleServiceImpl(CircleRepository circleRepository,
            CircleMapper circleMapper, UserRepository userRepository) {
        this.circleRepository = circleRepository;
        this.circleMapper = circleMapper;
        this.userRepository = userRepository;
    }

    @Override
    public CircleResponse save(CreateCircleRequest req) {
        validateCircleInfo(req.getCircleName());
        if (circleRepository.existsByName(req.getCircleName())) {
            throw new BadRequestAlertException("Circle already exists");
        }
        Circles circle = circleMapper.toCircles(req);
        circle.setCreatedBy(SecurityService.getCurrentUserName().orElse("SYSTEM"));
        circleRepository.save(circle);
        return circleMapper.toCircleResponse(circle);
    }

    @Override
    public CircleResponse update(long id, UpdateCircleRequest req) {
        Circles circle = circleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Circle not found"));
        validateCircleInfo(req.getCircleName());
        if (circleRepository.existsByNameAndIdNot(req.getCircleName(), id)) {
            throw new BadRequestAlertException("Circle already exists");
        }
        circle.setCircleName(req.getCircleName());
        circle.setDescription(req.getDescription());
        circle.setUpdatedBy(SecurityService.getCurrentUserName().orElse("SYSTEM"));
        circleRepository.update(circle);
        return circleMapper.toCircleResponse(circle);
    }

    @Override
    public void delete(long id) {
        if (userRepository.countByCircleId(id) > 0) {
            throw new BadRequestAlertException("Cannot delete circle that has active members");
        }
        findCircleById(id);
        circleRepository.deleteById(id);
    }

    private Circles findCircleById(long id) {
        return this.circleRepository.findById(id)
                .orElseThrow(() -> new NotFoundAlertException("Circle not found"));
    }

    @Override
    public CircleResponse findOne(long id) {
        Circles circle = this.circleRepository.findById(id)
                .orElseThrow(() -> new NotFoundAlertException("Circle not found"));
        CircleResponse res = this.circleMapper.toCircleResponse(circle);
        return res;
    }

    @Override
    public PaginationResponse findAll(int page, int size) {
        if (page < 1)
            page = 1;
        if (size < 1)
            size = 10;
        List<Circles> listCircles = this.circleRepository.findAll();
        long totalElements = this.circleRepository.countAll();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        PaginationResponse.Meta meta = new PaginationResponse.Meta();
        meta.setPage(page);
        meta.setSize(size);
        meta.setTotalElements(totalElements);
        meta.setTotalPages(totalPages);
        List<CircleResponse> circleDtoList = listCircles.stream()
                .map(item -> this.circleMapper.toCircleResponse(item))
                .toList();
        PaginationResponse res = new PaginationResponse();
        res.setMeta(meta);
        res.setResult(circleDtoList);
        return res;
    }

    private void validateCircleInfo(String circleName) {
        if (circleName == null || circleName.trim().isEmpty()) {
            throw new BadRequestAlertException("Circle name cannot be blank");
        }
        if (circleName.length() < 2 || circleName.length() > 60) {
            throw new BadRequestAlertException("Role name must be between 2 and 60 characters");
        }
    }
}
