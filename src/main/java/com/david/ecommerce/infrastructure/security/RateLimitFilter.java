package com.david.ecommerce.infrastructure.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Pattern PAYMENT_PATH = Pattern.compile("^/orders/[^/]+/(payments|refund)$");

    private enum Category { GENERAL, AUTH, PAYMENTS }

    private final RateLimitProperties properties;
    private final SecurityErrorHandler errorWriter;
    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(10))
        .maximumSize(100_000)
        .build();

    public RateLimitFilter(RateLimitProperties properties, SecurityErrorHandler errorWriter) {
        this.properties = properties;
        this.errorWriter = errorWriter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !properties.enabled() || request.getRequestURI().startsWith("/actuator/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Category category = categoryOf(request);
        String key = category + ":" + clientKey(request, category);
        Bucket bucket = buckets.get(key, k -> newBucket(limitOf(category)));
        if (category == Category.AUTH) {
            log.info("RATE-LIMIT-DEBUG instance={} remoteAddr={} True-Client-IP={} X-Forwarded-For={} key={}",
                System.getenv("RENDER_INSTANCE_ID"), request.getRemoteAddr(), request.getHeader("True-Client-IP"),
                request.getHeader("X-Forwarded-For"), key);
        }

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            response.setHeader("X-RateLimit-Remaining", String.valueOf(probe.getRemainingTokens()));
            chain.doFilter(request, response);
            return;
        }

        long retryAfter = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()) + 1);
        response.setHeader("Retry-After", String.valueOf(retryAfter));
        errorWriter.write(response, HttpStatus.TOO_MANY_REQUESTS,
            "Too many requests, try again in " + retryAfter + " seconds", request);
    }

    private Category categoryOf(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/auth/")) {
            return Category.AUTH;
        }
        if ("POST".equals(request.getMethod()) && PAYMENT_PATH.matcher(path).matches()) {
            return Category.PAYMENTS;
        }
        return Category.GENERAL;
    }

    private String clientKey(HttpServletRequest request, Category category) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (category != Category.AUTH && auth != null && auth.getPrincipal() instanceof AuthenticatedUser user) {
            return "user:" + user.id();
        }
        return "ip:" + clientIp(request);
    }

    private String clientIp(HttpServletRequest request) {
        if (StringUtils.hasText(properties.clientIpHeader())) {
            String ip = request.getHeader(properties.clientIpHeader());
            if (StringUtils.hasText(ip)) {
                return ip.trim();
            }
        }
        return request.getRemoteAddr();
    }

    private int limitOf(Category category) {
        return switch (category) {
            case AUTH -> properties.authPerMinute();
            case PAYMENTS -> properties.paymentsPerMinute();
            case GENERAL -> properties.generalPerMinute();
        };
    }

    private Bucket newBucket(int perMinute) {
        return Bucket.builder()
            .addLimit(limit -> limit.capacity(perMinute).refillGreedy(perMinute, Duration.ofMinutes(1)))
            .build();
    }
}
