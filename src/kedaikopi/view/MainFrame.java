package kedaikopi.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import kedaikopi.model.Pengguna;
import kedaikopi.util.SessionManager;

/**
 * Menu utama aplikasi dengan pembatasan hak akses berdasarkan role ADMIN / KASIR.
 */
public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final BahanPanel bahanPanel;
    private final PembelianBahanPanel pembelianPanel;
    private final MenuPanel menuPanel;
    private final ResepPanel resepPanel;
    private final PenjualanPanel penjualanPanel;
    private final StokOpnamePanel stokOpnamePanel;
    private final RiwayatPenjualanPanel riwayatPanel;
    private final LaporanPanel laporanPanel;

    public MainFrame() {
        Pengguna user = SessionManager.getCurrentUser();
        boolean isAdmin = SessionManager.isAdmin();

        setTitle("Kasir dan Stok Kedai Kopi (SK-03) - "
            + (user != null ? user.getNamaLengkap() + " [" + user.getRole() + "]" : ""));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 700);
        setLocationRelativeTo(null);

        bahanPanel = new BahanPanel(isAdmin);
        pembelianPanel = new PembelianBahanPanel();
        menuPanel = new MenuPanel(isAdmin);
        resepPanel = new ResepPanel();
        penjualanPanel = new PenjualanPanel();
        stokOpnamePanel = new StokOpnamePanel();
        riwayatPanel = new RiwayatPenjualanPanel();
        laporanPanel = new LaporanPanel();

        JPanel root = new JPanel(new BorderLayout());

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel lblBrand = new JLabel("Aplikasi Kasir & Manajemen Stok Kedai Kopi");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel lblUser = new JLabel(user != null
            ? "Login: " + user.getNamaLengkap() + " (" + user.getRole() + ")"
            : "Belum login", SwingConstants.RIGHT);
        header.add(lblBrand, BorderLayout.WEST);
        header.add(lblUser, BorderLayout.EAST);

        // Navigation bar
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        nav.setBorder(BorderFactory.createEtchedBorder());

        JButton btnPenjualan = new JButton("Penjualan Kasir");
        JButton btnMenu = new JButton("Menu");
        JButton btnBahan = new JButton("Stok Bahan");
        JButton btnRiwayat = new JButton("Riwayat Transaksi");
        JButton btnPembelian = new JButton("Pembelian Bahan");
        JButton btnResep = new JButton("Resep Menu");
        JButton btnOpname = new JButton("Stok Opname");
        JButton btnLaporan = new JButton("Laporan");
        JButton btnLogout = new JButton("Logout");

        nav.add(btnPenjualan);
        nav.add(btnMenu);
        nav.add(btnBahan);
        nav.add(btnRiwayat);
        if (isAdmin) {
            nav.add(btnPembelian);
            nav.add(btnResep);
            nav.add(btnOpname);
            nav.add(btnLaporan);
        }
        nav.add(btnLogout);

        JPanel top = new JPanel(new BorderLayout());
        top.add(header, BorderLayout.NORTH);
        top.add(nav, BorderLayout.SOUTH);

        contentPanel.add(penjualanPanel, "PENJUALAN");
        contentPanel.add(menuPanel, "MENU");
        contentPanel.add(bahanPanel, "BAHAN");
        contentPanel.add(riwayatPanel, "RIWAYAT");
        contentPanel.add(pembelianPanel, "PEMBELIAN");
        contentPanel.add(resepPanel, "RESEP");
        contentPanel.add(stokOpnamePanel, "OPNAME");
        contentPanel.add(laporanPanel, "LAPORAN");

        btnPenjualan.addActionListener(e -> {
            penjualanPanel.refreshMenuList();
            cardLayout.show(contentPanel, "PENJUALAN");
        });
        btnMenu.addActionListener(e -> {
            menuPanel.loadData();
            cardLayout.show(contentPanel, "MENU");
        });
        btnBahan.addActionListener(e -> {
            bahanPanel.loadData();
            cardLayout.show(contentPanel, "BAHAN");
        });
        btnRiwayat.addActionListener(e -> {
            riwayatPanel.loadData();
            cardLayout.show(contentPanel, "RIWAYAT");
        });
        btnPembelian.addActionListener(e -> {
            pembelianPanel.refreshBahanAndHistory();
            cardLayout.show(contentPanel, "PEMBELIAN");
        });
        btnResep.addActionListener(e -> {
            resepPanel.refreshMasterCombos();
            cardLayout.show(contentPanel, "RESEP");
        });
        btnOpname.addActionListener(e -> {
            stokOpnamePanel.refreshBahanAndHistory();
            cardLayout.show(contentPanel, "OPNAME");
        });
        btnLaporan.addActionListener(e -> cardLayout.show(contentPanel, "LAPORAN"));
        btnLogout.addActionListener(e -> {
            SessionManager.clear();
            new LoginFrame().setVisible(true);
            dispose();
        });

        root.add(top, BorderLayout.NORTH);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        if (isAdmin) {
            bahanPanel.loadData();
            cardLayout.show(contentPanel, "BAHAN");
        } else {
            penjualanPanel.refreshMenuList();
            cardLayout.show(contentPanel, "PENJUALAN");
        }
    }
}
