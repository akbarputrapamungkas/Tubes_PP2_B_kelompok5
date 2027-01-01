package kedaikopi.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import kedaikopi.dao.MenuDAO;
import kedaikopi.dao.PenjualanDAO;
import kedaikopi.dao.impl.MenuDAOImpl;
import kedaikopi.dao.impl.PenjualanDAOImpl;
import kedaikopi.model.DetailPenjualan;
import kedaikopi.model.Diskon;
import kedaikopi.model.Menu;
import kedaikopi.model.Penjualan;
import kedaikopi.util.FormatUtil;
import kedaikopi.util.SessionManager;
import kedaikopi.util.ValidationUtil;

/**
 * Panel Proses Bisnis 3: Transaksi Penjualan Kasir.
 * Menerapkan polimorfisme List<Menu> dan pemanggilan interface Diskon saat menghitung total.
 */
public class PenjualanPanel extends JPanel {
    private final MenuDAO menuDAO = new MenuDAOImpl();
    private final PenjualanDAO penjualanDAO = new PenjualanDAOImpl();

    private final JComboBox<Menu> cmbMenu = new JComboBox<>();
    private final JTextField txtQty = new JTextField("1", 6);
    private final JTextField txtUangBayar = new JTextField(12);
    private final JButton btnSimpan = new JButton("Simpan Transaksi");

    // Koleksi polimorfik menyimpan objek Minuman maupun Makanan sebagai tipe umum Menu
    private final List<Menu> keranjangMenu = new ArrayList<>();
    private final List<Integer> keranjangQty = new ArrayList<>();

