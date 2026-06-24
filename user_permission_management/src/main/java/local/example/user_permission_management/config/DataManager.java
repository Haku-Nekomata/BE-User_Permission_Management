package local.example.user_permission_management.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import org.springframework.stereotype.Component;

@Component
public class DataManager {
        private static String url;
        private static String username;
        private static String password;
        static {
                try {
                        Properties properties = new Properties();
                        InputStream inputStream = DataManager.class
                                        .getClassLoader()
                                        .getResourceAsStream(
                                                        "application.properties");
                        properties.load(inputStream);
                        url = properties.getProperty("spring.datasource.url");
                        username = properties.getProperty("spring.datasource.username");
                        password = properties.getProperty("spring.datasource.password");
                        Class.forName("com.mysql.cj.jdbc.Driver");
                } catch (Exception e) {
                        e.printStackTrace();
                }
        }

        public static Connection getConnection() throws SQLException {
                return DriverManager.getConnection(url, username, password);
        }

        public void createTable() {
                String sqlRoles = "CREATE TABLE IF NOT EXISTS roles ("
                                + "id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                                + "roleName NVARCHAR(60) NOT NULL UNIQUE,"
                                + "description TEXT NULL,"
                                + "createdAt DATETIME DEFAULT CURRENT_TIMESTAMP,"
                                + "createdBy VARCHAR(60) NULL,"
                                + "updatedAt DATETIME NULL,"
                                + "updatedBy VARCHAR(60) NULL,"
                                + "isAdmin BOOLEAN"
                                + ")";
                String sqlCircles = "CREATE TABLE IF NOT EXISTS circles ("
                                + "id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                                + "circleName NVARCHAR(60) NOT NULL,"
                                + "description TEXT NULL,"
                                + "createdAt DATETIME DEFAULT CURRENT_TIMESTAMP,"
                                + "createdBy VARCHAR(60) NULL,"
                                + "updatedAt DATETIME NULL,"
                                + "updatedBy VARCHAR(60) NULL"
                                + ")";
                String sqlUsers = "CREATE TABLE IF NOT EXISTS users ("
                                + "id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                                + "email VARCHAR(255) NOT NULL UNIQUE,"
                                + "password_hash VARCHAR(255) NOT NULL,"
                                + "userName VARCHAR(60) NOT NULL,"
                                + "fullName NVARCHAR(60) NOT NULL,"
                                + "gender VARCHAR(10),"
                                + "avatar VARCHAR(255) DEFAULT '/images/default-avatar.png',"
                                + "createdAt DATETIME DEFAULT CURRENT_TIMESTAMP,"
                                + "createdBy VARCHAR(60) NULL,"
                                + "updatedAt DATETIME NULL,"
                                + "updatedBy VARCHAR(60) NULL,"
                                + "isActive BOOLEAN DEFAULT TRUE,"
                                + "isAdmin BOOLEAN,"
                                + "roleId BIGINT NULL,"
                                + "circleId BIGINT NULL,"
                                + "CONSTRAINT fk_users_roles FOREIGN KEY(roleId) REFERENCES roles(id) ON DELETE SET NULL,"
                                + "CONSTRAINT fk_users_circles FOREIGN KEY(circleId) REFERENCES circles(id) ON DELETE SET NULL"
                                + ")";
                String sqlScreens = "CREATE TABLE IF NOT EXISTS screens ("
                                + "id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                                + "screenCode VARCHAR(60) NOT NULL UNIQUE,"
                                + "screenName VARCHAR(60) NOT NULL"
                                + ")";
                String sqlPermissions = "CREATE TABLE IF NOT EXISTS permissions ("
                                + "roleId BIGINT NOT NULL  ,"
                                + "screenId BIGINT NOT NULL,"
                                + "canEdit BOOLEAN DEFAULT FALSE,"
                                + "canView BOOLEAN DEFAULT FALSE,"
                                + "CONSTRAINT unique_role_screen UNIQUE(roleId, screenId),"
                                + "PRIMARY KEY(roleId, screenId),"
                                + "FOREIGN KEY(roleId) REFERENCES roles(id) ON DELETE CASCADE,"
                                + "FOREIGN KEY(screenId) REFERENCES screens(id) ON DELETE CASCADE"
                                + ")";
                try (Connection connection = getConnection();
                                Statement statement = connection.createStatement()) {
                        statement.execute(sqlRoles);
                        statement.execute(sqlCircles);
                        statement.execute(sqlUsers);
                        statement.execute(sqlScreens);
                        statement.execute(sqlPermissions);
                        System.out.println("Database Prepared Success.");
                } catch (SQLException e) {
                        System.err.println("ERROR:" + e.getMessage());
                }
        }
}