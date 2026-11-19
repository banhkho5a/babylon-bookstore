package com.babylon.dao;

import com.babylon.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the Payment table. */
public final class PaymentDao {

    public int insert(Connection conn, Payment payment) throws SQLException {
        String sql = """
                INSERT INTO Payment (order_id, payment_method, amount, payment_status)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getOrderId());
            ps.setString(2, payment.getPaymentMethod());
            ps.setBigDecimal(3, payment.getAmount());
            ps.setString(4, payment.getPaymentStatus());
            ps.executeUpdate();
            int id = UserDao.generatedKey(ps);
            payment.setPaymentId(id);
            return id;
        }
    }

    public void update(Connection conn, Payment payment) throws SQLException {
        String sql = """
                UPDATE Payment
                SET order_id = ?, payment_method = ?, amount = ?, payment_status = ?
                WHERE payment_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payment.getOrderId());
            ps.setString(2, payment.getPaymentMethod());
            ps.setBigDecimal(3, payment.getAmount());
            ps.setString(4, payment.getPaymentStatus());
            ps.setInt(5, payment.getPaymentId());
            ps.executeUpdate();
        }
    }

    public int refundForOrder(Connection conn, int orderId) throws SQLException {
        String sql = """
                UPDATE Payment
                SET payment_status = 'refunded'
                WHERE order_id = ? AND payment_status = 'paid'
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            return ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int paymentId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Payment WHERE payment_id = ?")) {
            ps.setInt(1, paymentId);
            ps.executeUpdate();
        }
    }

    public Payment findById(Connection conn, int paymentId) throws SQLException {
        String sql = """
                SELECT payment_id, order_id, payment_method, amount, payment_status
                FROM Payment WHERE payment_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Payment findByOrder(Connection conn, int orderId) throws SQLException {
        String sql = """
                SELECT payment_id, order_id, payment_method, amount, payment_status
                FROM Payment WHERE order_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Payment> findAll(Connection conn) throws SQLException {
        String sql = """
                SELECT payment_id, order_id, payment_method, amount, payment_status
                FROM Payment ORDER BY payment_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Payment> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(map(rs));
            }
            return rows;
        }
    }

    private static Payment map(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setOrderId(rs.getInt("order_id"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setPaymentStatus(rs.getString("payment_status"));
        return payment;
    }
}
