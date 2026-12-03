package com.babylon.dao;

import com.babylon.model.OrderItem;
import com.babylon.model.OrderLine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the OrderItem table. */
public final class OrderItemDao {

    public int insert(Connection conn, OrderItem item) throws SQLException {
        String sql = """
                INSERT INTO OrderItem (book_id, order_id, quantity, price_at_purchase)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getBookId());
            ps.setInt(2, item.getOrderId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getPriceAtPurchase());
            ps.executeUpdate();
            int id = UserDao.generatedKey(ps);
            item.setOrderItemId(id);
            return id;
        }
    }

    public void update(Connection conn, OrderItem item) throws SQLException {
        String sql = """
                UPDATE OrderItem
                SET book_id = ?, order_id = ?, quantity = ?, price_at_purchase = ?
                WHERE order_item_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getBookId());
            ps.setInt(2, item.getOrderId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getPriceAtPurchase());
            ps.setInt(5, item.getOrderItemId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int orderItemId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM OrderItem WHERE order_item_id = ?")) {
            ps.setInt(1, orderItemId);
            ps.executeUpdate();
        }
    }

    public OrderItem findById(Connection conn, int orderItemId) throws SQLException {
        String sql = """
                SELECT order_item_id, book_id, order_id, quantity, price_at_purchase
                FROM OrderItem WHERE order_item_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderItemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<OrderItem> findByOrder(Connection conn, int orderId) throws SQLException {
        String sql = """
                SELECT order_item_id, book_id, order_id, quantity, price_at_purchase
                FROM OrderItem WHERE order_id = ? ORDER BY order_item_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<OrderItem> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(map(rs));
                }
                return rows;
            }
        }
    }

    public List<OrderLine> findLinesByOrder(Connection conn, int orderId) throws SQLException {
        String sql = """
                SELECT oi.order_item_id, oi.order_id, oi.book_id, b.title, b.genre,
                       oi.quantity, oi.price_at_purchase,
                       (SELECT GROUP_CONCAT(a.author_name ORDER BY a.author_name SEPARATOR ', ')
                          FROM BookAuthor ba
                          JOIN Author a ON a.author_id = ba.author_id
                         WHERE ba.book_id = b.book_id) AS authors
                FROM OrderItem oi
                JOIN Book b ON b.book_id = oi.book_id
                WHERE oi.order_id = ?
                ORDER BY b.title
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<OrderLine> rows = new ArrayList<>();
                while (rs.next()) {
                    OrderLine line = new OrderLine();
                    line.setOrderItemId(rs.getInt("order_item_id"));
                    line.setOrderId(rs.getInt("order_id"));
                    line.setBookId(rs.getInt("book_id"));
                    line.setTitle(rs.getString("title"));
                    line.setGenre(rs.getString("genre"));
                    line.setAuthors(rs.getString("authors"));
                    line.setQuantity(rs.getInt("quantity"));
                    line.setPriceAtPurchase(rs.getBigDecimal("price_at_purchase"));
                    rows.add(line);
                }
                return rows;
            }
        }
    }

    public List<OrderItem> findAll(Connection conn) throws SQLException {
        String sql = """
                SELECT order_item_id, book_id, order_id, quantity, price_at_purchase
                FROM OrderItem ORDER BY order_item_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<OrderItem> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(map(rs));
            }
            return rows;
        }
    }

    private static OrderItem map(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setOrderItemId(rs.getInt("order_item_id"));
        item.setBookId(rs.getInt("book_id"));
        item.setOrderId(rs.getInt("order_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPriceAtPurchase(rs.getBigDecimal("price_at_purchase"));
        return item;
    }
}
