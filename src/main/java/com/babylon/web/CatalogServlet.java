package com.babylon.web;

import com.babylon.service.CatalogService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** GET /catalog. A blank search lists every book. */
@WebServlet("/catalog")
public class CatalogServlet extends HttpServlet {

    private final CatalogService catalog = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String by = req.getParameter("by");
        String query = req.getParameter("q");
        if (by == null || by.isBlank()) {
            by = "title";
        }
        req.setAttribute("by", by);
        req.setAttribute("q", query == null ? "" : query);
        try {
            if (query == null || query.isBlank()) {
                req.setAttribute("books", catalog.listBooks());
            } else if ("author".equals(by)) {
                req.setAttribute("books", catalog.searchByAuthor(query));
            } else if ("genre".equals(by)) {
                req.setAttribute("books", catalog.searchByGenre(query));
            } else {
                req.setAttribute("books", catalog.searchByTitle(query));
            }
            Web.show(req, resp, "catalog.jsp");
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            Web.show(req, resp, "catalog.jsp");
        }
    }
}
