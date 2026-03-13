package Week1and2;


import java.util.*;

class FinancialTransactionAnalyzer {

    static class Transaction {
        int id;
        int amount;
        String merchant;
        String account;
        long time;

        Transaction(int id, int amount, String merchant, String account, long time) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.account = account;
            this.time = time;
        }
    }

    public List<int[]> findTwoSum(List<Transaction> txs, int target) {
        Map<Integer, Transaction> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : txs) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement).id, t.id});
            }
            map.put(t.amount, t);
        }
        return result;
    }

    public List<int[]> findTwoSumWithTimeWindow(List<Transaction> txs, int target, long windowMillis) {
        Map<Integer, List<Transaction>> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : txs) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                for (Transaction prev : map.get(complement)) {
                    if (Math.abs(t.time - prev.time) <= windowMillis) {
                        result.add(new int[]{prev.id, t.id});
                    }
                }
            }
            map.computeIfAbsent(t.amount, k -> new ArrayList<>()).add(t);
        }
        return result;
    }

    public List<List<Integer>> findKSum(List<Transaction> txs, int k, int target) {
        List<List<Integer>> result = new ArrayList<>();
        backtrack(txs, k, target, 0, new ArrayList<>(), result);
        return result;
    }

    private void backtrack(List<Transaction> txs, int k, int target, int start, List<Integer> path, List<List<Integer>> result) {
        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(path));
            return;
        }
        if (k == 0 || start >= txs.size()) return;

        for (int i = start; i < txs.size(); i++) {
            Transaction t = txs.get(i);
            path.add(t.id);
            backtrack(txs, k - 1, target - t.amount, i + 1, path, result);
            path.remove(path.size() - 1);
        }
    }

    public List<String> detectDuplicates(List<Transaction> txs) {
        Map<String, Set<String>> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : txs) {
            String key = t.amount + "_" + t.merchant;
            map.computeIfAbsent(key, k -> new HashSet<>()).add(t.account);
        }

        for (Map.Entry<String, Set<String>> e : map.entrySet()) {
            if (e.getValue().size() > 1) {
                result.add(e.getKey() + " accounts: " + e.getValue());
            }
        }
        return result;
    }

    public static void main(String[] args) {
        FinancialTransactionAnalyzer analyzer = new FinancialTransactionAnalyzer();

        List<Transaction> txs = Arrays.asList(
                new Transaction(1, 500, "StoreA", "acc1", 1000),
                new Transaction(2, 300, "StoreB", "acc2", 1100),
                new Transaction(3, 200, "StoreC", "acc3", 1200),
                new Transaction(4, 500, "StoreA", "acc2", 1300)
        );

        System.out.println(analyzer.findTwoSum(txs, 500));
        System.out.println(analyzer.findTwoSumWithTimeWindow(txs, 500, 3600000));
        System.out.println(analyzer.findKSum(txs, 3, 1000));
        System.out.println(analyzer.detectDuplicates(txs));
    }
}