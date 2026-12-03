package com.babylon.web;

import com.babylon.service.ReviewService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** GET /reviews lists delivered books still waiting for a review, then the member's own reviews. */
@WebServlet("/reviews")
public class ReviewServlet extends HttpServlet {

    private final ReviewService reviews = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int userId = Web.member(req).getUserId();
            req.setAttribute("waiting", reviews.awaiting(userId));
            req.setAttribute("mine", reviews.writtenBy(userId));
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("waiting", List.of());
            req.setAttribute("mine", List.of());
        }
        Web.show(req, resp, "reviews.jsp");
    }
}
