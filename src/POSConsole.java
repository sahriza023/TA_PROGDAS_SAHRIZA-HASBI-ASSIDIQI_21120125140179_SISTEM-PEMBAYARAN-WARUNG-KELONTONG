import java.util.Map;
import java.util.Scanner;

public class POSConsole {
    public static void main(String[] args) {
        Inventory inv = new Inventory(50);
        // isi contoh produk (menggunakan array via Inventory)
        inv = new Inventory(50);
        inv.addProduct(new Product("P001", "Beras 5kg", 60000, 10));
        inv.addProduct(new Product("P002", "Gula 1kg", 15000, 20));
        inv.addProduct(new Product("P003", "Minyak Goreng 2L", 28000, 15));
        inv.addProduct(new Product("P004", "Minyak Goreng 1L Botolan", 28000, 15));
        inv.addProduct(new Product("P005", "Minyak Goreng Cup 500 Ml", 28000, 15));
        inv.addProduct(new Product("P006", "Indomie Goreng", 3500, 50));
        inv.addProduct(new Product("P007", "Indomie Rebus", 3500, 50));
        inv.addProduct(new Product("P008", "Spageti", 12000, 50));
        inv.addProduct(new Product("P009", "Telur", 3500, 100));
        inv.addProduct(new Product("P010", "Garam 1KG", 4500, 30));
        inv.addProduct(new Product("P011", "Susu Sachet", 4000, 40));
        inv.addProduct(new Product("P012", "Botol Kemasan Air Mineral", 3000, 40));
        inv.addProduct(new Product("P013", "Gas LPG 3 KG" , 20000, 15));
        inv.addProduct(new Product("P014", "Kecap Sachet 550 ML ", 24000, 40));
        inv.addProduct(new Product("P015", "Kecap Botol 135 Ml", 12000, 30));
        inv.addProduct(new Product("P016", "Caos Sambal", 14000, 50));
        inv.addProduct(new Product("P017", "Caos Spageti BBQ", 18000, 50));

        Cart cart = new Cart(inv);
        TransactionQueue tq = new TransactionQueue();
        Scanner sc = new Scanner(System.in);

        boolean running = true;
        while (running) {
            System.out.println("\n=== WARUNG KELONTONG - MENU ===");
            System.out.println("1. Tampilkan produk");
            System.out.println("2. Tambah ke keranjang");
            System.out.println("3. Hapus dari keranjang");
            System.out.println("4. Lihat keranjang");
            System.out.println("5. Undo (action terakhir)");
            System.out.println("6. Checkout");
            System.out.println("7. Proses antrian transaksi (dequeue)");
            System.out.println("8. Lihat antrian transaksi");
            System.out.println("9. Keluar");
            System.out.print("Pilih: ");
            int pilih = Integer.parseInt(sc.nextLine());

            switch (pilih) {
                case 1:
                    System.out.println("Daftar produk:");
                    for (Product p : inv.listProducts()) System.out.println(p);
                    break;
                case 2:
                    System.out.print("Kode produk: "); String kode = sc.nextLine();
                    System.out.print("Jumlah: "); int qty = Integer.parseInt(sc.nextLine());
                    if (cart.addToCart(kode, qty)) System.out.println("Berhasil ditambahkan ke keranjang.");
                    else System.out.println("Gagal menambahkan (cek kode/stok).");
                    break;
                case 3:
                    System.out.print("Kode produk: "); kode = sc.nextLine();
                    System.out.print("Jumlah yang dihapus: "); int rm = Integer.parseInt(sc.nextLine());
                    if (cart.removeFromCart(kode, rm)) System.out.println("Berhasil dihapus dari keranjang.");
                    else System.out.println("Gagal menghapus (mungkin tidak ada di keranjang).");
                    break;
                case 4:
                    System.out.println("Isi keranjang:");
                    for (Map.Entry<String, Integer> e : cart.getItems().entrySet()) {
                        Product p = inv.findByCode(e.getKey());
                        System.out.println(p.getName() + " x" + e.getValue() + " = Rp " + (p.getPrice()*e.getValue()));
                    }
                    System.out.println("Total: Rp " + cart.calculateTotal());
                    break;
                case 5:
                    if (cart.undo()) System.out.println("Undo berhasil.");
                    else System.out.println("Tidak ada aksi untuk di-undo.");
                    break;
                case 6:
                    Transaction t = cart.checkout();
                    if (t == null) System.out.println("Checkout gagal (stok berubah).");
                    else {
                        tq.enqueue(t);
                        System.out.println("Checkout berhasil. Transaksi dimasukkan ke antrian: " + t);
                    }
                    break;
                case 7:
                    Transaction proc = tq.dequeue();
                    if (proc == null) System.out.println("Tidak ada transaksi dalam antrian.");
                    else System.out.println("Memproses transaksi: " + proc);
                    break;
                case 8:
                    System.out.println("Antrian transaksi:");
                    for (Transaction tr : tq.listAll()) System.out.println(tr);
                    break;
                case 9:
                    running = false;
                    System.out.println("Keluar. Terima kasih.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }

        sc.close();
 }
}
