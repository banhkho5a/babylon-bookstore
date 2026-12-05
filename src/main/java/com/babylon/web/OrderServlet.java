package com.babylon.web;

import com.babylon.model.OrderHistory;
import com.babylon.model.OrderStatus;
import com.babylon.model.ReviewLine;
import com.babylon.model.User;
import com.babylon.service.OrderService;
import com.babylon.service.ReviewService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** GET /orders lists history. POST places the current cart or cancels a placed order. */
@WebServlet("/orders")
public class OrderServlet extends HttpServlet {

    private static final List<String> STATUSES = List.of(
            OrderStatus.PLACED, OrderStatus.EN_ROUTE, OrderStatus.DELIVERED, OrderStatus.CANCELLED);

    private final OrderService orders = new OrderService();
    private final ReviewService reviews = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String status = req.getParameter("status");
        if (status == null || !STATUSES.contains(status)) {
            status = "";
        }
        req.setAttribute("status", status);
        try {
            int userId = Web.member(req).getUserId();
            List<OrderHistory> all = orders.history(userId);
            List<OrderHistory> shown = new ArrayList<>();
            for (OrderHistory entry : all) {
                if (status.isEmpty() || status.equals(entry.getOrder().getStatus())) {
                    shown.add(entry);
                }
            }
            List<Tab> tabs = new ArrayList<>();
            tabs.add(new Tab("All", "", all.size(), status.isEmpty()));
            for (String name : STATUSES) {
                int count = 0;
                for (OrderHistory entry : all) {
                    if (name.equals(entry.getOrder().getStatus())) {
                        count++;
                    }
                }
                tabs.add(new Tab(name, name, count, name.equals(status)));
            }
            Set<Integer> reviewed = new HashSet<>();
            for (ReviewLine review : reviews.writtenBy(userId)) {
                reviewed.add(review.getBookId());
            }
            req.setAttribute("history", shown);
            req.setAttribute("orderCount", all.size());
            req.setAttribute("tabs", tabs);
            req.setAttribute("reviewedBooks", reviewed);
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("history", List.of());
            req.setAttribute("orderCount", 0);
        }
        Web.show(req, resp, "orders.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User member = Web.member(req);
        String action = req.getParameter("action");
        if ("cancel".equals(action)) {
            try {
                orders.cancel(member.getUserId(), Web.positive(req.getParameter("orderId")));
                Web.flash(req, "notice", "Order cancelled and the payment refunded.");
            } catch (ServiceException e) {
                Web.flash(req, "error", e.getMessage());
            }
            Web.redirect(req, resp, Web.back(req, "/orders"));
            return;
        }
        if (!"place".equals(action)) {
            Web.flash(req, "error", "That order action is not available.");
            Web.redirect(req, resp, "/orders");
            return;
        }
        String method = req.getParameter("paymentMethod");
        String arrivalDate = req.getParameter("arrivalDate");
        try {
            LocalDate arrival = LocalDate.parse(arrivalDate == null ? "" : arrivalDate);
            int orderId = orders.placeOrder(member.getUserId(), method, arrival);
            Web.flash(req, "notice", "Order " + orderId + " placed.");
            Web.flash(req, "placedOrderId", orderId);
            Web.redirect(req, resp, "/orders");
        } catch (DateTimeParseException e) {
            backToCheckout(req, resp, "Enter an arrival date.", method, null);
        } catch (ServiceException e) {
            backToCheckout(req, resp, e.getMessage(), method, arrivalDate);
        }
    }

    /** The checkout page shows the message beside the button and keeps what was chosen. */
    private static void backToCheckout(HttpServletRequest req, HttpServletResponse resp, String message,
                                       String method, String arrivalDate) throws IOException {
        Web.flash(req, "checkoutError", message);
        if (method != null) {
            Web.flash(req, "paymentMethod", method);
        }
        if (arrivalDate != null) {
            Web.flash(req, "arrivalDate", arrivalDate);
        }
        Web.redirect(req, resp, "/checkout");
    }
}
