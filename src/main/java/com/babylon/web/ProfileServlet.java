package com.babylon.web;

import com.babylon.model.User;
import com.babylon.service.AccountService;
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

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.show(req, resp, "profile.jsp");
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
            req.setAttribute("error", e.getMessage());
            Web.show(req, resp, "profile.jsp");
        }
    }
}
