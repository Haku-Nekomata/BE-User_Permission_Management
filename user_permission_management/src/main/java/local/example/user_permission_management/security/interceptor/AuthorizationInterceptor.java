package local.example.user_permission_management.security.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import local.example.user_permission_management.domain.Users;
import local.example.user_permission_management.repository.RoleRepository;
import local.example.user_permission_management.repository.UserRepository;
import local.example.user_permission_management.security.SecurityService;

@Component
public class AuthorizationInterceptor implements HandlerInterceptor {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    public AuthorizationInterceptor(RoleRepository roleRepository, UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String email = SecurityService.getCurrentUserLogin().orElse(null);
        if (email == null)
            return true;

        Users user = userRepository.findByEmail(email).orElse(null);
        if (user == null || user.getRoleId() == null) {
            response.sendError(403, "Access Denied: No Role Assigned");
            return false;
        }

        String uri = request.getRequestURI();
        String screenCode = extractScreenCode(uri);
        if (screenCode == null) {
            return true;
        }
        String method = request.getMethod();
        String permissionField = method.equalsIgnoreCase("GET") ? "canView" : "canEdit";

        boolean hasAccess = roleRepository.checkPermission(user.getRoleId(), screenCode, permissionField);

        if (!hasAccess) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("You have no authorize at this page");
            return false;
        }

        return true;
    }

    private String extractScreenCode(String uri) {
        if (uri.contains("/api/v1/")) {
            String parts[] = uri.split("/api/v1/");
            return parts[1].split("/")[0];
        }
        return null;
    }
}