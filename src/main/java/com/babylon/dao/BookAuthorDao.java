package com.babylon.dao;

import com.babylon.model.BookAuthor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC access to the BookAuthor table.
 * The table has no non-key columns, so a change of author is a delete plus an insert.
 */
public final class BookAuthorDao {

    public void insert(Connection conn, BookAuthor link) throws SQLException {
        String sql = "INSERT INTO BookAuthor (book_id, author_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, link.getBookId());
            ps.setInt(2, link.getAuthorId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int bookId, int authorId) throws SQLException {
        String sql = "DELETE FROM BookAuthor WHERE book_id = ? AND author_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.setInt(2, authorId);
            ps.executeUpdate();
        }
    }

    public List<BookAuthor> findByBook(Connection conn, int bookId) throws SQLException {
        String sql = "SELECT book_id, author_id FROM BookAuthor WHERE book_id = ? ORDER BY author_id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return mapList(rs);
            }
        }
    }

    public List<BookAuthor> findByAuthor(Connection conn, int authorId) throws SQLException {
        String sql = "SELECT book_id, author_id FROM BookAuthor WHERE author_id = ? ORDER BY book_id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                return mapList(rs);
            }
        }
    }

    public List<BookAuthor> findAll(Connection conn) throws SQLException {
        String sql = "SELECT book_id, author_id FROM BookAuthor ORDER BY book_id, author_id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapList(rs);
        }
    }

    private static List<BookAuthor> mapList(ResultSet rs) throws SQLException {
        List<BookAuthor> rows = new ArrayList<>();
        while (rs.next()) {
            BookAuthor link = new BookAuthor();
            link.setBookId(rs.getInt("book_id"));
            link.setAuthorId(rs.getInt("author_id"));
            rows.add(link);
        }
        return rows;
    }
}
