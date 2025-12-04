import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class POSGui extends JFrame {
    private Inventory inv;
    private Cart cart;
    private TransactionQueue tq;

    private DefaultListModel<String> productListModel = new DefaultListModel<>();
    private JList<String> productList = new JList<>(productListModel);
    private DefaultListModel<String> cartListModel = new DefaultListModel<>();
    private JList<String> cartList = new JList<>(cartListModel);
    private JLabel totalLabel = new JLabel("Total: Rp 0,00");

    private DecimalFormat df = new DecimalFormat("###,###.00");

    public POSGui() {
        inv = new Inventory(50);

        // Daftar Produk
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
        inv.addProduct(new Product("P013", "Gas LPG 3 KG", 20000, 15));
        inv.addProduct(new Product("P014", "Kecap Sachet 550 ML", 24000, 40));
        inv.addProduct(new Product("P015", "Kecap Botol 135 Ml", 12000, 30));
        inv.addProduct(new Product("P016", "Caos Sambal", 14000, 50));
        inv.addProduct(new Product("P017", "Caos Spageti BBQ", 18000, 50));

        cart = new Cart(inv);
        tq = new TransactionQueue();

        setTitle("POS Warung Kelontong - GUI");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Panel Produk
        JPanel left = new JPanel(new BorderLayout());
        left.add(new JLabel("Produk"), BorderLayout.NORTH);
        left.add(new JScrollPane(productList), BorderLayout.CENTER);
        JButton refreshBtn = new JButton("Refresh Produk");
        left.add(refreshBtn, BorderLayout.SOUTH);

        // Panel Keranjang
        JPanel right = new JPanel(new BorderLayout());
        right.add(new JLabel("Keranjang"), BorderLayout.NORTH);
        right.add(new JScrollPane(cartList), BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(1, 2));
        center.add(left);
        center.add(right);

        // Control Panel
        JPanel controls = new JPanel();

        JTextField codeField = new JTextField(5);
        JTextField priceField = new JTextField(7);
        priceField.setEditable(false);
        JTextField qtyField = new JTextField(4);

        JButton addBtn = new JButton("Tambah");
        JButton removeBtn = new JButton("Hapus");
        JButton undoBtn = new JButton("Undo");
        JButton checkoutBtn = new JButton("Checkout");

        controls.add(new JLabel("Kode:"));
        controls.add(codeField);
        controls.add(new JLabel("Harga:"));
        controls.add(priceField);
        controls.add(new JLabel("Qty:"));
        controls.add(qtyField);
        controls.add(addBtn);
        controls.add(removeBtn);
        controls.add(undoBtn);
        controls.add(checkoutBtn);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(controls, BorderLayout.CENTER);
        bottom.add(totalLabel, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Listener menampilkan harga otomatis
        codeField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                Product p = inv.findByCode(codeField.getText().trim());
                if (p != null) {
                    priceField.setText("Rp " + df.format(p.getPrice()));
                } else {
                    priceField.setText("");
                }
            }
        });

        refreshBtn.addActionListener(e -> refreshProductList());

        // ============= TOMBOL TAMBAH (DENGAN VALIDASI STOK) =============
        addBtn.addActionListener(e -> {
            String code = codeField.getText().trim();

            int q = qtyField.getText().trim().isEmpty()
                    ? 1
                    : parseIntSafe(qtyField.getText(), 1);

            Product p = inv.findByCode(code);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Kode tidak ditemukan!");
                return;
            }

            int stok = p.getStock();
            int qtyCart = cart.getItems().getOrDefault(code, 0);

            // ❗CEK TOTAL QTY DALAM KERANJANG + YANG DITAMBAHKAN
            if (qtyCart + q > stok) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menambah!\n" +
                                "Total qty (" + (qtyCart + q) + ") melebihi stok (" + stok + ")");
                return;
            }

            // Jika tidak melebihi stok → tambahkan
            if (cart.addToCart(code, q)) {
                refreshCartList();
                refreshProductList();
                qtyField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambah (stok habis atau kode salah).");
            }
        });

        // Tombol Hapus
        removeBtn.addActionListener(e -> {
            String code = codeField.getText().trim();
            int q = parseIntSafe(qtyField.getText(), 1);

            if (cart.removeFromCart(code, q)) {
                refreshCartList();
                refreshProductList();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus dari keranjang.");
            }
        });

        // Undo
        undoBtn.addActionListener(e -> {
            if (cart.undo()) {
                refreshCartList();
                refreshProductList();
            } else {
                JOptionPane.showMessageDialog(this, "Tidak ada aksi untuk di-undo.");
            }
        });

        // Checkout
        checkoutBtn.addActionListener(e -> {
            Transaction t = cart.checkout();
            if (t == null) {
                JOptionPane.showMessageDialog(this, "Checkout gagal (stok berubah).");
            } else {
                tq.enqueue(t);
                JOptionPane.showMessageDialog(this,
                        "Checkout berhasil.\nTransaksi #" + t.getId() +
                                " telah masuk antrian.\n\nTerimakasih Telah Berbelanja!"
                );
                refreshProductList();
                refreshCartList();
            }
        });

        refreshProductList();
        refreshCartList();

        setVisible(true);
    }

    private int parseIntSafe(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    private void refreshProductList() {
        productListModel.clear();
        for (Product p : inv.listProducts()) {
            productListModel.addElement(
                    p.getCode() + " - " + p.getName() +
                            " (Rp " + df.format(p.getPrice()) + ") Stok=" + p.getStock()
            );
        }
    }

    private void refreshCartList() {
        cartListModel.clear();
        for (var e : cart.getItems().entrySet()) {
            Product p = inv.findByCode(e.getKey());
            double subtotal = p.getPrice() * e.getValue();

            cartListModel.addElement(
                    p.getName() + " x" + e.getValue() +
                            " = Rp " + df.format(subtotal)
            );
        }
        totalLabel.setText("Total: Rp " + df.format(cart.calculateTotal()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(POSGui::new);
    }
}
