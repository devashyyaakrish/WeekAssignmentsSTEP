import java.util.*;
import java.util.concurrent.*;

/* =========================
   Problem 6: Rate Limiter
   ========================= */
class TokenBucket {
    int tokens;
    int maxTokens;
    long lastRefill;
    int refillRate;

    TokenBucket(int maxTokens, int refillRate) {
        this.tokens = maxTokens;
        this.maxTokens = maxTokens;
        this.refillRate = refillRate;
        this.lastRefill = System.currentTimeMillis();
    }

    synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();
        int refill = (int)((now - lastRefill) / 1000) * refillRate;
        if (refill > 0) {
            tokens = Math.min(maxTokens, tokens + refill);
            lastRefill = now;
        }
        if (tokens > 0) {
            tokens--;
            return true;
        }
        return false;
    }
}

class RateLimiter {
    HashMap<String, TokenBucket> clients = new HashMap<>();

    boolean checkRateLimit(String clientId) {
        clients.putIfAbsent(clientId, new TokenBucket(5, 1));
        return clients.get(clientId).allowRequest();
    }
}

/* =========================
   Problem 7: Autocomplete
   ========================= */
class AutocompleteSystem {
    HashMap<String, Integer> frequency = new HashMap<>();

    void addQuery(String query) {
        frequency.put(query, frequency.getOrDefault(query, 0) + 1);
    }

    List<String> search(String prefix) {
        PriorityQueue<Map.Entry<String,Integer>> pq =
                new PriorityQueue<>((a,b)->b.getValue()-a.getValue());

        for (var e : frequency.entrySet()) {
            if (e.getKey().startsWith(prefix))
                pq.add(e);
        }

        List<String> res = new ArrayList<>();
        for(int i=0;i<10 && !pq.isEmpty();i++)
            res.add(pq.poll().getKey());
        return res;
    }
}

/* =========================
   Problem 8: Parking Lot
   ========================= */
class ParkingLot {
    String[] spots;
    int size;

    ParkingLot(int size) {
        this.size = size;
        spots = new String[size];
    }

    int hash(String plate) {
        return Math.abs(plate.hashCode()) % size;
    }

    int parkVehicle(String plate) {
        int index = hash(plate);
        int probes = 0;

        while (spots[index] != null) {
            index = (index + 1) % size;
            probes++;
        }

        spots[index] = plate;
        System.out.println(plate + " parked at spot " + index + " (" + probes + " probes)");
        return index;
    }

    void exitVehicle(String plate) {
        for(int i=0;i<size;i++){
            if(plate.equals(spots[i])){
                spots[i] = null;
                System.out.println(plate + " exited from spot " + i);
                return;
            }
        }
    }
}

/* =========================
   Problem 9: Two Sum Fraud Detection
   ========================= */
class Transaction {
    int id;
    int amount;

    Transaction(int id,int amount){
        this.id=id;
        this.amount=amount;
    }
}

class FraudDetector {

    List<int[]> twoSum(List<Transaction> tx,int target){
        HashMap<Integer,Transaction> map = new HashMap<>();
        List<int[]> res = new ArrayList<>();

        for(Transaction t:tx){
            int comp = target - t.amount;
            if(map.containsKey(comp)){
                res.add(new int[]{map.get(comp).id,t.id});
            }
            map.put(t.amount,t);
        }
        return res;
    }
}

/* =========================
   Problem 10: Multi-Level Cache
   ========================= */
class LRUCache<K,V> extends LinkedHashMap<K,V>{
    int capacity;

    LRUCache(int capacity){
        super(capacity,0.75f,true);
        this.capacity=capacity;
    }

    protected boolean removeEldestEntry(Map.Entry<K,V> e){
        return size()>capacity;
    }
}

class MultiLevelCache {
    LRUCache<String,String> L1 = new LRUCache<>(3);
    HashMap<String,String> L2 = new HashMap<>();

    String getVideo(String id){
        if(L1.containsKey(id)){
            return "L1 HIT → "+L1.get(id);
        }

        if(L2.containsKey(id)){
            String data = L2.get(id);
            L1.put(id,data);
            return "L2 HIT → promoted to L1";
        }

        String dbData = "VideoData("+id+")";
        L2.put(id,dbData);
        return "L3 DB HIT → stored in L2";
    }
}

/* =========================
   MAIN DEMO
   ========================= */
public class AdvancedSystemsDemo {

    public static void main(String[] args) {

        System.out.println("=== Problem 6: Rate Limiter ===");
        RateLimiter limiter = new RateLimiter();
        for(int i=0;i<7;i++)
            System.out.println("Request "+i+" allowed? "+limiter.checkRateLimit("client1"));

        System.out.println("\n=== Problem 7: Autocomplete ===");
        AutocompleteSystem auto = new AutocompleteSystem();
        auto.addQuery("java tutorial");
        auto.addQuery("javascript");
        auto.addQuery("java download");
        auto.addQuery("java tutorial");
        System.out.println(auto.search("jav"));

        System.out.println("\n=== Problem 8: Parking Lot ===");
        ParkingLot lot = new ParkingLot(10);
        lot.parkVehicle("ABC123");
        lot.parkVehicle("XYZ999");
        lot.exitVehicle("ABC123");

        System.out.println("\n=== Problem 9: Two Sum Fraud ===");
        List<Transaction> tx = List.of(
                new Transaction(1,500),
                new Transaction(2,300),
                new Transaction(3,200)
        );

        FraudDetector fd = new FraudDetector();
        for(int[] pair: fd.twoSum(tx,500))
            System.out.println("Fraud pair: "+pair[0]+" & "+pair[1]);

        System.out.println("\n=== Problem 10: Multi-Level Cache ===");
        MultiLevelCache cache = new MultiLevelCache();
        System.out.println(cache.getVideo("video123"));
        System.out.println(cache.getVideo("video123"));
    }
}