package com.babylon.web;

import com.babylon.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/** Guests can read the shelf and book pages. Everything else needs a login. */
@WebFilter("/*")
public class LoginFilter implements Filter {

    private static final Set<String> OPEN = Set.of("/login", "/register", "/logout", "/health");

    /** Open to guests for GET only. */
    private static final Set<String> BROWSE = Set.of("/catalog", "/book");

    @Override
    public void doFilter(jakarta.servlet.ServletRequest request, jakarta.servlet.ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();
        if (path.isEmpty() || "/".equals(path) || "/index.jsp".equals(path)) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }
        boolean reading = "GET".equals(req.getMethod()) || "HEAD".equals(req.getMethod());
        if (Web.member(req) != null || OPEN.contains(path) || (reading && BROWSE.contains(path))
                || path.startsWith("/css/") || path.startsWith("/js/")) {
            chain.doFilter(request, response);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/login?next="
                + URLEncoder.encode(wanted(req, reading), StandardCharsets.UTF_8));
    }

    /** The page to return to after login. */
    private static String wanted(HttpServletRequest req, boolean reading) {
        if (!reading) {
            return Web.back(req, "/catalog");
        }
        String query = req.getQueryString();
        return req.getServletPath() + (query == null || query.isEmpty() ? "" : "?" + query);
    }
}
