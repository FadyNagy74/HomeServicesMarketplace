package com.homeservices.user.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.homeservices.user.entity.User;
import com.homeservices.user.Results.Result;
import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private DataSource dataSource;

    public UserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public Result addUser(User user) {
        String insertUserSql = "INSERT INTO users (username, password, profession_type) VALUES (?, ?, ?)";
        String selectRoleSql = "SELECT id FROM roles WHERE name = ?";
        String insertUserRoleSql = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            int userId = -1;
            try (PreparedStatement preparedStatement = conn.prepareStatement(insertUserSql,
                    Statement.RETURN_GENERATED_KEYS)) {
                preparedStatement.setString(1, user.getUsername());
                preparedStatement.setString(2, user.getPassword());
                preparedStatement.setString(3, user.getProfessionType());
                preparedStatement.executeUpdate();

                try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        userId = resultSet.getInt(1);
                        user.setId(userId);
                    }
                }
            }

            if (userId == -1) {
                conn.rollback();
                return new Result(false, "Failed to create user");
            }

            String roleName = "ROLE_CUSTOMER";
            if (user.getProfessionType() != null && !user.getProfessionType().isEmpty()) {
                roleName = "ROLE_PROFESSIONAL";
            }

            int roleId = -1;
            try (PreparedStatement selectRoleStmt = conn.prepareStatement(selectRoleSql)) {
                selectRoleStmt.setString(1, roleName);
                try (ResultSet resultSet = selectRoleStmt.executeQuery()) {
                    if (resultSet.next()) {
                        roleId = resultSet.getInt("id");
                    }
                }
            }

            if (roleId != -1) {
                try (PreparedStatement insertRoleStmt = conn.prepareStatement(insertUserRoleSql)) {
                    insertRoleStmt.setInt(1, userId);
                    insertRoleStmt.setInt(2, roleId);
                    insertRoleStmt.executeUpdate();
                }
            } else {
                conn.rollback();
                return new Result(false, "Role not found: " + roleName);
            }

            conn.commit();
            return new Result(true, "User created successfully");

        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public Result deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                return new Result(true, "User deleted successfully");
            } else {
                return new Result(false, "User not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public boolean isUsernameTaken(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setString(1, username);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    User user = new User();
                    user.setId(resultSet.getInt("id"));
                    user.setUsername(resultSet.getString("username"));
                    user.setPassword(resultSet.getString("password"));
                    user.setProfessionType(resultSet.getString("profession_type"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<String> getUserRoles(int userId) {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT r.name FROM roles r JOIN user_roles ur ON r.id = ur.role_id WHERE ur.user_id = ?";
        try (Connection conn = getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    roles.add(resultSet.getString("name"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return roles;
    }

    public List<User> getAllUsers() {
        String sql = "SELECT * FROM users";
        List<User> users = new ArrayList<>();
        try (Connection conn = getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    User user = new User();
                    user.setId(resultSet.getInt("id"));
                    user.setUsername(resultSet.getString("username"));
                    user.setPassword(resultSet.getString("password"));
                    user.setProfessionType(resultSet.getString("profession_type"));
                    users.add(user);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }
    public User getUserById(int userId) {
    String sql = "SELECT * FROM users WHERE id = ?";
    try (Connection conn = getConnection();
            PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
        preparedStatement.setInt(1, userId);
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                User user = new User();
                user.setId(resultSet.getInt("id"));
                user.setUsername(resultSet.getString("username"));
                user.setPassword(resultSet.getString("password"));
                user.setProfessionType(resultSet.getString("profession_type"));
                return user;
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}
public void seedAdmin(String username, String password) {
    if (isUsernameTaken(username)) return;

    String insertUserSql = "INSERT INTO users (username, password, profession_type) VALUES (?, ?, NULL)";
    String selectRoleSql = "SELECT id FROM roles WHERE name = 'ROLE_ADMIN'";
    String insertUserRoleSql = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";

    try (Connection conn = getConnection()) {
        conn.setAutoCommit(false);

        int userId = -1;
        try (PreparedStatement ps = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) userId = rs.getInt(1);
            }
        }

        if (userId == -1) { conn.rollback(); return; }

        int roleId = -1;
        try (PreparedStatement ps = conn.prepareStatement(selectRoleSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) roleId = rs.getInt("id");
        }

        if (roleId == -1) { conn.rollback(); return; }

        try (PreparedStatement ps = conn.prepareStatement(insertUserRoleSql)) {
            ps.setInt(1, userId);
            ps.setInt(2, roleId);
            ps.executeUpdate();
        }

        conn.commit();
        System.out.println("Admin user created: " + username);

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
}
