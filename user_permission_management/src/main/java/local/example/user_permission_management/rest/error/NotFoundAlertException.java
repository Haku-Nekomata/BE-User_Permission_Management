package local.example.user_permission_management.rest.error;

public class NotFoundAlertException extends RuntimeException {
    public NotFoundAlertException(String message) {
        super(message);
    }
}
