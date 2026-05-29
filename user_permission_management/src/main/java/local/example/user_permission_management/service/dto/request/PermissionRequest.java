package local.example.user_permission_management.service.dto.request;

public class PermissionRequest {
    private Long screenId;
    private boolean canView;
    private boolean canEdit;

    public PermissionRequest() {
    }

    public PermissionRequest(Long screenId, boolean canView, boolean canEdit) {
        this.screenId = screenId;
        this.canView = canView;
        this.canEdit = canEdit;
    }

    public Long getScreenId() {
        return screenId;
    }

    public void setScreenId(Long screenId) {
        this.screenId = screenId;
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
