package com.babylon.dao;

import com.babylon.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the User table. */
public final class UserDao {

    public int insert(Connection conn, User user) throws SQLException {
        String sql = """
                INSERT INTO `User` (first_name, last_name, address, email_address, password_hash)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getAddress());
            ps.setString(4, user.getEmailAddress());
            ps.setString(5, user.getPasswordHash());
            ps.executeUpdate();
            int id = generatedKey(ps);
            user.setUserId(id);
            return id;
        }
    }

    public void update(Connection conn, User user) throws SQLException {
        String sql = """
                UPDATE `User`
                SET first_name = ?, last_name = ?, address = ?, email_address = ?, password_hash = ?
                WHERE user_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getAddress());
            ps.setString(4, user.getEmailAddress());
            ps.setString(5, user.getPasswordHash());
            ps.setInt(6, user.getUserId());
            ps.executeUpdate();
        }
    }

    public void updateProfile(Connection conn, int userId, String firstName, String lastName, String address)
            throws SQLException {
        String sql = """
                UPDATE `User`
                SET first_name = ?, last_name = ?, address = ?
                WHERE user_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, address);
            ps.setInt(4, userId);
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM `User` WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public User findById(Connection conn, int userId) throws SQLException {
        String sql = """
                SELECT user_id, first_name, last_name, address, email_address, password_hash
                FROM `User` WHERE user_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public User findByEmail(Connection conn, String emailAddress) throws SQLException {
        String sql = """
                SELECT user_id, first_name, last_name, address, email_address, password_hash
                FROM `User` WHERE email_address = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailAddress);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<User> findAll(Connection conn) throws SQLException {
        String sql = """
                SELECT user_id, first_name, last_name, address, email_address, password_hash
                FROM `User` ORDER BY user_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<User> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(map(rs));
            }
            return rows;
        }
    }

    private static User map(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setAddress(rs.getString("address"));
        user.setEmailAddress(rs.getString("email_address"));
        user.setPasswordHash(rs.getString("password_hash"));
        return user;
    }

    static int generatedKey(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new SQLException("Insert did not return a generated key");
            }
            return keys.getInt(1);
        }
    }
}
