package Week1and2;

import java.util.concurrent.*;

class Distribute {

    class TokenBucket {
        int maxTokens;
        double refillRate;
        double tokens;
        long lastRefillTime;

        TokenBucket(int maxTokens, double refillRate) {
            this.maxTokens = maxTokens;
            this.refillRate = refillRate;
            this.tokens = maxTokens;
            this.lastRefillTime = System.currentTimeMillis();
        }

        synchronized boolean allowRequest() {
            refill();
            if (tokens >= 1) {
                tokens -= 1;
                return true;
            }
            return false;
        }

        synchronized int remaining() {
            refill();
            return (int) tokens;
        }

        synchronized long retryAfter() {
            refill();
            if (tokens >= 1) return 0;
            return (long) ((1 - tokens) / refillRate);
        }

        private void refill() {
            long now = System.currentTimeMillis();
            double seconds = (now - lastRefillTime) / 1000.0;
            double refill = seconds * refillRate;
            tokens = Math.min(maxTokens, tokens + refill);
            lastRefillTime = now;
        }
    }

    private ConcurrentHashMap<String, TokenBucket> clients = new ConcurrentHashMap<>();
    private int limit = 1000;
    private double refillRate = 1000.0 / 3600.0;

    public String checkRateLimit(String clientId) {
        TokenBucket bucket = clients.computeIfAbsent(clientId,
                k -> new TokenBucket(limit, refillRate));

        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.remaining() + " requests remaining)";
        } else {
            return "Denied (0 requests remaining, retry after " + bucket.retryAfter() + "s)";
        }
    }

    public String getRateLimitStatus(String clientId) {
        TokenBucket bucket = clients.get(clientId);
        if (bucket == null) return "No usage";

        int used = limit - bucket.remaining();
        long reset = System.currentTimeMillis() / 1000 + (long) bucket.retryAfter();

        return "{used: " + used + ", limit: " + limit + ", reset: " + reset + "}";
    }

    public static void main(String[] args) {
        DistributedRateLimiter limiter = new DistributedRateLimiter();

        System.out.println(limiter.checkRateLimit("abc123"));
        System.out.println(limiter.checkRateLimit("abc123"));
        System.out.println(limiter.getRateLimitStatus("abc123"));
    }
}
