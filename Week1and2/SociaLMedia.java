package Week1and2;
import java.util.*;
import java.util.concurrent.*;

class SocialMedia {

    private Set<String> usernames = ConcurrentHashMap.newKeySet();
    private ConcurrentHashMap<String, Integer> attempts = new ConcurrentHashMap<>();

    public SocialMedia(List<String> existing) {
        usernames.addAll(existing);
    }

    public boolean checkAvailability(String username) {
        attempts.merge(username, 1, Integer::sum);
        return !usernames.contains(username);
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        int i = 1;

        while (suggestions.size() < 3) {
            String s1 = username + i;
            String s2 = username + "_" + i;
            String s3 = username.replace("_", ".") + i;

            if (!usernames.contains(s1) && suggestions.size() < 3) suggestions.add(s1);
            if (!usernames.contains(s2) && suggestions.size() < 3) suggestions.add(s2);
            if (!usernames.contains(s3) && suggestions.size() < 3) suggestions.add(s3);

            i++;
        }

        return suggestions;
    }

    public String getMostAttempted() {
        String res = null;
        int max = 0;

        for (Map.Entry<String, Integer> e : attempts.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                res = e.getKey();
            }
        }

        return res;
    }

    public void register(String username) {
        usernames.add(username);
    }

    public static void main(String[] args) {
        List<String> existing = Arrays.asList("john_doe", "admin", "user123");
        SocialMedia checker = new SocialMedia(existing);

        System.out.println(checker.checkAvailability("john_doe"));
        System.out.println(checker.checkAvailability("jane_smith"));
        System.out.println(checker.suggestAlternatives("john_doe"));
        System.out.println(checker.getMostAttempted());
    }
}