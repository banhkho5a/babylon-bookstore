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

/** GET/POST /register. A new member is logged in immediately. */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final AccountService accounts = new AccountService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (Web.member(req) != null) {
            Web.redirect(req, resp, Web.next(req));
            return;
        }
        show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String firstName = req.getParameter("firstName");
        String lastName = req.getParameter("lastName");
        String address = req.getParameter("address");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");
        keep(req, firstName, lastName, address, email);
        if (password == null || !password.equals(confirm)) {
            req.setAttribute("error", "The two passwords do not match.");
            show(req, resp);
            return;
        }
        try {
            User user = accounts.register(firstName, lastName, address, email, password);
            Web.remember(req, user);
            Web.flash(req, "notice", "Welcome to Babylon, " + user.getFirstName() + ".");
            Web.redirect(req, resp, Web.next(req));
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            show(req, resp);
        }
    }

    private static void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("next", Web.next(req));
        Web.loadWall(req);
        Web.show(req, resp, "register.jsp");
    }

    private static void keep(HttpServletRequest req, String firstName, String lastName, String address, String email) {
        req.setAttribute("firstName", firstName);
        req.setAttribute("lastName", lastName);
        req.setAttribute("address", address);
        req.setAttribute("email", email);
    }
}
