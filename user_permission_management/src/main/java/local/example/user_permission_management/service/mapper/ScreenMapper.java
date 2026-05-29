package local.example.user_permission_management.service.mapper;

import org.springframework.stereotype.Component;

import local.example.user_permission_management.domain.Screens;
import local.example.user_permission_management.service.dto.response.ScreenResponse;

@Component
public class ScreenMapper {

    public ScreenResponse toScreenResponse(Screens screen) {

        if (screen == null) {
            return null;
        }

        ScreenResponse res = new ScreenResponse();

        res.setId(screen.getId());
        res.setScreenCode(screen.getScreenCode());
        res.setScreenName(screen.getScreenName());

        return res;
    }
}