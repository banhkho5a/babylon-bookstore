package com.babylon.dao;

import com.babylon.model.Book;
import com.babylon.model.CatalogBook;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** JDBC access to the Book table, including catalog searches. */
public final class BookDao {

    private static final String CATALOG_SELECT = """
            SELECT b.book_id, b.title, b.genre, b.release_date, i.price, i.inventory_quantity,
                   (SELECT GROUP_CONCAT(a.author_name ORDER BY a.author_name SEPARATOR ', ')
                      FROM BookAuthor ba
                      JOIN Author a ON a.author_id = ba.author_id
                     WHERE ba.book_id = b.book_id) AS authors,
                   (SELECT ROUND(AVG(r.rating), 2) FROM Review r WHERE r.book_id = b.book_id) AS average_rating,
                   (SELECT COUNT(*) FROM Review r WHERE r.book_id = b.book_id) AS review_count
            FROM Book b
            JOIN InventoryRecord i ON i.book_id = b.book_id
            """;

    public int insert(Connection conn, Book book) throws SQLException {
        String sql = "INSERT INTO Book (title, genre, release_date) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getGenre());
            ps.setDate(3, Date.valueOf(book.getReleaseDate()));
            ps.executeUpdate();
            int id = UserDao.generatedKey(ps);
            book.setBookId(id);
            return id;
        }
    }

    public void update(Connection conn, Book book) throws SQLException {
        String sql = "UPDATE Book SET title = ?, genre = ?, release_date = ? WHERE book_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getGenre());
            ps.setDate(3, Date.valueOf(book.getReleaseDate()));
            ps.setInt(4, book.getBookId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int bookId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Book WHERE book_id = ?")) {
            ps.setInt(1, bookId);
            ps.executeUpdate();
        }
    }

    public Book findById(Connection conn, int bookId) throws SQLException {
        String sql = "SELECT book_id, title, genre, release_date FROM Book WHERE book_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapBook(rs) : null;
            }
        }
    }

    public List<Book> findAll(Connection conn) throws SQLException {
        String sql = "SELECT book_id, title, genre, release_date FROM Book ORDER BY title";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Book> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(mapBook(rs));
            }
            return rows;
        }
    }

    public List<CatalogBook> findCatalog(Connection conn) throws SQLException {
        String sql = CATALOG_SELECT + " ORDER BY b.title";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapCatalogList(rs);
        }
    }

    public List<CatalogBook> searchByTitle(Connection conn, String title) throws SQLException {
        String sql = CATALOG_SELECT + " WHERE b.title LIKE CONCAT('%', ?, '%') ORDER BY b.title";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                return mapCatalogList(rs);
            }
        }
    }

    public List<CatalogBook> searchByAuthor(Connection conn, String authorName) throws SQLException {
        String sql = CATALOG_SELECT + """
                 WHERE EXISTS (
                     SELECT 1
                     FROM BookAuthor ba
                     JOIN Author a ON a.author_id = ba.author_id
                     WHERE ba.book_id = b.book_id
                       AND a.author_name LIKE CONCAT('%', ?, '%')
                 )
                 ORDER BY b.title
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, authorName);
            try (ResultSet rs = ps.executeQuery()) {
                return mapCatalogList(rs);
            }
        }
    }

    public List<CatalogBook> searchByGenre(Connection conn, String genre) throws SQLException {
        String sql = CATALOG_SELECT + " WHERE b.genre = ? ORDER BY b.title";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, genre);
            try (ResultSet rs = ps.executeQuery()) {
                return mapCatalogList(rs);
            }
        }
    }

    /**
     * One search box over title, author, and genre. A blank term lists every book.
     * The sort key is matched against a fixed list, so no request text reaches ORDER BY.
     */
    public List<CatalogBook> searchCatalog(Connection conn, String term, String sort) throws SQLException {
        String sql = CATALOG_SELECT + """
                 WHERE ? = ''
                    OR b.title LIKE CONCAT('%', ?, '%')
                    OR b.genre LIKE CONCAT('%', ?, '%')
                    OR EXISTS (
                        SELECT 1
                        FROM BookAuthor ba
                        JOIN Author a ON a.author_id = ba.author_id
                        WHERE ba.book_id = b.book_id
                          AND a.author_name LIKE CONCAT('%', ?, '%')
                    )
                 ORDER BY\s""" + orderBy(sort);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, term);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return mapCatalogList(rs);
            }
        }
    }

    /** Genre names with how many books each one has, in name order. */
    public Map<String, Integer> countByGenre(Connection conn) throws SQLException {
        String sql = "SELECT genre, COUNT(*) AS books FROM Book GROUP BY genre ORDER BY genre";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Map<String, Integer> rows = new LinkedHashMap<>();
            while (rs.next()) {
                rows.put(rs.getString("genre"), rs.getInt("books"));
            }
            return rows;
        }
    }

    public CatalogBook findCatalogBook(Connection conn, int bookId) throws SQLException {
        String sql = CATALOG_SELECT + " WHERE b.book_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCatalog(rs) : null;
            }
        }
    }

    private static String orderBy(String sort) {
        if ("rating".equals(sort)) {
            return "average_rating DESC, b.title";
        }
        if ("low".equals(sort)) {
            return "i.price, b.title";
        }
        if ("high".equals(sort)) {
            return "i.price DESC, b.title";
        }
        if ("new".equals(sort)) {
            return "b.release_date DESC, b.title";
        }
        return "TRIM(LEADING 'The ' FROM b.title)";
    }

    private static List<CatalogBook> mapCatalogList(ResultSet rs) throws SQLException {
        List<CatalogBook> rows = new ArrayList<>();
        while (rs.next()) {
            rows.add(mapCatalog(rs));
        }
        return rows;
    }

    private static CatalogBook mapCatalog(ResultSet rs) throws SQLException {
        CatalogBook book = new CatalogBook();
        book.setBookId(rs.getInt("book_id"));
        book.setTitle(rs.getString("title"));
        book.setGenre(rs.getString("genre"));
        book.setReleaseDate(rs.getDate("release_date").toLocalDate());
        book.setPrice(rs.getBigDecimal("price"));
        book.setInventoryQuantity(rs.getInt("inventory_quantity"));
        book.setAuthors(rs.getString("authors"));
        book.setAverageRating(rs.getBigDecimal("average_rating"));
        book.setReviewCount(rs.getInt("review_count"));
        return book;
    }

    private static Book mapBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getInt("book_id"));
        book.setTitle(rs.getString("title"));
        book.setGenre(rs.getString("genre"));
        book.setReleaseDate(rs.getDate("release_date").toLocalDate());
        return book;
    }
}
