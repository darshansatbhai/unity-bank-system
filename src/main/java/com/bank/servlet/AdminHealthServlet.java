package com.bank.servlet;

import com.bank.model.Admin;
import com.bank.util.DBConnection;
import com.bank.util.RequestMetrics;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * AdminHealthServlet.java        URL: /admin/health
 * Live Observability & 35-Practice Production Readiness Console.
 */
@WebServlet("/admin/health")
public class AdminHealthServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        boolean dbOk = false;
        long dbLatencyMs = -1;
        long t0 = System.nanoTime();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1");
             ResultSet rs = ps.executeQuery()) {
            dbOk = rs.next();
            dbLatencyMs = (System.nanoTime() - t0) / 1_000_000L;
        } catch (Exception ignore) {
            dbOk = false;
        }
        request.setAttribute("dbOk", dbOk);
        request.setAttribute("dbLatencyMs", dbLatencyMs);
        request.setAttribute("uptimeSec", RequestMetrics.getUptimeSeconds());
        request.setAttribute("totalRequests", RequestMetrics.getTotalRequests());
        request.setAttribute("errors5xx", RequestMetrics.getError5xx());
        request.setAttribute("rateLimited429", RequestMetrics.getRateLimited429());
        request.setAttribute("endpoints", RequestMetrics.getEndpointStats());
        forward(request, response, "admin/health.jsp");
    }
}
