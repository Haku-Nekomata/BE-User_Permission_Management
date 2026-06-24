package local.example.user_permission_management.config;

import java.sql.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DataInitializer {
    private final PasswordEncoder passwordEncoder;

    public void initData() {
        long adminRoleId = createRoleIfNotExist("admin", "Administrator");
        long managerRoleId = createRoleIfNotExist("manager", "Manager");
        long staffRoleId = createRoleIfNotExist("staff", "Staff");
        createUserIfNotExist("admin", adminRoleId);
        createUserIfNotExist("manager", managerRoleId);
        createUserIfNotExist("staff", staffRoleId);
        long userScreenId = createScreenIfNotExist("users", "User Management");
        long roleScreenId = createScreenIfNotExist("roles", "Role Management");
        long circleScreenId = createScreenIfNotExist("circles", "Circle Management");
        long screenScreenId = createScreenIfNotExist("screens", "Screen Management");
        assignFullPermission(adminRoleId, userScreenId);
        assignFullPermission(adminRoleId, roleScreenId);
        assignFullPermission(adminRoleId, circleScreenId);
        assignFullPermission(adminRoleId, screenScreenId);
    }

    private long createRoleIfNotExist(String name, String desc) {
        String checkSql = "SELECT id FROM roles WHERE roleName = ?";
        String insertSql = "INSERT INTO roles (roleName, description, isAdmin, createdBy, createdAt) VALUES (?, ?, 1, 'SYSTEM', NOW())";
        try (Connection conn = DataManager.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(checkSql);
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next())
                return rs.getLong("id");
            PreparedStatement insStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            insStmt.setString(1, name);
            insStmt.setString(2, desc);
            insStmt.executeUpdate();
            ResultSet generatedKeys = insStmt.getGeneratedKeys();
            if (generatedKeys.next())
                return generatedKeys.getLong(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void createUserIfNotExist(String name, long roleId) {
        String email = name + "@example.com";
        String checkSql = "SELECT id FROM users WHERE email = ?";
        String insertSql = "INSERT INTO users (username, fullName, email, password_hash, roleId, isActive, isAdmin, createdAt) VALUES (?, ?, ?, ?, ?, 1, 1, NOW())";
        try (Connection conn = DataManager.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(checkSql);
            pstmt.setString(1, email);
            if (pstmt.executeQuery().next())
                return;
            PreparedStatement insStmt = conn.prepareStatement(insertSql);
            insStmt.setString(1, name);
            insStmt.setString(2, name);
            insStmt.setString(3, email);
            insStmt.setString(4, passwordEncoder.encode("123456789"));
            insStmt.setLong(5, roleId);
            insStmt.executeUpdate();
            System.out.println(">>> Created default account: " + name);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private long createScreenIfNotExist(String code, String name) {
        String checkSql = "SELECT id FROM screens WHERE screenCode = ?";
        String insertSql = "INSERT INTO screens (screenCode, screenName) VALUES (?, ?)";
        try (Connection conn = DataManager.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(checkSql);
            pstmt.setString(1, code);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next())
                return rs.getLong("id");
            PreparedStatement insStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            insStmt.setString(1, code);
            insStmt.setString(2, name);
            insStmt.executeUpdate();
            ResultSet keys = insStmt.getGeneratedKeys();
            if (keys.next())
                return keys.getLong(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void assignFullPermission(long roleId, long screenId) {
        String sql = "INSERT INTO permissions (roleId, screenId, canView, canEdit) VALUES (?, ?, 1, 1) " +
                "ON DUPLICATE KEY UPDATE canView = 1, canEdit = 1";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roleId);
            pstmt.setLong(2, screenId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}