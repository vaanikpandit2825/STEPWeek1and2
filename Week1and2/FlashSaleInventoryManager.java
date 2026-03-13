package Week1and2;

import java.util.*;
import java.util.concurrent.*;

class FlashSaleInventoryManager {

    private ConcurrentHashMap<String, AtomicInteger> stock = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Queue<Integer>> waitingList = new ConcurrentHashMap<>();

    public FlashSaleInventoryManager(Map<String, Integer> products) {
        for (Map.Entry<String, Integer> e : products.entrySet()) {
            stock.put(e.getKey(), new AtomicInteger(e.getValue()));
            waitingList.put(e.getKey(), new ConcurrentLinkedQueue<>());
        }
    }

    public int checkStock(String productId) {
        AtomicInteger s = stock.get(productId);
        return s == null ? 0 : s.get();
    }

    public String purchaseItem(String productId, int userId) {
        AtomicInteger s = stock.get(productId);
        if (s == null) return "Product not found";

        while (true) {
            int current = s.get();
            if (current <= 0) {
                Queue<Integer> queue = waitingList.get(productId);
                queue.add(userId);
                return "Added to waiting list, position #" + queue.size();
            }
            if (s.compareAndSet(current, current - 1)) {
                return "Success, " + (current - 1) + " units remaining";
            }
        }
    }

    public static void main(String[] args) {
        Map<String, Integer> products = new HashMap<>();
        products.put("IPHONE15_256GB", 100);

        FlashSaleInventoryManager manager = new FlashSaleInventoryManager(products);

        System.out.println("Stock: " + manager.checkStock("IPHONE15_256GB"));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));
    }
}