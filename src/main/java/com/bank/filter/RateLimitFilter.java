package com.bank.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RateLimitFilter.java
 * Production Practice #20: Sliding-window rate limiter on sensitive auth & payment routes.
 * Returns HTTP 429 Too Many Requests with Retry-After header when exceeded.
 */
public class RateLimitFilter implements Filter {

    private static final long WINDOW_MS = 60_000L;

    private static final class Bucket {
        long windowStart;
        int count;
    }

    private final ConcurrentHashMap<String, Bucket> buckets =
            new ConcurrentHashMap<String, Bucket>();

    @Override
    public void doFilter(ServletRequest sr, ServletResponse sp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) sr;
        HttpServletResponse res = (HttpServletResponse) sp;

        String path = req.getServletPath();
        String method = req.getMethod();
        int limit = resolveLimit(path, method);

        if (limit > 0) {
            String key = req.getRemoteAddr() + "|" + path;
            long now = System.currentTimeMillis();
            Bucket b = buckets.computeIfAbsent(key, k -> {
                Bucket nb = new Bucket();
                nb.windowStart = now;
                nb.count = 0;
                return nb;
            });
            boolean blocked;
            long retrySec;
            synchronized (b) {
                if (now - b.windowStart >= WINDOW_MS) {
                    b.windowStart = now;
                    b.count = 0;
                }
                b.count++;
                blocked = b.count > limit;
                retrySec = Math.max(1L, (WINDOW_MS - (now - b.windowStart)) / 1000L);
            }
            if (blocked) {
                res.setStatus(429);
                res.setHeader("Retry-After", String.valueOf(retrySec));
                res.setContentType("application/json; charset=UTF-8");
                res.getWriter().write("{\"error\":\"Too many requests. Please wait "
                        + retrySec + " seconds and try again.\"}");
                return;
            }
        }
        chain.doFilter(sr, sp);
    }

    private int resolveLimit(String path, String method) {
        if ("POST".equalsIgnoreCase(method)) {
            if ("/login".equals(path) || "/admin/login".equals(path)
                    || "/forgot-password".equals(path) || "/reset-password".equals(path)) {
                return 25; // per minute per IP
            }
            if ("/upi".equals(path) || "/transfer".equals(path)
                    || "/withdraw".equals(path) || "/deposit".equals(path)) {
                return 30;
            }
        }
        if ("/api/upi/lookup".equals(path)) {
            return 60;
        }
        return 0;
    }
}
