package com.babylon.web;

import com.babylon.model.User;
import com.babylon.service.CartService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

/** GET/POST /cart. Adding a book from the detail page lands here. */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private final CartService carts = new CartService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        showCart(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User member = Web.member(req);
        String action = req.getParameter("action");
        try {
            if ("add".equals(action)) {
                carts.add(member.getUserId(), Web.positive(req.getParameter("bookId")),
                        Web.positive(req.getParameter("quantity")));
                Web.flash(req, "notice", "Added to your cart.");
            } else if ("update".equals(action)) {
                carts.updateQuantity(member.getUserId(), Web.positive(req.getParameter("cartItemId")),
                        Web.positive(req.getParameter("quantity")));
                Web.flash(req, "notice", "Cart updated.");
            } else if ("remove".equals(action)) {
                carts.remove(member.getUserId(), Web.positive(req.getParameter("cartItemId")));
                Web.flash(req, "notice", "Removed from your cart.");
            } else {
                Web.flash(req, "error", "That cart action is not available.");
            }
        } catch (ServiceException e) {
            Web.flash(req, "error", e.getMessage());
        }
        Web.redirect(req, resp, "/cart");
    }

    private void showCart(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("lines", carts.list(Web.member(req).getUserId()));
            req.setAttribute("defaultArrival", LocalDate.now().plusDays(7).toString());
            Web.show(req, resp, "cart.jsp");
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            Web.show(req, resp, "cart.jsp");
        }
    }
}
