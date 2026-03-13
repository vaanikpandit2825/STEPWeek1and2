package Week1and2;

import java.util.*;
import java.util.concurrent.*;

class RealTimeAnalytics {

    private ConcurrentHashMap<String, Integer> pageViews = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Set<String>> uniqueVisitors = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Integer> trafficSources = new ConcurrentHashMap<>();

    public void processEvent(String url, String userId, String source) {
        pageViews.merge(url, 1, Integer::sum);

        uniqueVisitors.computeIfAbsent(url, k -> ConcurrentHashMap.newKeySet()).add(userId);

        trafficSources.merge(source, 1, Integer::sum);
    }

    public void getDashboard() {
        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());

        pq.addAll(pageViews.entrySet());

        System.out.println("Top Pages:");
        int rank = 1;

        while (!pq.isEmpty() && rank <= 10) {
            Map.Entry<String, Integer> e = pq.poll();
            String page = e.getKey();
            int views = e.getValue();
            int unique = uniqueVisitors.getOrDefault(page, Collections.emptySet()).size();

            System.out.println(rank + ". " + page + " - " + views + " views (" + unique + " unique)");
            rank++;
        }

        int total = trafficSources.values().stream().mapToInt(i -> i).sum();

        System.out.println("\nTraffic Sources:");
        for (Map.Entry<String, Integer> e : trafficSources.entrySet()) {
            double percent = (e.getValue() * 100.0) / total;
            System.out.println(e.getKey() + ": " + percent + "%");
        }
    }

    public static void main(String[] args) {
        RealTimeAnalytics analytics = new RealTimeAnalytics();

        analytics.processEvent("/article/breaking-news", "user_123", "google");
        analytics.processEvent("/article/breaking-news", "user_456", "facebook");
        analytics.processEvent("/sports/championship", "user_789", "direct");

        analytics.getDashboard();
    }
}
