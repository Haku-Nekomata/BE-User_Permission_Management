package local.example.user_permission_management.service;

import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.dto.response.ScreenResponse;

public interface ScreenService {

    PaginationResponse findAll(int page, int size);

    ScreenResponse findOne(long id);
}
