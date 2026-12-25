package com.bank.servlet;

import com.bank.dao.UpiDAO;
import com.bank.model.User;
import com.bank.util.DBConnection;
import com.bank.util.RequestMetrics;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;

/**
 * UpiApiServlet.java
 * Lightweight JSON APIs:
 * - GET /api/upi/lookup?pa=priya@unity   (debounced recipient verification, customer auth required)
 * - GET /health                          (public liveness + DB health probe for Ops / LB)
 */
@WebServlet(urlPatterns = {"/api/upi/lookup", "/health"})
public class UpiApiServlet extends HttpServlet {

    private final UpiDAO upiDAO = new UpiDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setContentType("application/json; charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");

        String path = req.getServletPath();
        if ("/health".equals(path)) {
            boolean dbOk = false;
            long dbMs = -1;
            long t0 = System.nanoTime();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("SELECT 1");
                 ResultSet rs = ps.executeQuery()) {
                dbOk = rs.next();
                dbMs = (System.nanoTime() - t0) / 1_000_000L;
            } catch (Exception ignore) {
                dbOk = false;
            }
            res.setStatus(dbOk ? 200 : 503);
            res.getWriter().write("{\"status\":\"" + (dbOk ? "UP" : "DOWN")
                    + "\",\"db\":\"" + (dbOk ? "OK" : "ERROR")
                    + "\",\"dbLatencyMs\":" + dbMs
                    + ",\"bootstrap\":\"" + com.bank.util.DatabaseBootstrapListener.STATUS.replace("\"", "'") + "\""
                    + ",\"uptimeSec\":" + RequestMetrics.getUptimeSeconds()
                    + ",\"requests\":" + RequestMetrics.getTotalRequests()
                    + ",\"errors5xx\":" + RequestMetrics.getError5xx()
                    + ",\"rateLimited429\":" + RequestMetrics.getRateLimited429()
                    + "}");
            return;
        }

        // /api/upi/lookup requires logged-in customer
        User user = (req.getSession(false) != null)
                ? (User) req.getSession(false).getAttribute(com.bank.util.Constants.SESSION_USER)
                : null;
        if (user == null) {
            res.setStatus(401);
            res.getWriter().write("{\"error\":\"Unauthorized\"}");
            return;
        }
        String pa = req.getParameter("pa");
        if (pa == null || pa.trim().length() < 3) {
            res.getWriter().write("{\"found\":false}");
            return;
        }
        try {
            Map<String, Object> hit = upiDAO.lookupVpa(pa.trim());
            if (hit == null) {
                res.getWriter().write("{\"found\":false}");
                return;
            }
            res.getWriter().write("{\"found\":true,\"upiId\":\"" + esc(hit.get("upiId"))
                    + "\",\"name\":\"" + esc(hit.get("displayName"))
                    + "\",\"kind\":\"" + esc(hit.get("kind")) + "\"}");
        } catch (Exception e) {
            res.setStatus(500);
            res.getWriter().write("{\"found\":false,\"error\":\"lookup_failed\"}");
        }
    }

    private String esc(Object o) {
        if (o == null) {
            return "";
        }
        return String.valueOf(o).replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
