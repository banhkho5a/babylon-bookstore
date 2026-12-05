package com.babylon.web;

import com.babylon.model.CartLine;
import com.babylon.model.CatalogBook;
import com.babylon.model.User;
import com.babylon.service.CartService;
import com.babylon.service.CatalogService;
import com.babylon.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Session member and page helpers shared by the storefront servlets. */
public final class Web {

    static final String MEMBER = "member";

    /** Session values shown once on the next page. */
    private static final String[] FLASH = {
        "notice", "error", "openCart", "toastAction", "undoBookId", "undoQuantity", "placedOrderId",
        "reviewError", "draftRating", "draftText", "checkoutError", "arrivalDate", "paymentMethod"
    };

    private static final int WALL_SIZE = 12;

    private static final Format FORMAT = new Format();
    private static final CartService CARTS = new CartService();
    private static final CatalogService CATALOG = new CatalogService();

    private Web() {
    }

    static User member(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(MEMBER);
        return value instanceof User ? (User) value : null;
    }

    static void remember(HttpServletRequest req, User user) {
        req.getSession(true).setAttribute(MEMBER, user);
    }

    static void flash(HttpServletRequest req, String key, Object value) {
        req.getSession(true).setAttribute(key, value);
    }

    static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** The page a form asked to return to. Only paths inside this app are accepted. */
    static String back(HttpServletRequest req, String fallback) {
        return inside(req.getParameter("back"), fallback);
    }

    /** The page to open after login or registration. */
    static String next(HttpServletRequest req) {
        return inside(req.getParameter("next"), "/catalog");
    }

    private static String inside(String path, String fallback) {
        if (path == null || !path.startsWith("/") || path.startsWith("//") || path.contains("\\")) {
            return fallback;
        }
        for (int i = 0; i < path.length(); i++) {
            if (Character.isISOControl(path.charAt(i))) {
                return fallback;
            }
        }
        return path;
    }

    static void show(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        takeFlash(req);
        req.setAttribute("fmt", FORMAT);
        req.setAttribute("here", here(req));
        User member = member(req);
        if (member != null) {
            loadCart(req, member);
        }
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    /** Covers for the wall beside the login and register forms. */
    static void loadWall(HttpServletRequest req) {
        try {
            List<CatalogBook> books = CATALOG.listBooks();
            Set<String> genres = new HashSet<>();
            for (CatalogBook book : books) {
                genres.add(book.getGenre());
            }
            req.setAttribute("wall", books.subList(0, Math.min(WALL_SIZE, books.size())));
            req.setAttribute("titleCount", books.size());
            req.setAttribute("genreCount", genres.size());
        } catch (ServiceException e) {
            req.setAttribute("wall", List.of());
        }
    }

    static int positive(String raw) {
        if (raw == null) {
            return -1;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            return value > 0 ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String here(HttpServletRequest req) {
        String query = req.getQueryString();
        boolean get = "GET".equals(req.getMethod());
        return req.getServletPath() + (get && query != null && !query.isEmpty() ? "?" + query : "");
    }

    /** The cart panel is on every member page. */
    private static void loadCart(HttpServletRequest req, User member) {
        List<CartLine> lines;
        try {
            lines = CARTS.list(member.getUserId());
        } catch (ServiceException e) {
            lines = List.of();
        }
        int count = 0;
        BigDecimal total = BigDecimal.ZERO;
        Map<Integer, CartLine> byBook = new HashMap<>();
        for (CartLine line : lines) {
            count += line.getQuantity();
            total = total.add(line.getLineTotal());
            byBook.put(line.getBookId(), line);
        }
        req.setAttribute("cartLines", lines);
        req.setAttribute("cartCount", count);
        req.setAttribute("cartTotal", total);
        req.setAttribute("cartByBook", byBook);
    }

    private static void takeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        for (String key : FLASH) {
            move(session, req, key);
        }
    }

    private static void move(HttpSession session, HttpServletRequest req, String key) {
        Object value = session.getAttribute(key);
        if (value != null && req.getAttribute(key) == null) {
            req.setAttribute(key, value);
        }
        if (value != null) {
            session.removeAttribute(key);
        }
    }
}
