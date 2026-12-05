package com.babylon.web;

import com.babylon.model.User;
import com.babylon.service.AccountService;
import com.babylon.service.OrderService;
import com.babylon.service.ReviewService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** GET/POST /profile. Email stays as it was at registration. */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final AccountService accounts = new AccountService();
    private final OrderService orders = new OrderService();
    private final ReviewService reviews = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User member = Web.member(req);
        req.setAttribute("firstName", member.getFirstName());
        req.setAttribute("lastName", member.getLastName());
        req.setAttribute("address", member.getAddress());
        showProfile(req, resp, member);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User member = Web.member(req);
        try {
            User updated = accounts.updateProfile(
                    member.getUserId(),
                    req.getParameter("firstName"),
                    req.getParameter("lastName"),
                    req.getParameter("address"));
            Web.remember(req, updated);
            Web.flash(req, "notice", "Profile saved.");
            Web.redirect(req, resp, "/profile");
        } catch (ServiceException e) {
            req.setAttribute("profileError", e.getMessage());
            req.setAttribute("firstName", req.getParameter("firstName"));
            req.setAttribute("lastName", req.getParameter("lastName"));
            req.setAttribute("address", req.getParameter("address"));
            showProfile(req, resp, member);
        }
    }

    private void showProfile(HttpServletRequest req, HttpServletResponse resp, User member)
            throws ServletException, IOException {
        try {
            req.setAttribute("orderCount", orders.countFor(member.getUserId()));
            req.setAttribute("reviewCount", reviews.countFor(member.getUserId()));
        } catch (ServiceException e) {
            req.setAttribute("orderCount", 0);
            req.setAttribute("reviewCount", 0);
        }
        Web.show(req, resp, "profile.jsp");
    }
}
