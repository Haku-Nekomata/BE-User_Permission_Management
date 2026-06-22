package local.example.user_permission_management.service.mapper;

import org.springframework.stereotype.Component;
import local.example.user_permission_management.domain.Circles;
import local.example.user_permission_management.service.dto.request.CreateCircleRequest;
import local.example.user_permission_management.service.dto.response.CircleResponse;

@Component
public class CircleMapper {
    public Circles toCircles(CreateCircleRequest req) {
        if (req == null) {
            return null;
        }
        Circles circle = new Circles();
        circle.setCircleName(req.getCircleName());
        circle.setDescription(req.getDescription());
        return circle;
    }

    public CircleResponse toCircleResponse(Circles circle) {
        if (circle == null) {
            return null;
        }
        CircleResponse res = new CircleResponse();
        res.setId(circle.getId());
        res.setCircleName(circle.getCircleName());
        res.setDescription(circle.getDescription());
        res.setCreatedAt(circle.getCreatedAt());
        res.setCreatedBy(circle.getCreatedBy());
        res.setUpdatedAt(circle.getUpdatedAt());
        res.setUpdatedBy(circle.getUpdatedBy());
        return res;
    }
}
