package com.babylon.dao;

import com.babylon.model.AwaitingReview;
import com.babylon.model.Book;
import com.babylon.model.OrderStatus;
import com.babylon.model.Review;
import com.babylon.model.ReviewLine;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the Review table. */
public final class ReviewDao {

    public int insert(Connection conn, Review review) throws SQLException {
        String sql = """
                INSERT INTO Review (book_id, user_id, rating, body_text, post_date)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, review.getBookId());
            ps.setInt(2, review.getUserId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getBodyText());
            ps.setDate(5, Date.valueOf(review.getPostDate()));
            ps.executeUpdate();
            int id = UserDao.generatedKey(ps);
            review.setReviewId(id);
            return id;
        }
    }

    public void update(Connection conn, Review review) throws SQLException {
        String sql = """
                UPDATE Review
                SET book_id = ?, user_id = ?, rating = ?, body_text = ?, post_date = ?
                WHERE review_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, review.getBookId());
            ps.setInt(2, review.getUserId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getBodyText());
            ps.setDate(5, Date.valueOf(review.getPostDate()));
            ps.setInt(6, review.getReviewId());
            ps.executeUpdate();
        }
    }

    public int updateForUser(Connection conn, Review review) throws SQLException {
        String sql = """
                UPDATE Review
                SET rating = ?, body_text = ?, post_date = ?
                WHERE review_id = ? AND user_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, review.getRating());
            ps.setString(2, review.getBodyText());
            ps.setDate(3, Date.valueOf(review.getPostDate()));
            ps.setInt(4, review.getReviewId());
            ps.setInt(5, review.getUserId());
            return ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int reviewId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Review WHERE review_id = ?")) {
            ps.setInt(1, reviewId);
            ps.executeUpdate();
        }
    }

    public int deleteForUser(Connection conn, int reviewId, int userId) throws SQLException {
        String sql = "DELETE FROM Review WHERE review_id = ? AND user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            ps.setInt(2, userId);
            return ps.executeUpdate();
        }
    }

    public boolean hasDeliveredPurchase(Connection conn, int userId, int bookId) throws SQLException {
        String sql = """
                SELECT 1
                FROM OrderItem oi
                JOIN Orders o ON o.order_id = oi.order_id
                WHERE o.user_id = ? AND oi.book_id = ? AND o.status = ?
                LIMIT 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            ps.setString(3, OrderStatus.DELIVERED);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Review findById(Connection conn, int reviewId) throws SQLException {
        String sql = """
                SELECT review_id, book_id, user_id, rating, body_text, post_date
                FROM Review WHERE review_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Review findByUserAndBook(Connection conn, int userId, int bookId) throws SQLException {
        String sql = """
                SELECT review_id, book_id, user_id, rating, body_text, post_date
                FROM Review WHERE user_id = ? AND book_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Book> findBooksAwaitingReview(Connection conn, int userId) throws SQLException {
        String sql = """
                SELECT DISTINCT b.book_id, b.title, b.genre, b.release_date
                FROM OrderItem oi
                JOIN Orders o ON o.order_id = oi.order_id
                JOIN Book b ON b.book_id = oi.book_id
                WHERE o.user_id = ?
                  AND o.status = ?
                  AND NOT EXISTS (
                      SELECT 1 FROM Review r
                      WHERE r.user_id = o.user_id AND r.book_id = oi.book_id
                  )
                ORDER BY b.title
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, OrderStatus.DELIVERED);
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> rows = new ArrayList<>();
                while (rs.next()) {
                    Book book = new Book();
                    book.setBookId(rs.getInt("book_id"));
                    book.setTitle(rs.getString("title"));
                    book.setGenre(rs.getString("genre"));
                    book.setReleaseDate(rs.getDate("release_date").toLocalDate());
                    rows.add(book);
                }
                return rows;
            }
        }
    }

    /** Delivered books this member has not reviewed, with the latest delivery date of each. */
    public List<AwaitingReview> findAwaitingByUser(Connection conn, int userId) throws SQLException {
        String sql = """
                SELECT b.book_id, b.title, b.genre, MAX(o.arrival_date) AS delivered_date,
                       (SELECT GROUP_CONCAT(a.author_name ORDER BY a.author_name SEPARATOR ', ')
                          FROM BookAuthor ba
                          JOIN Author a ON a.author_id = ba.author_id
                         WHERE ba.book_id = b.book_id) AS authors
                FROM OrderItem oi
                JOIN Orders o ON o.order_id = oi.order_id
                JOIN Book b ON b.book_id = oi.book_id
                WHERE o.user_id = ?
                  AND o.status = ?
                  AND NOT EXISTS (
                      SELECT 1 FROM Review r
                      WHERE r.user_id = ? AND r.book_id = oi.book_id
                  )
                GROUP BY b.book_id, b.title, b.genre
                ORDER BY b.title
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, OrderStatus.DELIVERED);
            ps.setInt(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<AwaitingReview> rows = new ArrayList<>();
                while (rs.next()) {
                    AwaitingReview row = new AwaitingReview();
                    row.setBookId(rs.getInt("book_id"));
                    row.setTitle(rs.getString("title"));
                    row.setGenre(rs.getString("genre"));
                    row.setAuthors(rs.getString("authors"));
                    row.setDeliveredDate(rs.getDate("delivered_date").toLocalDate());
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    /** This member's reviews joined to the book each one is about, newest first. */
    public List<ReviewLine> findLinesByUser(Connection conn, int userId) throws SQLException {
        String sql = """
                SELECT r.review_id, r.book_id, r.rating, r.body_text, r.post_date, b.title, b.genre,
                       (SELECT GROUP_CONCAT(a.author_name ORDER BY a.author_name SEPARATOR ', ')
                          FROM BookAuthor ba
                          JOIN Author a ON a.author_id = ba.author_id
                         WHERE ba.book_id = b.book_id) AS authors
                FROM Review r
                JOIN Book b ON b.book_id = r.book_id
                WHERE r.user_id = ?
                ORDER BY r.post_date DESC, r.review_id DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<ReviewLine> rows = new ArrayList<>();
                while (rs.next()) {
                    ReviewLine row = new ReviewLine();
                    row.setReviewId(rs.getInt("review_id"));
                    row.setBookId(rs.getInt("book_id"));
                    row.setRating(rs.getInt("rating"));
                    row.setBodyText(rs.getString("body_text"));
                    row.setPostDate(rs.getDate("post_date").toLocalDate());
                    row.setTitle(rs.getString("title"));
                    row.setGenre(rs.getString("genre"));
                    row.setAuthors(rs.getString("authors"));
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    public int countByUser(Connection conn, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Review WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<Review> findByBook(Connection conn, int bookId) throws SQLException {
        String sql = """
                SELECT review_id, book_id, user_id, rating, body_text, post_date
                FROM Review WHERE book_id = ? ORDER BY post_date DESC, review_id DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return mapList(rs);
            }
        }
    }

    public List<Review> findAll(Connection conn) throws SQLException {
        String sql = """
                SELECT review_id, book_id, user_id, rating, body_text, post_date
                FROM Review ORDER BY review_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapList(rs);
        }
    }

    private static List<Review> mapList(ResultSet rs) throws SQLException {
        List<Review> rows = new ArrayList<>();
        while (rs.next()) {
            rows.add(map(rs));
        }
        return rows;
    }

    private static Review map(ResultSet rs) throws SQLException {
        Review review = new Review();
        review.setReviewId(rs.getInt("review_id"));
        review.setBookId(rs.getInt("book_id"));
        review.setUserId(rs.getInt("user_id"));
        review.setRating(rs.getInt("rating"));
        review.setBodyText(rs.getString("body_text"));
        review.setPostDate(rs.getDate("post_date").toLocalDate());
        return review;
    }
}
