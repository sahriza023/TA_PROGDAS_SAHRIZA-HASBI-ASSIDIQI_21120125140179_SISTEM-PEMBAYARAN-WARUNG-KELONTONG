public class Inventory {
    private Product[] products;
    private int count = 0;
    private final int capacity;

    public Inventory(int capacity) {
        this.capacity = capacity;
        products = new Product[capacity];
    }

    public boolean addProduct(Product p) {
        if (count >= capacity) return false;
        products[count++] = p;
        return true;
    }

    // cari produk berdasarkan kode
    public Product findByCode(String code) {
        for (int i = 0; i < count; i++) {
            if (products[i].getCode().equalsIgnoreCase(code)) return products[i];
        }
        return null;
    }

    public Product[] listProducts() {
        Product[] list = new Product[count];
        for (int i = 0; i < count; i++) list[i] = products[i];
        return list;
    }

    // decrement stock, kembalikan true jika berhasil
    public boolean reduceStock(String code, int qty) {
        Product p = findByCode(code);
        if (p == null) return false;
        if (p.getStock() < qty) return false;
        p.setStock(p.getStock() - qty);
        return true;
    }

    public void restock(String code, int qty) {
        Product p = findByCode(code);
        if (p != null) p.setStock(p.getStock() + qty);
 }
}
