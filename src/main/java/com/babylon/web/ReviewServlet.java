package com.babylon.web;

import com.babylon.service.ReviewService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** GET /reviews lists delivered books this member has not reviewed yet. */
@WebServlet("/reviews")
public class ReviewServlet extends HttpServlet {

    private final ReviewService reviews = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("waiting", reviews.booksAwaitingReview(Web.member(req).getUserId()));
            Web.show(req, resp, "reviews.jsp");
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            Web.show(req, resp, "reviews.jsp");
        }
    }
}
