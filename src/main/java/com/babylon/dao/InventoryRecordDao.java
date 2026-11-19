package com.babylon.dao;

import com.babylon.model.InventoryRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the InventoryRecord table. */
public final class InventoryRecordDao {

    public int insert(Connection conn, InventoryRecord record) throws SQLException {
        String sql = """
                INSERT INTO InventoryRecord (book_id, price, inventory_quantity)
                VALUES (?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, record.getBookId());
            ps.setBigDecimal(2, record.getPrice());
            ps.setInt(3, record.getInventoryQuantity());
            ps.executeUpdate();
            int id = UserDao.generatedKey(ps);
            record.setInventoryRecordId(id);
            return id;
        }
    }

    public void update(Connection conn, InventoryRecord record) throws SQLException {
        String sql = """
                UPDATE InventoryRecord
                SET book_id = ?, price = ?, inventory_quantity = ?
                WHERE inventory_record_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, record.getBookId());
            ps.setBigDecimal(2, record.getPrice());
            ps.setInt(3, record.getInventoryQuantity());
            ps.setInt(4, record.getInventoryRecordId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int inventoryRecordId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM InventoryRecord WHERE inventory_record_id = ?")) {
            ps.setInt(1, inventoryRecordId);
            ps.executeUpdate();
        }
    }

    /**
     * Adds {@code delta} to the on-hand count. A negative delta will not drive
     * the count below zero. Returns false when that book has no row or not enough stock.
     */
    public boolean addQuantity(Connection conn, int bookId, int delta) throws SQLException {
        String sql = """
                UPDATE InventoryRecord
                SET inventory_quantity = inventory_quantity + ?
                WHERE book_id = ? AND inventory_quantity + ? >= 0
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, bookId);
            ps.setInt(3, delta);
            return ps.executeUpdate() == 1;
        }
    }

    public InventoryRecord findById(Connection conn, int inventoryRecordId) throws SQLException {
        String sql = """
                SELECT inventory_record_id, book_id, price, inventory_quantity
                FROM InventoryRecord WHERE inventory_record_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inventoryRecordId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public InventoryRecord findByBookId(Connection conn, int bookId) throws SQLException {
        String sql = """
                SELECT inventory_record_id, book_id, price, inventory_quantity
                FROM InventoryRecord WHERE book_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<InventoryRecord> findAll(Connection conn) throws SQLException {
        String sql = """
                SELECT inventory_record_id, book_id, price, inventory_quantity
                FROM InventoryRecord ORDER BY book_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<InventoryRecord> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(map(rs));
            }
            return rows;
        }
    }

    private static InventoryRecord map(ResultSet rs) throws SQLException {
        InventoryRecord record = new InventoryRecord();
        record.setInventoryRecordId(rs.getInt("inventory_record_id"));
        record.setBookId(rs.getInt("book_id"));
        record.setPrice(rs.getBigDecimal("price"));
        record.setInventoryQuantity(rs.getInt("inventory_quantity"));
        return record;
    }
}
