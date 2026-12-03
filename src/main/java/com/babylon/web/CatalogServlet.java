package com.babylon.web;

import com.babylon.model.CatalogBook;
import com.babylon.service.CatalogService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * GET /catalog is the shelf. q searches title, author, and genre together, genre
 * narrows the result to one genre, sort orders it, and quick opens one book in the
 * side panel. A blank search lists every book.
 */
@WebServlet("/catalog")
public class CatalogServlet extends HttpServlet {

    private static final Set<String> SORTS = Set.of("title", "rating", "low", "high", "new");

    private final CatalogService catalog = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String query = req.getParameter("q");
        query = query == null ? "" : query.trim();
        String genre = req.getParameter("genre");
        genre = genre == null ? "" : genre.trim();
        String sort = req.getParameter("sort");
        if (sort == null || !SORTS.contains(sort)) {
            sort = "title";
        }
        req.setAttribute("q", query);
        req.setAttribute("genre", genre);
        req.setAttribute("sort", sort);
        try {
            List<CatalogBook> found = catalog.shelf(query, sort);
            Map<String, Integer> genres = catalog.genreCounts();
            int total = 0;
            for (int count : genres.values()) {
                total += count;
            }
            if (!genres.containsKey(genre)) {
                genre = "";
                req.setAttribute("genre", genre);
            }
            List<CatalogBook> shown = new ArrayList<>();
            for (CatalogBook book : found) {
                if (genre.isEmpty() || genre.equals(book.getGenre())) {
                    shown.add(book);
                }
            }
            List<Tab> chips = new ArrayList<>();
            chips.add(new Tab("All", "", found.size(), genre.isEmpty()));
            for (String name : genres.keySet()) {
                int count = 0;
                for (CatalogBook book : found) {
                    if (name.equals(book.getGenre())) {
                        count++;
                    }
                }
                chips.add(new Tab(name, name, count, name.equals(genre)));
            }
            req.setAttribute("books", shown);
            req.setAttribute("chips", chips);
            req.setAttribute("totalBooks", total);
            int quick = Web.positive(req.getParameter("quick"));
            if (quick > 0) {
                req.setAttribute("quickBook", catalog.bookDetails(quick));
            }
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            if (req.getAttribute("books") == null) {
                req.setAttribute("books", List.of());
                req.setAttribute("chips", List.of());
                req.setAttribute("totalBooks", 0);
            }
        }
        Web.show(req, resp, "catalog.jsp");
    }
}