    private final DefaultTableModel cartModel = new DefaultTableModel(
        new Object[] {"Kode", "Nama Menu", "Kategori", "Harga", "Qty", "Diskon Item", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable cartTable = new JTable(cartModel);

    private final JLabel lblTotalKotor = new JLabel("Total Kotor: Rp 0");
    private final JLabel lblTotalDiskon = new JLabel("Total Diskon: Rp 0");
    private final JLabel lblTotalBayar = new JLabel("Total Bayar: Rp 0");

    private double currentTotalKotor = 0;
    private double currentTotalDiskon = 0;
    private double currentTotalBayar = 0;

    public PenjualanPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setBorder(BorderFactory.createTitledBorder("Tambah Pesanan ke Keranjang"));
        top.add(new JLabel("Menu:"));
        top.add(cmbMenu);
        top.add(new JLabel("Qty:"));
        top.add(txtQty);
        JButton btnTambahItem = new JButton("Tambah ke Keranjang");
        JButton btnHapusItem = new JButton("Hapus Item");
        JButton btnKosongkan = new JButton("Kosongkan");
        top.add(btnTambahItem);
        top.add(btnHapusItem);
        top.add(btnKosongkan);

        btnTambahItem.addActionListener(e -> tambahKeKeranjang());
        btnHapusItem.addActionListener(e -> hapusItemKeranjang());
        btnKosongkan.addActionListener(e -> kosongkanKeranjang());

        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setBorder(BorderFactory.createTitledBorder("Pembayaran Tunai"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 10, 4, 10);
        gbc.anchor = GridBagConstraints.WEST;

        lblTotalBayar.setFont(new Font("SansSerif", Font.BOLD, 15));

        gbc.gridx = 0; gbc.gridy = 0; bottom.add(lblTotalKotor, gbc);
        gbc.gridx = 1; bottom.add(lblTotalDiskon, gbc);
        gbc.gridx = 2; bottom.add(lblTotalBayar, gbc);

        gbc.gridx = 0; gbc.gridy = 1; bottom.add(new JLabel("Nominal Bayar Tunai (Rp):"), gbc);
        gbc.gridx = 1; bottom.add(txtUangBayar, gbc);
        gbc.gridx = 2; bottom.add(btnSimpan, gbc);

        btnSimpan.addActionListener(e -> simpanTransaksi());

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refreshMenuList() {
        new SwingWorker<List<Menu>, Void>() {
            @Override
            protected List<Menu> doInBackground() throws Exception {
                return menuDAO.findAll();
            }

            @Override
            protected void done() {
                try {
                    List<Menu> list = get();
                    cmbMenu.removeAllItems();
                    for (Menu m : list) {
                        if (m.isTersedia()) {
                            cmbMenu.addItem(m);
                        }
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(PenjualanPanel.this,
                        "Gagal memuat daftar menu: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void tambahKeKeranjang() {
        Menu menu = (Menu) cmbMenu.getSelectedItem();
        if (menu == null) {
            ValidationUtil.showError(this, "Pilih menu terlebih dahulu.");
            return;
        }
        int qty;
        try {
            qty = ValidationUtil.parsePositiveInt(txtQty.getText(), "Qty");
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }

        // Gabungkan jika menu sudah ada di keranjang
        boolean found = false;
        for (int i = 0; i < keranjangMenu.size(); i++) {
            if (keranjangMenu.get(i).getIdMenu() == menu.getIdMenu()) {
                keranjangQty.set(i, keranjangQty.get(i) + qty);
                found = true;
                break;
            }
        }
        if (!found) {
            keranjangMenu.add(menu);
            keranjangQty.add(qty);
        }
        txtQty.setText("1");
        hitungUlangKeranjangPolimorfik();
    }

    private void hapusItemKeranjang() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            ValidationUtil.showError(this, "Pilih item keranjang yang akan dihapus.");
            return;
        }
        keranjangMenu.remove(row);
        keranjangQty.remove(row);
        hitungUlangKeranjangPolimorfik();
    }

    private void kosongkanKeranjang() {
        keranjangMenu.clear();
        keranjangQty.clear();
        txtUangBayar.setText("");
        hitungUlangKeranjangPolimorfik();
    }

    private void hitungUlangKeranjangPolimorfik() {
        cartModel.setRowCount(0);
        currentTotalKotor = 0;
        currentTotalDiskon = 0;
        currentTotalBayar = 0;

        for (int i = 0; i < keranjangMenu.size(); i++) {
            Menu menu = keranjangMenu.get(i);
            int qty = keranjangQty.get(i);

            double kotor = menu.getHarga() * qty;
            // Polimorfisme melalui interface Diskon dan subclass Minuman / Makanan
            double diskonItem = (menu instanceof Diskon) ? ((Diskon) menu).hitungDiskon(kotor) : 0.0;
            double subtotal = menu.hitungHargaAkhir() * qty;

            currentTotalKotor += kotor;
            currentTotalDiskon += diskonItem;
            currentTotalBayar += subtotal;

            cartModel.addRow(new Object[] {
                menu.getKodeMenu(),
                menu.getNamaMenu(),
                menu.getInfoKategori(),
                FormatUtil.rupiah(menu.getHarga()),
                qty,
                FormatUtil.rupiah(diskonItem),
                FormatUtil.rupiah(subtotal)
            });
        }

        lblTotalKotor.setText("Total Kotor: " + FormatUtil.rupiah(currentTotalKotor));
        lblTotalDiskon.setText("Total Diskon: " + FormatUtil.rupiah(currentTotalDiskon));
        lblTotalBayar.setText("Total Bayar: " + FormatUtil.rupiah(currentTotalBayar));
    }

    private void simpanTransaksi() {
        if (keranjangMenu.isEmpty()) {
            ValidationUtil.showError(this, "Keranjang masih kosong. Tambahkan minimal satu menu.");
            return;
        }
        final double uangBayar;
        try {
            uangBayar = ValidationUtil.parseNonNegativeDouble(txtUangBayar.getText(), "Nominal bayar tunai");
            if (uangBayar < currentTotalBayar) {
                throw new IllegalArgumentException("Nominal bayar tunai kurang dari total bayar ("
                    + FormatUtil.rupiah(currentTotalBayar) + ").");
            }
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }

        final Penjualan penjualan = new Penjualan();
        penjualan.setTanggal(LocalDateTime.now());
        penjualan.setTotalKotor(currentTotalKotor);
        penjualan.setTotalDiskon(currentTotalDiskon);
        penjualan.setTotalBayar(currentTotalBayar);
        penjualan.setIdPengguna(SessionManager.getCurrentUser().getIdPengguna());

        List<DetailPenjualan> details = new ArrayList<>();
        for (int i = 0; i < keranjangMenu.size(); i++) {
            Menu menu = keranjangMenu.get(i);
            int qty = keranjangQty.get(i);
            double kotor = menu.getHarga() * qty;
            double diskonItem = (menu instanceof Diskon) ? ((Diskon) menu).hitungDiskon(kotor) : 0.0;
            double subtotal = menu.hitungHargaAkhir() * qty;

            DetailPenjualan d = new DetailPenjualan();
            d.setIdMenu(menu.getIdMenu());
            d.setQty(qty);
            d.setHargaSatuan(menu.getHarga());
            d.setDiskonItem(diskonItem);
            d.setSubtotal(subtotal);
            d.setMenuObj(menu);
            details.add(d);
        }
        penjualan.setDetails(details);

        btnSimpan.setEnabled(false);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                String noNota = penjualanDAO.generateNoNota();
                penjualan.setNoNota(noNota);
                penjualanDAO.simpanTransaksi(penjualan);
                return noNota;
            }

            @Override
            protected void done() {
                btnSimpan.setEnabled(true);
                try {
                    String noNota = get();
                    double kembalian = uangBayar - currentTotalBayar;
                    ValidationUtil.showInfo(PenjualanPanel.this,
                        "Transaksi berhasil disimpan!\nNo. Nota: " + noNota
                        + "\nTotal Bayar: " + FormatUtil.rupiah(currentTotalBayar)
                        + "\nTunai: " + FormatUtil.rupiah(uangBayar)
                        + "\nKembalian: " + FormatUtil.rupiah(kembalian)
                        + "\nStok bahan baku otomatis dikurangi sesuai resep.");
                    kosongkanKeranjang();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(PenjualanPanel.this, getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private String getCauseMsg(ExecutionException ex) {
        return ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
    }
}
