package com.monkmarket.api_gateway.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class UploadLinkRateLimitFilter extends OncePerRequestFilter {
    private static final int LIMIT = 30;
    private static final long WINDOW_SECONDS = 3600;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    private record Window(long startEpochSecond, AtomicInteger count) { }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equalsIgnoreCase(request.getMethod()) || !"/api/v1/uploads/links".equals(request.getRequestURI());
    }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        long now = Instant.now().getEpochSecond();
        String client = request.getRemoteAddr();
        Window window = windows.compute(client, (key, old) -> old == null || now - old.startEpochSecond() >= WINDOW_SECONDS ? new Window(now, new AtomicInteger()) : old);
        if (window.count().incrementAndGet() > LIMIT) {
            response.setStatus(429); response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"status\":429,\"message\":\"Upload link rate limit exceeded\"}");
            return;
        }
        chain.doFilter(request, response);
    }





}
