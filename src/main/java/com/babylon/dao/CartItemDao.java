package com.babylon.dao;

import com.babylon.model.CartItem;
import com.babylon.model.CartLine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the CartItem table. */
public final class CartItemDao {

    public int insert(Connection conn, CartItem item) throws SQLException {
        String sql = "INSERT INTO CartItem (book_id, user_id, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getBookId());
            ps.setInt(2, item.getUserId());
            ps.setInt(3, item.getQuantity());
            ps.executeUpdate();
            int id = UserDao.generatedKey(ps);
            item.setCartItemId(id);
            return id;
        }
    }

    public void update(Connection conn, CartItem item) throws SQLException {
        String sql = """
                UPDATE CartItem
                SET book_id = ?, user_id = ?, quantity = ?
                WHERE cart_item_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getBookId());
            ps.setInt(2, item.getUserId());
            ps.setInt(3, item.getQuantity());
            ps.setInt(4, item.getCartItemId());
            ps.executeUpdate();
        }
    }

    public void updateQuantity(Connection conn, int cartItemId, int userId, int quantity) throws SQLException {
        String sql = "UPDATE CartItem SET quantity = ? WHERE cart_item_id = ? AND user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int cartItemId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM CartItem WHERE cart_item_id = ?")) {
            ps.setInt(1, cartItemId);
            ps.executeUpdate();
        }
    }

    public int deleteForUser(Connection conn, int cartItemId, int userId) throws SQLException {
        String sql = "DELETE FROM CartItem WHERE cart_item_id = ? AND user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartItemId);
            ps.setInt(2, userId);
            return ps.executeUpdate();
        }
    }

    public void deleteByUser(Connection conn, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM CartItem WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public CartItem findById(Connection conn, int cartItemId) throws SQLException {
        String sql = "SELECT cart_item_id, book_id, user_id, quantity FROM CartItem WHERE cart_item_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartItemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public CartItem findByUserAndBook(Connection conn, int userId, int bookId) throws SQLException {
        String sql = """
                SELECT cart_item_id, book_id, user_id, quantity
                FROM CartItem WHERE user_id = ? AND book_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<CartItem> findByUser(Connection conn, int userId) throws SQLException {
        String sql = """
                SELECT cart_item_id, book_id, user_id, quantity
                FROM CartItem WHERE user_id = ? ORDER BY cart_item_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<CartItem> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(map(rs));
                }
                return rows;
            }
        }
    }

    public List<CartLine> findLinesByUser(Connection conn, int userId) throws SQLException {
        String sql = """
                SELECT c.cart_item_id, c.book_id, c.user_id, c.quantity, b.title, b.genre,
                       i.price, i.inventory_quantity,
                       (SELECT GROUP_CONCAT(a.author_name ORDER BY a.author_name SEPARATOR ', ')
                          FROM BookAuthor ba
                          JOIN Author a ON a.author_id = ba.author_id
                         WHERE ba.book_id = b.book_id) AS authors
                FROM CartItem c
                JOIN Book b ON b.book_id = c.book_id
                JOIN InventoryRecord i ON i.book_id = c.book_id
                WHERE c.user_id = ?
                ORDER BY b.title
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<CartLine> rows = new ArrayList<>();
                while (rs.next()) {
                    CartLine line = new CartLine();
                    line.setCartItemId(rs.getInt("cart_item_id"));
                    line.setBookId(rs.getInt("book_id"));
                    line.setUserId(rs.getInt("user_id"));
                    line.setQuantity(rs.getInt("quantity"));
                    line.setTitle(rs.getString("title"));
                    line.setPrice(rs.getBigDecimal("price"));
                    line.setGenre(rs.getString("genre"));
                    line.setAuthors(rs.getString("authors"));
                    line.setInventoryQuantity(rs.getInt("inventory_quantity"));
                    rows.add(line);
                }
                return rows;
            }
        }
    }

    public List<CartItem> findAll(Connection conn) throws SQLException {
        String sql = "SELECT cart_item_id, book_id, user_id, quantity FROM CartItem ORDER BY cart_item_id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<CartItem> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(map(rs));
            }
            return rows;
        }
    }

    private static CartItem map(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setCartItemId(rs.getInt("cart_item_id"));
        item.setBookId(rs.getInt("book_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setQuantity(rs.getInt("quantity"));
        return item;
    }
}
