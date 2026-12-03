package com.babylon.web;

import com.babylon.model.User;
import com.babylon.service.OrderService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** GET /orders lists history. POST places the current cart or cancels a placed order. */
@WebServlet("/orders")
public class OrderServlet extends HttpServlet {

    private final OrderService orders = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("history", orders.history(Web.member(req).getUserId()));
            Web.show(req, resp, "orders.jsp");
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            Web.show(req, resp, "orders.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User member = Web.member(req);
        String action = req.getParameter("action");
        try {
            if ("cancel".equals(action)) {
                orders.cancel(member.getUserId(), Web.positive(req.getParameter("orderId")));
                Web.flash(req, "notice", "Order cancelled and the payment refunded.");
                Web.redirect(req, resp, "/orders");
                return;
            }
            if (!"place".equals(action)) {
                Web.flash(req, "error", "That order action is not available.");
                Web.redirect(req, resp, "/orders");
                return;
            }
            LocalDate arrival = LocalDate.parse(req.getParameter("arrivalDate"));
            int orderId = orders.placeOrder(member.getUserId(), req.getParameter("paymentMethod"), arrival);
            Web.flash(req, "notice", "Order " + orderId + " placed.");
            Web.redirect(req, resp, "/orders");
        } catch (DateTimeParseException e) {
            Web.flash(req, "error", "Enter an arrival date.");
            Web.redirect(req, resp, "/cart");
        } catch (ServiceException e) {
            Web.flash(req, "error", e.getMessage());
            Web.redirect(req, resp, "cancel".equals(action) ? "/orders" : "/cart");
        }
    }
}
