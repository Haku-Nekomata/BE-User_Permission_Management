package local.example.user_permission_management.repository.impl;

import local.example.user_permission_management.config.DataManager;
import local.example.user_permission_management.domain.Roles;
import local.example.user_permission_management.repository.RoleRepository;
import local.example.user_permission_management.service.dto.request.PermissionRequest;
import local.example.user_permission_management.service.dto.response.PermissionResponse;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RoleRepositoryImpl implements RoleRepository {
    @Override
    public void save(Roles roles) {
        String sql = "INSERT INTO roles (roleName, description, createdBy, createdAt) VALUES (?, ?, ?, NOW())";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roles.getRoleName());
            pstmt.setString(2, roles.getDescription());
            pstmt.setString(3, roles.getCreatedBy());
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Roles roles) {
        String sql = "UPDATE roles SET roleName = ?, description = ?, updatedBy = ?, updatedAt = NOW() WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roles.getRoleName());
            pstmt.setString(2, roles.getDescription());
            pstmt.setString(3, roles.getUpdatedBy());
            pstmt.setLong(4, roles.getId());
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Roles> findById(long id) {
        String sql = "SELECT * FROM roles WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next())
                    return Optional.of(mapResultSetToRoles(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Roles> findAll() {
        List<Roles> list = new ArrayList<>();
        String sql = "SELECT * FROM roles";
        try (Connection conn = DataManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next())
                list.add(mapResultSetToRoles(rs));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(id) FROM roles";
        try (Connection conn = DataManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next())
                return rs.getLong(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public boolean existsByName(String name) {
        String sql = "SELECT 1 FROM roles WHERE roleName = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean existsByNameAndIdNot(String roleName, long id) {
        String sql = """
                SELECT 1 FROM roles
                WHERE roleName = ?
                AND id <> ?
                """;
        try (
                Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);) {
            pstmt.setString(1, roleName);
            pstmt.setLong(2, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean checkPermission(Long roleId, String screenCode, String field) {
        String sql = "SELECT p." + field + " FROM permissions p " +
                "JOIN screens s ON p.screenId = s.id " +
                "WHERE p.roleId = ? AND s.screenCode = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roleId);
            pstmt.setString(2, screenCode);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean(field);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public long saveFullRole(Roles role, List<PermissionRequest> permissions) {
        String sqlRole = "INSERT INTO roles (roleName, description, createdBy, createdAt) VALUES (?, ?, ?, NOW())";
        String sqlPerm = "INSERT INTO permissions (roleId, screenId, canView, canEdit) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DataManager.getConnection();
            conn.setAutoCommit(false);
            long generatedId = -1;
            try (PreparedStatement psRole = conn.prepareStatement(sqlRole, Statement.RETURN_GENERATED_KEYS)) {
                psRole.setString(1, role.getRoleName());
                psRole.setString(2, role.getDescription());
                psRole.setString(3, role.getCreatedBy());
                psRole.executeUpdate();
                ResultSet rs = psRole.getGeneratedKeys();
                if (rs.next()) {
                    generatedId = rs.getLong(1);
                }
            }
            if (generatedId != -1 && permissions != null && !permissions.isEmpty()) {
                try (PreparedStatement psPerm = conn.prepareStatement(sqlPerm)) {
                    for (PermissionRequest p : permissions) {
                        psPerm.setLong(1, generatedId);
                        psPerm.setLong(2, p.getScreenId());
                        psPerm.setInt(3, p.isCanView() ? 1 : 0);
                        psPerm.setInt(4, p.isCanEdit() ? 1 : 0);
                        psPerm.addBatch();
                    }
                    psPerm.executeBatch();
                }
            }
            conn.commit();
            return generatedId;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw new RuntimeException("Database's error when try saving role with permission: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public void updatePermissionsBatch(long roleId, List<PermissionRequest> requests) {
        // Câu lệnh 1: Xóa sạch quyền cũ của Role này
        String deleteSql = "DELETE FROM permissions WHERE roleId = ?";
        String insertSql = "INSERT INTO permissions (roleId, screenId, canView, canEdit) VALUES (?, ?, ?, ?)";
        try (Connection conn = DataManager.getConnection()) {
            conn.setAutoCommit(false); // Quan trọng: Để đảm bảo Xóa và Chèn là một khối thống nhất
            // Bước 1: Xóa hết quyền cũ
            try (PreparedStatement deletePstmt = conn.prepareStatement(deleteSql)) {
                deletePstmt.setLong(1, roleId);
                deletePstmt.executeUpdate();
            }
            // Bước 2: Chèn batch mới
            if (requests != null && !requests.isEmpty()) {
                try (PreparedStatement insertPstmt = conn.prepareStatement(insertSql)) {
                    for (PermissionRequest req : requests) {
                        insertPstmt.setLong(1, roleId);
                        insertPstmt.setLong(2, req.getScreenId());
                        insertPstmt.setBoolean(3, req.isCanView());
                        insertPstmt.setBoolean(4, req.isCanEdit());
                        insertPstmt.addBatch();
                    }
                    insertPstmt.executeBatch();
                }
            }
            conn.commit(); // Lưu thay đổi nếu mọi thứ ổn định
        } catch (SQLException e) {
            // Nếu có lỗi ở bất kỳ bước nào, Rollback lại để không mất dữ liệu cũ
            try (Connection conn = DataManager.getConnection()) {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        }
    }

    @Override
    public void deleteById(long id) {
        String clearUsers = "UPDATE users SET roleId = NULL WHERE roleId = ?";
        String sql = "DELETE FROM roles WHERE id = ?";
        try (Connection conn = DataManager.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(clearUsers);
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setLong(1, id);
            pst.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Roles> findAllWithLimitOffset(int offset, int limit) {
        List<Roles> list = new ArrayList<>();
        String sql = "SELECT * FROM roles LIMIT ? OFFSET ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            pstmt.setInt(2, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next())
                    list.add(mapResultSetToRoles(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<PermissionResponse> findPermissionsByRoleId(long roleId) {
        List<PermissionResponse> list = new ArrayList<>();
        String sql = "SELECT p.screenId, s.screenCode, s.screenName, p.canView, p.canEdit " +
                "FROM permissions p " +
                "JOIN screens s ON p.screenId = s.id " +
                "WHERE p.roleId = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roleId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new PermissionResponse(
                            rs.getLong("screenId"),
                            rs.getString("screenCode"),
                            rs.getString("screenName"),
                            rs.getBoolean("canView"),
                            rs.getBoolean("canEdit")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Roles mapResultSetToRoles(ResultSet rs) throws SQLException {
        Roles role = new Roles();
        role.setId(rs.getLong("id"));
        role.setRoleName(rs.getString("roleName"));
        role.setDescription(rs.getString("description"));
        Timestamp createdAt = rs.getTimestamp("createdAt");
        if (createdAt != null)
            role.setCreatedAt(createdAt.toInstant());
        role.setCreatedBy(rs.getString("createdBy"));
        Timestamp updatedAt = rs.getTimestamp("updatedAt");
        if (updatedAt != null)
            role.setUpdatedAt(updatedAt.toInstant());
        role.setUpdatedBy(rs.getString("updatedBy"));
        return role;
    }
}