package local.example.user_permission_management.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import local.example.user_permission_management.config.DataManager;
import local.example.user_permission_management.domain.Screens;
import local.example.user_permission_management.repository.ScreenRepository;

@Repository
public class ScreenRepositoryImpl implements ScreenRepository {

    @Override
    public List<Screens> findAll() {
        List<Screens> screens = new ArrayList<>();
        String sql = "SELECT * FROM screens";
        try (Connection conn = DataManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                screens.add(mapResultSetToScreen(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return screens;
    }

    @Override
    public List<Screens> findAllWithLimitOffset(int offset, int limit) {

        List<Screens> screens = new ArrayList<>();

        String sql = """
                SELECT *
                FROM screens
                ORDER BY id DESC
                LIMIT ? OFFSET ?
                """;

        try (
                Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            pstmt.setInt(2, offset);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    screens.add(mapResultSetToScreen(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return screens;
    }

    @Override
    public long countAll() {

        String sql = "SELECT COUNT(*) FROM screens";

        try (
                Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    @Override
    public Optional<Screens> findById(long id) {
        String sql = "SELECT * FROM screens WHERE id = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToScreen(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public Optional<Screens> findByCode(String screenCode) {
        String sql = "SELECT * FROM screens WHERE screenCode = ?";
        try (Connection conn = DataManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, screenCode);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToScreen(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private Screens mapResultSetToScreen(ResultSet rs) throws SQLException {
        Screens s = new Screens();
        s.setId(rs.getLong("id"));
        s.setScreenCode(rs.getString("screenCode"));
        s.setScreenName(rs.getString("screenName"));
        return s;
    }
}