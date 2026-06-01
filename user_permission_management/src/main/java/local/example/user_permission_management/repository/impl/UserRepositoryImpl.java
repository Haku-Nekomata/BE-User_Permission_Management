package local.example.user_permission_management.repository.impl;

import local.example.user_permission_management.config.DataManager;
import local.example.user_permission_management.domain.Users;
import local.example.user_permission_management.domain.enumeration.Gender;
import local.example.user_permission_management.repository.UserRepository;
import local.example.user_permission_management.security.SecurityService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepositoryImpl implements UserRepository {
    @Override
    public void save(Users users) {
        String sql = "INSERT INTO users (username, email, password_hash, isActive, gender, createdBy, createdAt) VALUES (?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, users.getUsername());
            pstmt.setString(2, users.getEmail());
            pstmt.setString(3, users.getPassword());
            pstmt.setBoolean(4, users.isActive());
            pstmt.setString(5, users.getGender() != null ? users.getGender().name() : null);
            pstmt.setString(6, users.getCreatedBy());
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Users user) {
        String sql = "UPDATE users SET username = ?, email = ?, password_hash = ?, isActive = ?, gender = ?, roleId = ?, circleId = ?, updatedBy = ?, updatedAt = NOW() WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setBoolean(4, user.isActive());
            pstmt.setString(5, user.getGender() != null ? user.getGender().name() : null);
            if (user.getRoleId() != null && user.getRoleId() != 0) {
                pstmt.setLong(6, user.getRoleId());
            } else {
                pstmt.setNull(6, java.sql.Types.BIGINT);
            }
            if (user.getCircleId() != null && user.getCircleId() != 0) {
                pstmt.setLong(7, user.getCircleId());
            } else {
                pstmt.setNull(7, java.sql.Types.BIGINT);
            }
            pstmt.setString(8, user.getUpdatedBy());
            pstmt.setLong(9, user.getId());
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Users> findById(long id) {
        String sql = "SELECT u.*, r.roleName, c.circleName " +
                "FROM users u " +
                "LEFT JOIN roles r ON u.roleId = r.id " +
                "LEFT JOIN circles c ON u.circleId = c.id " +
                "WHERE u.id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public Optional<Users> findByEmail(String email) {
        String sql = "SELECT u.*, r.roleName, c.circleName " +
                "FROM users u " +
                "LEFT JOIN roles r ON u.roleId = r.id " +
                "LEFT JOIN circles c ON u.circleId = c.id " +
                "WHERE u.email = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Users> findAll() {
        List<Users> list = new ArrayList<>();
        String sql = "SELECT u.*, r.roleName, c.circleName " +
                "FROM users u " +
                "LEFT JOIN roles r ON u.roleId = r.id " +
                "LEFT JOIN circles c ON u.circleId = c.id";
        try (Connection conn = DataManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToUser(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Users> findAllWithLimitOffset(int offset, int limit) {
        List<Users> list = new ArrayList<>();
        String sql = "SELECT u.*, r.roleName, c.circleName " +
                "FROM users u " +
                "LEFT JOIN roles r ON u.roleId = r.id " +
                "LEFT JOIN circles c ON u.circleId = c.id " +
                "LIMIT ? OFFSET ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            pstmt.setInt(2, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToUser(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public long countAll() {
        long count = 0;
        String sql = "SELECT COUNT(id) FROM users";
        try (Connection conn = DataManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                count = rs.getLong(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    @Override
    public void deleteById(long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Users mapResultSetToUser(ResultSet rs) throws SQLException {
        Users user = new Users();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password_hash"));
        user.setActive(rs.getBoolean("isActive"));
        user.setRoleId(rs.getLong("roleId"));
        user.setCircleId(rs.getObject("circleId") != null ? rs.getLong("circleId") : null);
        String roleName = rs.getString("roleName");
        user.setRoleName(roleName);
        String circleName = rs.getString("circleName");
        user.setCircleName(circleName);
        String genderStr = rs.getString("gender");
        if (genderStr != null && !genderStr.trim().isEmpty()) {
            try {
                user.setGender(Gender.valueOf(genderStr.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.err.println("Gender không hợp lệ: " + genderStr);
            }
        }
        Timestamp createdAt = rs.getTimestamp("createdAt");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toInstant());
        }
        Timestamp updatedAt = rs.getTimestamp("updatedAt");
        if (updatedAt != null) {
            try {
                user.setUpdatedAt(updatedAt.toInstant());
            } catch (Exception e) {
            }
        }
        user.setCreatedBy(rs.getString("createdBy") != null ? rs.getString("createdBy") : "");
        user.setUpdatedBy(rs.getString("updatedBy") != null ? rs.getString("updatedBy") : "");
        return user;
    }

    @Override
    public List<Users> findAllByRoleId(Long roleId, int offset, int limit) {
        List<Users> users = new ArrayList<>();
        String sql = "SELECT u.*, r.roleName, c.circleName " +
                "FROM users u " +
                "LEFT JOIN roles r ON u.roleId = r.id " +
                "LEFT JOIN circles c ON u.circleId = c.id " +
                "WHERE u.roleId = ? " +
                "LIMIT ? OFFSET ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roleId);
            pstmt.setInt(2, limit);
            pstmt.setInt(3, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public long countByRoleId(Long roleId) {
        String sql = "SELECT COUNT(*) FROM users WHERE roleId = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roleId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public void updateRoleId(long userId, Long roleId) {
        String sql = "UPDATE users SET roleId = ?, updatedBy = ?, updatedAt = NOW() WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (roleId != null && roleId > 0) {
                pstmt.setLong(1, roleId);
            } else {
                // Đây là cách gán giá trị NULL cho một cột BIGINT trong JDBC
                pstmt.setNull(1, java.sql.Types.BIGINT);
            }
            pstmt.setString(2, SecurityService.getCurrentUserLogin().orElse("SYSTEM"));
            pstmt.setLong(3, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Users> findByUserName(String userName) {
        String sql = "SELECT u.*, r.roleName, c.circleName " +
                "FROM users u " +
                "LEFT JOIN roles r ON u.roleId = r.id " +
                "LEFT JOIN circles c ON u.circleId = c.id " +
                "WHERE u.userName = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userName);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Users> findAllByCircleId(Long circleId, int offset, int limit) {
        List<Users> users = new ArrayList<>();

        String sql = """
                SELECT u.*, r.roleName, c.circleName
                FROM users u
                LEFT JOIN roles r ON u.roleId = r.id
                LEFT JOIN circles c ON u.circleId = c.id
                WHERE u.circleId = ?
                LIMIT ? OFFSET ?
                """;

        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, circleId);
            pstmt.setInt(2, limit);
            pstmt.setInt(3, offset);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }

    @Override
    public long countByCircleId(Long circleId) {
        String sql = "SELECT COUNT(*) FROM users WHERE circleId = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, circleId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public void updateCircleId(long userId, Long circleId) {
        String sql = "UPDATE users SET circleId = ?, updatedBy = ?, updatedAt = NOW() WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (circleId != null && circleId > 0) {
                pstmt.setLong(1, circleId);
            } else {
                pstmt.setNull(1, java.sql.Types.BIGINT);
            }
            pstmt.setString(2, SecurityService.getCurrentUserLogin().orElse("SYSTEM"));
            pstmt.setLong(3, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}