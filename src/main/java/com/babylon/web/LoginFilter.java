package com.babylon.web;

import com.babylon.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/** Sends guests to the login page. Login, register, health, CSS, and scripts stay public. */
@WebFilter("/*")
public class LoginFilter implements Filter {

    private static final Set<String> OPEN = Set.of("/login", "/register", "/health");

    @Override
    public void doFilter(jakarta.servlet.ServletRequest request, jakarta.servlet.ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();
        User member = Web.member(req);
        if (member != null && (path.isEmpty() || "/".equals(path) || "/index.jsp".equals(path))) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }
        if (member != null || OPEN.contains(path) || path.startsWith("/css/") || path.startsWith("/js/")) {
            chain.doFilter(request, response);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
