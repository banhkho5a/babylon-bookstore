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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
        String page = "/book?id=" + bookId;
        if ("delete".equals(action)) {
            try {
                reviews.delete(member.getUserId(), Web.positive(req.getParameter("reviewId")));
                Web.flash(req, "notice", "Review deleted.");
            } catch (ServiceException e) {
                Web.flash(req, "error", e.getMessage());
            }
            Web.redirect(req, resp, Web.back(req, page + "#reviews"));
            return;
        }
        int rating = Web.positive(req.getParameter("rating"));
        String bodyText = req.getParameter("bodyText");
        try {
            if ("edit".equals(action)) {
                reviews.edit(member.getUserId(), Web.positive(req.getParameter("reviewId")), rating, bodyText);
                Web.flash(req, "notice", "Review updated.");
            } else {
                reviews.write(member.getUserId(), bookId, rating, bodyText);
                Web.flash(req, "notice", "Review posted.");
            }
            Web.redirect(req, resp, page + "#reviews");
        } catch (ServiceException e) {
            // Back to the open form with what was typed, so nothing has to be entered twice.
            Web.flash(req, "reviewError", e.getMessage());
            Web.flash(req, "draftRating", Math.max(rating, 0));
            Web.flash(req, "draftText", bodyText == null ? "" : bodyText);
            Web.redirect(req, resp, page + "&edit=1#reviews");
        }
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
        req.setAttribute("editing", own != null && req.getParameter("edit") != null);

        // The form opens on the rating picked on the Reviews page, else on the saved review.
        int picked = Web.positive(req.getParameter("rating"));
        int draftRating = picked >= 1 && picked <= 5 ? picked : (own == null ? 0 : own.getRating());
        req.setAttribute("startRating", draftRating);
        req.setAttribute("startText", own == null ? "" : own.getBodyText());

        List<Map<String, Integer>> spread = new ArrayList<>();
        for (int stars = 5; stars >= 1; stars--) {
            int count = 0;
            for (Review review : posted) {
                if (review.getRating() == stars) {
                    count++;
                }
            }
            int width = posted.isEmpty() ? 0 : Math.round(count * 100f / posted.size());
            spread.add(Map.of("stars", stars, "count", count, "width", width));
        }
        req.setAttribute("spread", spread);
    }
}
