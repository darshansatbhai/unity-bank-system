package com.bank.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

/**
 * RequestMetrics.java
 * Lightweight thread-safe rolling latency & operational telemetry store
 * for p50/p95/p99 endpoint monitoring (Production Practice #34).
 */
public final class RequestMetrics {

    private static final int MAX_SAMPLES_PER_PATH = 200;
    private static final long START_TIME_MS = System.currentTimeMillis();

    private static final AtomicLong TOTAL_REQUESTS = new AtomicLong();
    private static final AtomicLong ERROR_5XX = new AtomicLong();
    private static final AtomicLong RATE_LIMITED_429 = new AtomicLong();

    private static final ConcurrentHashMap<String, ConcurrentLinkedDeque<Long>> SAMPLES =
            new ConcurrentHashMap<String, ConcurrentLinkedDeque<Long>>();

    private RequestMetrics() {
    }

    public static void record(String path, int status, long latencyMs) {
        if (path == null || path.startsWith("/css/") || path.startsWith("/js/")) {
            return;
        }
        TOTAL_REQUESTS.incrementAndGet();
        if (status >= 500) {
            ERROR_5XX.incrementAndGet();
        } else if (status == 429) {
            RATE_LIMITED_429.incrementAndGet();
        }
        ConcurrentLinkedDeque<Long> q = SAMPLES.computeIfAbsent(
                path, k -> new ConcurrentLinkedDeque<Long>());
        q.addLast(latencyMs);
        while (q.size() > MAX_SAMPLES_PER_PATH) {
            q.pollFirst();
        }
    }

    public static long getTotalRequests() {
        return TOTAL_REQUESTS.get();
    }

    public static long getError5xx() {
        return ERROR_5XX.get();
    }

    public static long getRateLimited429() {
        return RATE_LIMITED_429.get();
    }

    public static long getUptimeSeconds() {
        return (System.currentTimeMillis() - START_TIME_MS) / 1000L;
    }

    public static List<Map<String, Object>> getEndpointStats() {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        for (Map.Entry<String, ConcurrentLinkedDeque<Long>> entry : SAMPLES.entrySet()) {
            List<Long> vals = new ArrayList<Long>(entry.getValue());
            if (vals.isEmpty()) {
                continue;
            }
            Collections.sort(vals);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("path", entry.getKey());
            m.put("count", vals.size());
            m.put("p50", percentile(vals, 0.50));
            m.put("p95", percentile(vals, 0.95));
            m.put("p99", percentile(vals, 0.99));
            m.put("max", vals.get(vals.size() - 1));
            rows.add(m);
        }
        rows.sort((a, b) -> Long.compare((Long) b.get("p95"), (Long) a.get("p95")));
        return rows;
    }

    private static long percentile(List<Long> sorted, double p) {
        int idx = (int) Math.ceil(p * sorted.size()) - 1;
        idx = Math.max(0, Math.min(sorted.size() - 1, idx));
        return sorted.get(idx);
    }
}
