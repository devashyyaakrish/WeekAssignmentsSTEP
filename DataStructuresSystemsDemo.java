import java.util.*;
import java.util.concurrent.*;

/* =========================
   Problem 1: Username Checker
   ========================= */
class UsernameChecker {
    HashMap<String, Integer> users = new HashMap<>();
    HashMap<String, Integer> attempts = new HashMap<>();

    boolean checkAvailability(String username) {
        attempts.put(username, attempts.getOrDefault(username, 0) + 1);
        return !users.containsKey(username);
    }

    List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        for (int i = 1; i <= 3; i++)
            suggestions.add(username + i);
        suggestions.add(username.replace("_", "."));
        return suggestions;
    }

    String getMostAttempted() {
        return attempts.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("None");
    }
}

/* =========================
   Problem 2: Flash Sale Inventory
   ========================= */
class FlashSaleInventory {
    HashMap<String, Integer> stock = new HashMap<>();
    Queue<Integer> waitingList = new LinkedList<>();

    FlashSaleInventory(String productId, int qty) {
        stock.put(productId, qty);
    }

    synchronized String purchaseItem(String productId, int userId) {
        int available = stock.getOrDefault(productId, 0);
        if (available > 0) {
            stock.put(productId, available - 1);
            return "Success, remaining: " + (available - 1);
        } else {
            waitingList.add(userId);
            return "Added to waiting list position #" + waitingList.size();
        }
    }

    int checkStock(String productId) {
        return stock.getOrDefault(productId, 0);
    }
}

/* =========================
   Problem 3: DNS Cache with TTL
   ========================= */
class DNSEntry {
    String ip;
    long expiry;

    DNSEntry(String ip, long ttlSeconds) {
        this.ip = ip;
        this.expiry = System.currentTimeMillis() + ttlSeconds * 1000;
    }

    boolean expired() {
        return System.currentTimeMillis() > expiry;
    }
}

class DNSCache {
    HashMap<String, DNSEntry> cache = new HashMap<>();
    int hits = 0, misses = 0;

    String resolve(String domain) {
        if (cache.containsKey(domain) && !cache.get(domain).expired()) {
            hits++;
            return "Cache HIT → " + cache.get(domain).ip;
        }
        misses++;
        String ip = "192.168." + new Random().nextInt(255);
        cache.put(domain, new DNSEntry(ip, 5));
        return "Cache MISS → " + ip;
    }

    void stats() {
        int total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0 / total);
        System.out.println("Hit Rate: " + hitRate + "%");
    }
}

/* =========================
   Problem 4: Plagiarism Detection
   ========================= */
class PlagiarismDetector {
    HashMap<String, Set<String>> ngramIndex = new HashMap<>();

    List<String> getNGrams(String text, int n) {
        String[] words = text.split(" ");
        List<String> grams = new ArrayList<>();
        for (int i = 0; i <= words.length - n; i++) {
            grams.add(String.join(" ", Arrays.copyOfRange(words, i, i + n)));
        }
        return grams;
    }

    void addDocument(String docId, String text) {
        for (String gram : getNGrams(text, 3)) {
            ngramIndex.putIfAbsent(gram, new HashSet<>());
            ngramIndex.get(gram).add(docId);
        }
    }

    void analyze(String docId, String text) {
        int matches = 0;
        for (String gram : getNGrams(text, 3)) {
            if (ngramIndex.containsKey(gram))
                matches++;
        }
        System.out.println("Document " + docId + " matches: " + matches);
    }
}

/* =========================
   Problem 5: Real-Time Analytics
   ========================= */
class AnalyticsDashboard {
    HashMap<String, Integer> pageViews = new HashMap<>();
    HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();
    HashMap<String, Integer> sources = new HashMap<>();

    void processEvent(String url, String userId, String source) {
        pageViews.put(url, pageViews.getOrDefault(url, 0) + 1);

        uniqueVisitors.putIfAbsent(url, new HashSet<>());
        uniqueVisitors.get(url).add(userId);

        sources.put(source, sources.getOrDefault(source, 0) + 1);
    }

    void getDashboard() {
        System.out.println("Top Pages:");
        pageViews.entrySet()
                .stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(10)
                .forEach(e -> {
                    int unique = uniqueVisitors.get(e.getKey()).size();
                    System.out.println(e.getKey() + " - " + e.getValue() + " views (" + unique + " unique)");
                });

        System.out.println("\nTraffic Sources:");
        sources.forEach((k, v) -> System.out.println(k + ": " + v));
    }
}

/* =========================
   MAIN PROGRAM
   ========================= */
public class DataStructuresSystemsDemo {

    public static void main(String[] args) {

        System.out.println("=== Problem 1: Username Checker ===");
        UsernameChecker checker = new UsernameChecker();
        checker.users.put("john_doe", 1);
        System.out.println("john_doe available? " + checker.checkAvailability("john_doe"));
        System.out.println("Suggestions: " + checker.suggestAlternatives("john_doe"));

        System.out.println("\n=== Problem 2: Flash Sale ===");
        FlashSaleInventory sale = new FlashSaleInventory("IPHONE15", 2);
        System.out.println(sale.purchaseItem("IPHONE15", 101));
        System.out.println(sale.purchaseItem("IPHONE15", 102));
        System.out.println(sale.purchaseItem("IPHONE15", 103));

        System.out.println("\n=== Problem 3: DNS Cache ===");
        DNSCache dns = new DNSCache();
        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.resolve("google.com"));
        dns.stats();

        System.out.println("\n=== Problem 4: Plagiarism Detection ===");
        PlagiarismDetector detector = new PlagiarismDetector();
        detector.addDocument("doc1", "this is a sample essay for plagiarism detection");
        detector.analyze("doc2", "this is a sample essay");

        System.out.println("\n=== Problem 5: Analytics Dashboard ===");
        AnalyticsDashboard dashboard = new AnalyticsDashboard();
        dashboard.processEvent("/news", "user1", "google");
        dashboard.processEvent("/news", "user2", "facebook");
        dashboard.processEvent("/sports", "user1", "direct");
        dashboard.getDashboard();
    }
}