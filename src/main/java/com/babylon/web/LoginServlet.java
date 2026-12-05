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

/** GET/POST /login. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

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
        String email = req.getParameter("email");
        try {
            User user = accounts.login(email, req.getParameter("password"));
            Web.remember(req, user);
            Web.redirect(req, resp, Web.next(req));
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email);
            show(req, resp);
        }
    }

    private static void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("next", Web.next(req));
        Web.loadWall(req);
        Web.show(req, resp, "login.jsp");
    }
}
