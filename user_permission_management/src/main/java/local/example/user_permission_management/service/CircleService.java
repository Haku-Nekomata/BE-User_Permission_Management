package local.example.user_permission_management.service;

import local.example.user_permission_management.service.dto.request.CreateCircleRequest;
import local.example.user_permission_management.service.dto.request.UpdateCircleRequest;
import local.example.user_permission_management.service.dto.response.CircleResponse;
import local.example.user_permission_management.service.dto.response.PaginationResponse;

public interface CircleService {
    CircleResponse save(CreateCircleRequest req);

    CircleResponse update(long id, UpdateCircleRequest req);

    void delete(long id);

    CircleResponse findOne(long id);

    PaginationResponse findAll(int page, int size);

}