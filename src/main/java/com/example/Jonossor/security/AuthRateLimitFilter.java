package com.example.Jonossor.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// Simple per-IP limit for login/register: 10 requests per minute.
// In-memory only, so it resets on restart and does not share across instances.
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {
    static final int MAX_PER_MINUTE = 10;

    private record Window(long minute, AtomicInteger count) { }

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !"POST".equals(request.getMethod())
                || !("/api/auth/login".equals(path) || "/api/auth/register".equals(path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long minute = System.currentTimeMillis() / 60_000;
        Window window = windows.compute(request.getRemoteAddr(), (ip, current) ->
                current == null || current.minute() != minute
                        ? new Window(minute, new AtomicInteger(0))
                        : current);
        if (window.count().incrementAndGet() > MAX_PER_MINUTE) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            String body = "{\"timestamp\":\"" + Instant.now() + "\",\"status\":429,"
                    + "\"error\":\"Too Many Requests\","
                    + "\"message\":\"Too many attempts. Wait a minute and try again.\","
                    + "\"path\":\"" + request.getRequestURI() + "\",\"fieldErrors\":null}";
            response.getWriter().write(body);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
