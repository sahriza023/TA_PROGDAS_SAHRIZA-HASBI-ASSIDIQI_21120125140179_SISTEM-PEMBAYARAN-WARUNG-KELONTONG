import java.util.*;

public class Cart {
    // simple map: product code -> quantity
    private Map<String, Integer> items = new LinkedHashMap<>();
    // stack untuk undo: setiap entry "code:qty" yang ditambahkan/removed
    private Stack<String> actionStack = new Stack<>();
    private Inventory inventory;

    public Cart(Inventory inv) {
        this.inventory = inv;
    }

    // menambahkan item ke cart, return true jika berhasil
    public boolean addToCart(String code, int qty) {
        Product p = inventory.findByCode(code);
        if (p == null) return false;
        if (p.getStock() < qty) return false; // tidak cukup stok
        items.put(code, items.getOrDefault(code, 0) + qty);
        actionStack.push("ADD|" + code + "|" + qty);
        return true;
    }

    // hapus item (mengurangi qty). Simpel: remove entire code jika qty >= ada
    public boolean removeFromCart(String code, int qty) {
        if (!items.containsKey(code)) return false;
        int current = items.get(code);
        int removed = Math.min(qty, current);
        if (removed <= 0) return false;
        if (removed == current) items.remove(code);
        else items.put(code, current - removed);
        actionStack.push("REM|" + code + "|" + removed);
        return true;
    }

    // undo terakhir (kembalikan operasi ke keadaan sebelum action)
    public boolean undo() {
        if (actionStack.isEmpty()) return false;
        String last = actionStack.pop();
        String[] parts = last.split("\\|");
        String type = parts[0];
        String code = parts[1];
        int qty = Integer.parseInt(parts[2]);
        if (type.equals("ADD")) {
            // remove added qty from cart
            int cur = items.getOrDefault(code, 0);
            int remain = cur - qty;
            if (remain <= 0) items.remove(code); else items.put(code, remain);
        } else if (type.equals("REM")) {
            // add back removed qty
            items.put(code, items.getOrDefault(code, 0) + qty);
        }
        return true;
    }

    public Map<String, Integer> getItems() {
        return new LinkedHashMap<>(items);
    }

    // hitung total harga berdasarkan produk di inventory
    public double calculateTotal() {
        double total = 0.0;
        for (Map.Entry<String, Integer> e : items.entrySet()) {
            Product p = inventory.findByCode(e.getKey());
            if (p != null) total += p.getPrice() * e.getValue();
        }
        return total;
    }

    // checkout: kurangi stock pada inventory dan kosongkan cart, mengembalikan Transaction
    public Transaction checkout() {
        // verifikasi stok sekali lagi
        for (Map.Entry<String, Integer> e : items.entrySet()) {
            Product p = inventory.findByCode(e.getKey());
            if (p == null || p.getStock() < e.getValue()) {
                return null; // gagal checkout karena stok berubah
            }
        }
        // kurangi stok
        for (Map.Entry<String, Integer> e : items.entrySet()) {
            inventory.reduceStock(e.getKey(), e.getValue());
        }
        Transaction t = new Transaction(items, calculateTotal());
        items.clear();
        actionStack.clear();
        return t;
    }

    public void clear() {
        items.clear();
        actionStack.clear();
 }
}
