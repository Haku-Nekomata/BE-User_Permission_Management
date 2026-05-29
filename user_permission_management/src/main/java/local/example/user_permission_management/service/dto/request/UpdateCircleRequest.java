package local.example.user_permission_management.service.dto.request;

public class UpdateCircleRequest {
    private String circleName;
    private String description;

    public UpdateCircleRequest() {
    }

    public UpdateCircleRequest(String circleName, String description) {
        this.circleName = circleName;
        this.description = description;
    }

    public String getCircleName() {
        return circleName;
    }

    public void setCircleName(String circleName) {
        this.circleName = circleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
