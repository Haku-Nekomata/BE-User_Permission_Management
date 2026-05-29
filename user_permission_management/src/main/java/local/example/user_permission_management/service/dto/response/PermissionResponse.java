package local.example.user_permission_management.service.dto.response;

public class PermissionResponse {
    private Long screenId;
    private String screenCode;
    private String screenName;
    private boolean canView;
    private boolean canEdit;

    public PermissionResponse() {
    }

    public PermissionResponse(Long screenId, String screenCode, String screenName, boolean canView, boolean canEdit) {
        this.screenId = screenId;
        this.screenCode = screenCode;
        this.screenName = screenName;
        this.canView = canView;
        this.canEdit = canEdit;
    }

    public Long getScreenId() {
        return screenId;
    }

    public void setScreenId(Long screenId) {
        this.screenId = screenId;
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

    public boolean isCanView() {
        return canView;
    }

    public void setCanView(boolean canView) {
        this.canView = canView;
    }

    public boolean isCanEdit() {
        return canEdit;
    }

    public void setCanEdit(boolean canEdit) {
        this.canEdit = canEdit;
    }
}