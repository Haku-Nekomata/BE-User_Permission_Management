package local.example.user_permission_management.service;

import java.util.List;

import local.example.user_permission_management.service.dto.request.CreateCircleRequest;
import local.example.user_permission_management.service.dto.request.UpdateCircleRequest;
import local.example.user_permission_management.service.dto.response.CircleResponse;

public interface CircleService {

    CircleResponse save(CreateCircleRequest req);

    CircleResponse update(long id, UpdateCircleRequest req);

    void delete(long id);

    void addUserToCircle(long circleId, long userId);

    void removeUserFromCircle(long userId);

    List<CircleResponse> findAll();
}