package com.babylon.dao;

import com.babylon.model.Order;
import com.babylon.model.OrderStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the Orders table. */
public final class OrderDao {

    public int insert(Connection conn, Order order) throws SQLException {
        String sql = """
                INSERT INTO Orders (user_id, order_date, arrival_date, status)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setDate(2, Date.valueOf(order.getOrderDate()));
            ps.setDate(3, Date.valueOf(order.getArrivalDate()));
            ps.setString(4, order.getStatus());
            ps.executeUpdate();
            int id = UserDao.generatedKey(ps);
            order.setOrderId(id);
            return id;
        }
    }

    public void update(Connection conn, Order order) throws SQLException {
        String sql = """
                UPDATE Orders
                SET user_id = ?, order_date = ?, arrival_date = ?, status = ?
                WHERE order_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, order.getUserId());
            ps.setDate(2, Date.valueOf(order.getOrderDate()));
            ps.setDate(3, Date.valueOf(order.getArrivalDate()));
            ps.setString(4, order.getStatus());
            ps.setInt(5, order.getOrderId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int orderId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Orders WHERE order_id = ?")) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    /** Returns 1 when a Placed order belonging to this member was cancelled. */
    public int cancelIfPlaced(Connection conn, int orderId, int userId) throws SQLException {
        String sql = """
                UPDATE Orders
                SET status = ?
                WHERE order_id = ? AND user_id = ? AND status = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, OrderStatus.CANCELLED);
            ps.setInt(2, orderId);
            ps.setInt(3, userId);
            ps.setString(4, OrderStatus.PLACED);
            return ps.executeUpdate();
        }
    }

    /** Returns 1 when a Placed order was marked En route. The expected arrival date stays. */
    public int markEnRoute(Connection conn, int orderId) throws SQLException {
        String sql = "UPDATE Orders SET status = ? WHERE order_id = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, OrderStatus.EN_ROUTE);
            ps.setInt(2, orderId);
            ps.setString(3, OrderStatus.PLACED);
            return ps.executeUpdate();
        }
    }

    /** Returns 1 when an En route order was marked Delivered and the arrival date replaced. */
    public int markDelivered(Connection conn, int orderId, java.time.LocalDate actualArrival) throws SQLException {
        String sql = """
                UPDATE Orders
                SET status = ?, arrival_date = ?
                WHERE order_id = ? AND status = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, OrderStatus.DELIVERED);
            ps.setDate(2, Date.valueOf(actualArrival));
            ps.setInt(3, orderId);
            ps.setString(4, OrderStatus.EN_ROUTE);
            return ps.executeUpdate();
        }
    }

    public Order findById(Connection conn, int orderId) throws SQLException {
        String sql = """
                SELECT order_id, user_id, order_date, arrival_date, status
                FROM Orders WHERE order_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Order> findByUser(Connection conn, int userId) throws SQLException {
        String sql = """
                SELECT order_id, user_id, order_date, arrival_date, status
                FROM Orders WHERE user_id = ?
                ORDER BY order_date DESC, order_id DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return mapList(rs);
            }
        }
    }

    public int countByUser(Connection conn, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Orders WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<Order> findAll(Connection conn) throws SQLException {
        String sql = """
                SELECT order_id, user_id, order_date, arrival_date, status
                FROM Orders ORDER BY order_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapList(rs);
        }
    }

    private static List<Order> mapList(ResultSet rs) throws SQLException {
        List<Order> rows = new ArrayList<>();
        while (rs.next()) {
            rows.add(map(rs));
        }
        return rows;
    }

    private static Order map(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setOrderDate(rs.getDate("order_date").toLocalDate());
        order.setArrivalDate(rs.getDate("arrival_date").toLocalDate());
        order.setStatus(rs.getString("status"));
        return order;
    }
}
