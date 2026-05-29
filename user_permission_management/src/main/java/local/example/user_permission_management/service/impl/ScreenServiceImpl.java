package local.example.user_permission_management.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import local.example.user_permission_management.domain.Screens;
import local.example.user_permission_management.repository.ScreenRepository;
import local.example.user_permission_management.service.ScreenService;
import local.example.user_permission_management.service.dto.response.PaginationResponse;
import local.example.user_permission_management.service.dto.response.ScreenResponse;
import local.example.user_permission_management.service.mapper.ScreenMapper;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ScreenServiceImpl implements ScreenService {

    private final ScreenRepository screenRepository;
    private final ScreenMapper screenMapper;

    public ScreenServiceImpl(
            ScreenRepository screenRepository,
            ScreenMapper screenMapper) {

        this.screenRepository = screenRepository;
        this.screenMapper = screenMapper;
    }

    @Override
    public PaginationResponse findAll(int page, int size) {

        if (page < 1)
            page = 1;

        if (size < 1)
            size = 10;

        int offset = (page - 1) * size;

        List<Screens> listScreens = this.screenRepository.findAllWithLimitOffset(offset, size);

        long totalElements = this.screenRepository.countAll();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        PaginationResponse.Meta meta = new PaginationResponse.Meta();

        meta.setPage(page);
        meta.setSize(size);
        meta.setTotalElements(totalElements);
        meta.setTotalPages(totalPages);

        List<ScreenResponse> screenDtoList = listScreens.stream()
                .map(item -> this.screenMapper.toScreenResponse(item))
                .toList();

        PaginationResponse res = new PaginationResponse();

        res.setMeta(meta);
        res.setResult(screenDtoList);

        return res;
    }

    @Override
    public ScreenResponse findOne(long id) {

        Screens screen = screenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Screen không tồn tại với ID: " +
                        id));

        return screenMapper.toScreenResponse(screen);
    }

}