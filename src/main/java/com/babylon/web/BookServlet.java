package com.babylon.web;

import com.babylon.model.Book;
import com.babylon.model.Review;
import com.babylon.model.User;
import com.babylon.service.CatalogService;
import com.babylon.service.ReviewService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** GET /book shows one title. POST writes, edits, or deletes that member's review. */
@WebServlet("/book")
public class BookServlet extends HttpServlet {

    private final CatalogService catalog = new CatalogService();
    private final ReviewService reviews = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int bookId = Web.positive(req.getParameter("id"));
        if (bookId < 0) {
            Web.flash(req, "error", "That book does not exist.");
            Web.redirect(req, resp, "/catalog");
            return;
        }
        try {
            load(req, bookId);
            Web.show(req, resp, "book.jsp");
        } catch (ServiceException e) {
            Web.flash(req, "error", e.getMessage());
            Web.redirect(req, resp, "/catalog");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User member = Web.member(req);
        int bookId = Web.positive(req.getParameter("id"));
        String action = req.getParameter("action");
        if (bookId < 0) {
            Web.flash(req, "error", "That book does not exist.");
            Web.redirect(req, resp, "/catalog");
            return;
        }
        try {
            if ("edit".equals(action)) {
                reviews.edit(member.getUserId(), Web.positive(req.getParameter("reviewId")),
                        Web.positive(req.getParameter("rating")), req.getParameter("bodyText"));
                Web.flash(req, "notice", "Review updated.");
            } else if ("delete".equals(action)) {
                reviews.delete(member.getUserId(), Web.positive(req.getParameter("reviewId")));
                Web.flash(req, "notice", "Review deleted.");
            } else {
                reviews.write(member.getUserId(), bookId,
                        Web.positive(req.getParameter("rating")), req.getParameter("bodyText"));
                Web.flash(req, "notice", "Review posted.");
            }
        } catch (ServiceException e) {
            Web.flash(req, "error", e.getMessage());
        }
        Web.redirect(req, resp, "/book?id=" + bookId);
    }

    private void load(HttpServletRequest req, int bookId) throws ServiceException {
        User member = Web.member(req);
        req.setAttribute("book", catalog.bookDetails(bookId));
        List<Review> posted = reviews.forBook(bookId);
        req.setAttribute("reviews", posted);
        Review own = null;
        for (Review review : posted) {
            if (review.getUserId() == member.getUserId()) {
                own = review;
                break;
            }
        }
        req.setAttribute("ownReview", own);
        boolean waiting = false;
        if (own == null) {
            for (Book book : reviews.booksAwaitingReview(member.getUserId())) {
                if (book.getBookId() == bookId) {
                    waiting = true;
                    break;
                }
            }
        }
        req.setAttribute("canReview", waiting);
    }
}
