package local.example.user_permission_management.service.dto.response;

public class ScreenResponse {
    private Long id;
    private String screenCode;
    private String screenName;

    public ScreenResponse() {
    }

    public ScreenResponse(Long id, String screenCode, String screenName) {
        this.id = id;
        this.screenCode = screenCode;
        this.screenName = screenName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getScreenCode() {
        return screenCode;
    }

    public void setScreenCode(String screenCode) {
        this.screenCode = screenCode;
    }

    public String getScreenName() {
        return screenName;
    }

    public void setScreenName(String screenName) {
        this.screenName = screenName;
    }
}
