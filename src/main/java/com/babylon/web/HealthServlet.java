package com.babylon.web;

import com.babylon.db.Db;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * GET /health - proves all three tiers are wired up:
 * JSP (presentation) -> this servlet (application) -> MySQL via JDBC (data).
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("jdbcUrl", Db.url());

        try (Connection conn = Db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT VERSION(), DATABASE(), CURRENT_USER()")) {

            if (rs.next()) {
                req.setAttribute("mysqlVersion", rs.getString(1));
                req.setAttribute("database", rs.getString(2));
                req.setAttribute("dbUser", rs.getString(3));
            }

            List<String> tables = new ArrayList<>();
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet t = meta.getTables(conn.getCatalog(), null, "%", new String[] {"TABLE"})) {
                while (t.next()) {
                    tables.add(t.getString("TABLE_NAME"));
                }
            }
            req.setAttribute("tables", tables);
            req.setAttribute("ok", true);

        } catch (SQLException e) {
            req.setAttribute("ok", false);
            req.setAttribute("error", e.getMessage());
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }

        req.getRequestDispatcher("/WEB-INF/views/health.jsp").forward(req, resp);
    }
}
