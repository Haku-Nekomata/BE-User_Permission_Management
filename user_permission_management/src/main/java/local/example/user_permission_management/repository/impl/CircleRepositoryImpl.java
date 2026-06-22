package local.example.user_permission_management.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import local.example.user_permission_management.config.DataManager;
import local.example.user_permission_management.domain.Circles;
import local.example.user_permission_management.repository.CircleRepository;

@Repository
public class CircleRepositoryImpl implements CircleRepository {
    @Override
    public void save(Circles circle) {
        String sql = "INSERT INTO circles (circleName, description, createdBy, createdAt) VALUES (?, ?, ?, NOW())";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, circle.getCircleName());
            pstmt.setString(2, circle.getDescription());
            pstmt.setString(3, circle.getCreatedBy());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Circles> findAll() {
        List<Circles> list = new ArrayList<>();
        String sql = "SELECT * FROM circles";
        try (Connection conn = DataManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToCircle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Optional<Circles> findById(long id) {
        String sql = "SELECT * FROM circles WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next())
                    return Optional.of(mapResultSetToCircle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public void update(Circles circle) {
        String sql = "UPDATE circles SET circleName = ?, description = ?, updatedBy = ?, updatedAt = NOW() WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, circle.getCircleName());
            pstmt.setString(2, circle.getDescription());
            pstmt.setString(3, circle.getUpdatedBy());
            pstmt.setLong(4, circle.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteById(long id) {
        String clearUser = "UPDATE users SET circleId = NULL WHERE circleId = ?";
        String sql = "DELETE FROM circles WHERE id = ?";
        try (Connection conn = DataManager.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(clearUser);
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setLong(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Circles mapResultSetToCircle(ResultSet rs) throws SQLException {
        Circles c = new Circles();
        c.setId(rs.getLong("id"));
        c.setCircleName(rs.getString("circleName"));
        c.setDescription(rs.getString("description"));
        Timestamp createdAt = rs.getTimestamp("createdAt");
        if (createdAt != null) {
            c.setCreatedAt(createdAt.toInstant());
        }
        c.setCreatedBy(rs.getString("createdBy"));
        Timestamp updatedAt = rs.getTimestamp("updatedAt");
        if (updatedAt != null) {
            c.setUpdatedAt(updatedAt.toInstant());
        }
        c.setUpdatedBy(rs.getString("updatedBy"));
        return c;
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(id) FROM circles";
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
    public boolean existsByName(String circleName) {
        String sql = "SELECT 1 FROM circles WHERE circleName = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, circleName);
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
    public boolean existsByNameAndIdNot(String circleName, long id) {
        String sql = """
                SELECT 1 FROM circles
                WHERE circleName = ?
                AND id <> ?
                """;
        try (
                Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);) {
            pstmt.setString(1, circleName);
            pstmt.setLong(2, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}