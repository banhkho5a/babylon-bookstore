package com.babylon.web;

import com.babylon.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/** Session member and page helpers shared by the storefront servlets. */
public final class Web {

    static final String MEMBER = "member";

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

    static void flash(HttpServletRequest req, String key, String message) {
        req.getSession(true).setAttribute(key, message);
    }

    static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    static void show(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        takeFlash(req);
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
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

    private static void takeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        move(session, req, "notice");
        move(session, req, "error");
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
