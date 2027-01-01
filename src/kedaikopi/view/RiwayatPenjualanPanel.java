package kedaikopi.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import kedaikopi.dao.PenjualanDAO;
import kedaikopi.dao.impl.PenjualanDAOImpl;
import kedaikopi.model.Penjualan;
import kedaikopi.util.FormatUtil;
import kedaikopi.util.ValidationUtil;

/**
 * Panel riwayat dan filter transaksi penjualan berdasarkan tanggal & nomor nota (F5).
 */
public class RiwayatPenjualanPanel extends JPanel {
    private final PenjualanDAO penjualanDAO = new PenjualanDAOImpl();

    private final JTextField txtTglAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtTglAkhir = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField txtNoNota = new JTextField(16);

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[] {"ID", "No. Nota", "Tanggal", "Total Kotor", "Total Diskon", "Total Bayar", "Kasir"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public RiwayatPenjualanPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filter.setBorder(BorderFactory.createTitledBorder("Filter Riwayat Transaksi (PreparedStatement)"));
        filter.add(new JLabel("Dari (yyyy-MM-dd):"));
        filter.add(txtTglAwal);
        filter.add(new JLabel("Sampai:"));
        filter.add(txtTglAkhir);
        filter.add(new JLabel("No. Nota:"));
        filter.add(txtNoNota);
        JButton btnCari = new JButton("Filter");
        filter.add(btnCari);

        btnCari.addActionListener(e -> loadData());

        add(filter, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        final LocalDate awal;
        final LocalDate akhir;
        try {
            awal = ValidationUtil.parseDate(txtTglAwal.getText(), "Tanggal awal");
            akhir = ValidationUtil.parseDate(txtTglAkhir.getText(), "Tanggal akhir");
            if (akhir.isBefore(awal)) {
                throw new IllegalArgumentException("Tanggal akhir tidak boleh lebih kecil dari tanggal awal.");
            }
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }
        final String noNota = txtNoNota.getText().trim();

        new SwingWorker<List<Penjualan>, Void>() {
            @Override
            protected List<Penjualan> doInBackground() throws Exception {
                return penjualanDAO.searchByDateAndNota(awal, akhir, noNota);
            }

            @Override
            protected void done() {
                try {
                    List<Penjualan> list = get();
                    tableModel.setRowCount(0);
                    for (Penjualan p : list) {
                        tableModel.addRow(new Object[] {
                            p.getIdPenjualan(),
                            p.getNoNota(),
                            FormatUtil.tanggalWaktu(p.getTanggal()),
                            FormatUtil.rupiah(p.getTotalKotor()),
                            FormatUtil.rupiah(p.getTotalDiskon()),
                            FormatUtil.rupiah(p.getTotalBayar()),
                            p.getNamaPengguna()
                        });
                    }
                    if (list.isEmpty()) {
                        ValidationUtil.showInfo(RiwayatPenjualanPanel.this,
                            "Tidak ada transaksi penjualan pada rentang parameter tersebut.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(RiwayatPenjualanPanel.this,
                        "Gagal memuat riwayat transaksi: " + (ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage()));
                }
            }
        }.execute();
    }
}
