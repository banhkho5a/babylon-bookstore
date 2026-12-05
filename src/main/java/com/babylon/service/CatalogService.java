package com.babylon.service;

import com.babylon.dao.BookDao;
import com.babylon.model.CatalogBook;

import java.util.List;
import java.util.Map;

/** Browse and search the catalog. */
public final class CatalogService {

    private final BookDao books = new BookDao();

    public List<CatalogBook> listBooks() throws ServiceException {
        return Connections.query(books::findCatalog);
    }

    public List<CatalogBook> searchByTitle(String title) throws ServiceException {
        String query = required(title);
        return Connections.query(conn -> books.searchByTitle(conn, query));
    }

    public List<CatalogBook> searchByAuthor(String authorName) throws ServiceException {
        String query = required(authorName);
        return Connections.query(conn -> books.searchByAuthor(conn, query));
    }

    public List<CatalogBook> searchByGenre(String genre) throws ServiceException {
        String query = required(genre);
        return Connections.query(conn -> books.searchByGenre(conn, query));
    }

    /** The shelf: one term matched against title, author, and genre. Blank lists everything. */
    public List<CatalogBook> shelf(String term, String sort) throws ServiceException {
        String query = term == null ? "" : term.trim();
        return Connections.query(conn -> books.searchCatalog(conn, query, sort));
    }

    public Map<String, Integer> genreCounts() throws ServiceException {
        return Connections.query(books::countByGenre);
    }

    public CatalogBook bookDetails(int bookId) throws ServiceException {
        CatalogBook book = Connections.query(conn -> books.findCatalogBook(conn, bookId));
        if (book == null) {
            throw new ServiceException("That book does not exist.");
        }
        return book;
    }

    private static String required(String value) throws ServiceException {
        if (value == null || value.isBlank()) {
            throw new ServiceException("Enter a search term.");
        }
        return value.trim();
    }
}
