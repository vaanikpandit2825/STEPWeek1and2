package Week1and2;

import java.util.*;
class PlagiarismDetector {

    private Map<String, Set<String>> index = new HashMap<>();
    private Map<String, List<String>> documents = new HashMap<>();
    private int n = 5;

    public void addDocument(String docId, String text) {
        List<String> grams = generateNGrams(text);
        documents.put(docId, grams);

        for (String g : grams) {
            index.computeIfAbsent(g, k -> new HashSet<>()).add(docId);
        }
    }

    private List<String> generateNGrams(String text) {
        String[] words = text.toLowerCase().split("\\s+");
        List<String> grams = new ArrayList<>();

        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words[i + j]).append(" ");
            }
            grams.add(sb.toString().trim());
        }
        return grams;
    }

    public void analyzeDocument(String docId, String text) {
        List<String> grams = generateNGrams(text);
        Map<String, Integer> matches = new HashMap<>();

        for (String g : grams) {
            Set<String> docs = index.get(g);
            if (docs != null) {
                for (String d : docs) {
                    matches.merge(d, 1, Integer::sum);
                }
            }
        }

        System.out.println("Extracted " + grams.size() + " n-grams");

        for (Map.Entry<String, Integer> e : matches.entrySet()) {
            int match = e.getValue();
            double similarity = (match * 100.0) / grams.size();
            System.out.println("Found " + match + " matching n-grams with \"" + e.getKey() + "\"");
            System.out.println("Similarity: " + similarity + "%");
        }
    }

    public static void main(String[] args) {
        PlagiarismDetector detector = new PlagiarismDetector();

        detector.addDocument("essay_089.txt", "data structures and algorithms are important for computer science students");
        detector.addDocument("essay_092.txt", "data structures and algorithms are important for computer science students to learn concepts");

        detector.analyzeDocument("essay_123.txt", "data structures and algorithms are important for computer science students");
    }
}

