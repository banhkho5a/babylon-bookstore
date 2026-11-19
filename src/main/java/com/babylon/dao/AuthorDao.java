package com.babylon.dao;

import com.babylon.model.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the Author table. */
public final class AuthorDao {

    public int insert(Connection conn, Author author) throws SQLException {
        String sql = "INSERT INTO Author (author_name) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getAuthorName());
            ps.executeUpdate();
            int id = UserDao.generatedKey(ps);
            author.setAuthorId(id);
            return id;
        }
    }

    public void update(Connection conn, Author author) throws SQLException {
        String sql = "UPDATE Author SET author_name = ? WHERE author_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, author.getAuthorName());
            ps.setInt(2, author.getAuthorId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int authorId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Author WHERE author_id = ?")) {
            ps.setInt(1, authorId);
            ps.executeUpdate();
        }
    }

    public Author findById(Connection conn, int authorId) throws SQLException {
        String sql = "SELECT author_id, author_name FROM Author WHERE author_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Author> findAll(Connection conn) throws SQLException {
        String sql = "SELECT author_id, author_name FROM Author ORDER BY author_name";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Author> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(map(rs));
            }
            return rows;
        }
    }

    private static Author map(ResultSet rs) throws SQLException {
        Author author = new Author();
        author.setAuthorId(rs.getInt("author_id"));
        author.setAuthorName(rs.getString("author_name"));
        return author;
    }
}
