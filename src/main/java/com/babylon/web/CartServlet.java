package com.babylon.web;

import com.babylon.model.CartItem;
import com.babylon.model.User;
import com.babylon.service.CartService;
import com.babylon.service.ServiceException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * The cart is a panel on every page, so GET /cart opens it over the shelf and each
 * POST goes back to the page the member was on.
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private final CartService carts = new CartService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Web.flash(req, "openCart", Boolean.TRUE);
        Web.redirect(req, resp, "/catalog");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User member = Web.member(req);
        String action = req.getParameter("action");
        try {
            if ("add".equals(action)) {
                carts.add(member.getUserId(), Web.positive(req.getParameter("bookId")),
                        Web.positive(req.getParameter("quantity")));
                Web.flash(req, "notice", "Added to your cart.");
                Web.flash(req, "toastAction", "cart");
            } else if ("restore".equals(action)) {
                carts.add(member.getUserId(), Web.positive(req.getParameter("bookId")),
                        Web.positive(req.getParameter("quantity")));
            } else if ("update".equals(action)) {
                int cartItemId = Web.positive(req.getParameter("cartItemId"));
                String quantity = req.getParameter("quantity");
                if (quantity != null && "0".equals(quantity.trim())) {
                    remove(req, member, cartItemId);
                } else {
                    carts.updateQuantity(member.getUserId(), cartItemId, Web.positive(quantity));
                }
            } else if ("remove".equals(action)) {
                remove(req, member, Web.positive(req.getParameter("cartItemId")));
            } else {
                Web.flash(req, "error", "That cart action is not available.");
            }
        } catch (ServiceException e) {
            Web.flash(req, "error", e.getMessage());
        }
        if ("cart".equals(req.getParameter("panel"))) {
            Web.flash(req, "openCart", Boolean.TRUE);
        }
        Web.redirect(req, resp, Web.back(req, "/catalog"));
    }

    /** Deletes the line and leaves what it held in the session, for the Undo button. */
    private void remove(HttpServletRequest req, User member, int cartItemId) throws ServiceException {
        CartItem removed = carts.remove(member.getUserId(), cartItemId);
        Web.flash(req, "notice", "Removed from your cart.");
        Web.flash(req, "toastAction", "undo");
        Web.flash(req, "undoBookId", removed.getBookId());
        Web.flash(req, "undoQuantity", removed.getQuantity());
    }
}
