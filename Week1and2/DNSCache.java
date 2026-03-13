package Week1and2;

import java.util.*;

class DNSCache {

    class DNSEntry {
        String ip;
        long expiry;

        DNSEntry(String ip, long ttl) {
            this.ip = ip;
            this.expiry = System.currentTimeMillis() + ttl * 1000;
        }

        boolean expired() {
            return System.currentTimeMillis() > expiry;
        }
    }

    private final int capacity;
    private long hits = 0;
    private long misses = 0;

    private LinkedHashMap<String, DNSEntry> cache;

    public DNSCache(int capacity) {
        this.capacity = capacity;
        this.cache = new LinkedHashMap<>(capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> e) {
                return size() > DNSCache.this.capacity;
            }
        };
    }

    public synchronized String resolve(String domain) {
        long start = System.nanoTime();
        DNSEntry entry = cache.get(domain);

        if (entry != null && !entry.expired()) {
            hits++;
            return entry.ip;
        }

        misses++;
        String ip = queryUpstream(domain);
        cache.put(domain, new DNSEntry(ip, 300));
        return ip;
    }

    private String queryUpstream(String domain) {
        return "172.217.14." + new Random().nextInt(255);
    }

    public String getCacheStats() {
        long total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0) / total;
        return "Hit Rate: " + hitRate + "%";
    }

    public static void main(String[] args) {
        DNSCache dns = new DNSCache(100);

        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.getCacheStats());
    }
}