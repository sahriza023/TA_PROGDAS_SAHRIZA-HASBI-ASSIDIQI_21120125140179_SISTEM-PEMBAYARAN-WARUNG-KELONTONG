import java.util.*;

public class Transaction {
    private static int NEXT_ID = 1;
    private final int id;
    private final Map<String, Integer> items;
    private final double total;
    private final Date timestamp;

    public Transaction(Map<String, Integer> items, double total) {
        this.id = NEXT_ID++;
        this.items = new LinkedHashMap<>(items); // salinan
        this.total = total;
        this.timestamp = new Date();
    }

    public int getId() { return id; }
    public Map<String, Integer> getItems() { return new LinkedHashMap<>(items); }
    public double getTotal() { return total; }
    public Date getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("Transaksi #%d | total Rp %.0f | waktu %s", id, total, timestamp.toString());
 }
}