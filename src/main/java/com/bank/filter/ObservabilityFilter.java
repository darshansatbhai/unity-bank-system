package com.bank.filter;

import com.bank.util.Constants;
import com.bank.util.RequestMetrics;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

/**
 * ObservabilityFilter.java
 * Practices #29, #30, #34:
 * - Generates/propagates X-Request-Id correlation header
 * - Emits structured JSON request log (NO passwords, PINs, or tokens)
 * - Records rolling endpoint p50/p95/p99 latency in RequestMetrics
 */
public class ObservabilityFilter implements Filter {

    @Override
    public void doFilter(ServletRequest sr, ServletResponse sp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) sr;
        HttpServletResponse res = (HttpServletResponse) sp;

        String reqId = req.getHeader("X-Request-Id");
        if (reqId == null || reqId.trim().isEmpty() || reqId.length() > 64) {
            reqId = UUID.randomUUID().toString().substring(0, 12);
        }
        req.setAttribute("requestId", reqId);
        res.setHeader("X-Request-Id", reqId);

        long startNs = System.nanoTime();
        try {
            chain.doFilter(sr, sp);
        } finally {
            long latencyMs = (System.nanoTime() - startNs) / 1_000_000L;
            String path = req.getServletPath();
            int status = res.getStatus();
            RequestMetrics.record(path, status, latencyMs);

            if (!path.startsWith("/css/") && !path.startsWith("/js/") && !"/upi-qr".equals(path)) {
                HttpSession session = req.getSession(false);
                String role = "anon";
                if (session != null) {
                    if (session.getAttribute(Constants.SESSION_ADMIN) != null) {
                        role = "staff";
                    } else if (session.getAttribute(Constants.SESSION_USER) != null) {
                        role = "customer";
                    }
                }
                String json = "{\"ts\":\"" + Instant.now()
                        + "\",\"reqId\":\"" + reqId
                        + "\",\"method\":\"" + req.getMethod()
                        + "\",\"path\":\"" + safe(path)
                        + "\",\"status\":" + status
                        + ",\"latencyMs\":" + latencyMs
                        + ",\"role\":\"" + role + "\"}";
                req.getServletContext().log(json);
            }
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("\\", "").replace("\"", "");
    }
}
