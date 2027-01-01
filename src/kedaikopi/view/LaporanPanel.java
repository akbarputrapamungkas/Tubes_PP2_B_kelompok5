package kedaikopi.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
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
import kedaikopi.dao.LaporanDAO;
import kedaikopi.dao.impl.LaporanDAOImpl;
import kedaikopi.report.LaporanPrintUtil;
import kedaikopi.util.FormatUtil;
import kedaikopi.util.ValidationUtil;

/**
 * Panel Laporan Berparameter (F6): Laporan Penjualan dan Laporan Pemakaian Bahan.
 * Dilengkapi pratinjau cetak dan cetak Swing.
 */
public class LaporanPanel extends JPanel {
    private final LaporanDAO laporanDAO = new LaporanDAOImpl();

    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {
        "Laporan Penjualan",
        "Laporan Pemakaian Bahan"
    });
    private final JTextField txtTglAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtTglAkhir = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> cmbKategori = new JComboBox<>(new String[] {"SEMUA", "MINUMAN", "MAKANAN"});

    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JLabel lblJudul = new JLabel("Laporan Berparameter");
    private final JLabel lblParam = new JLabel("Parameter: -");
    private final JLabel lblTotal = new JLabel("Total: -");

    private String lastJudul = "Laporan Penjualan";
    private String lastParam = "";
    private String lastTotal = "";

    public LaporanPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filter.setBorder(BorderFactory.createTitledBorder("Parameter Laporan (F6)"));
        filter.add(new JLabel("Jenis:"));
        filter.add(cmbJenis);
        filter.add(new JLabel("Dari:"));
        filter.add(txtTglAwal);
        filter.add(new JLabel("Sampai:"));
        filter.add(txtTglAkhir);
        filter.add(new JLabel("Kategori:"));
        filter.add(cmbKategori);

        JButton btnTampil = new JButton("Tampilkan");
        JButton btnPreview = new JButton("Pratinjau Cetak");
        JButton btnCetak = new JButton("Cetak");
        filter.add(btnTampil);
        filter.add(btnPreview);
        filter.add(btnCetak);

        cmbJenis.addActionListener(e -> {
            boolean isPenjualan = cmbJenis.getSelectedIndex() == 0;
            cmbKategori.setEnabled(isPenjualan);
        });
        btnTampil.addActionListener(e -> muatLaporan());
        btnPreview.addActionListener(e -> {
            if (tableModel.getRowCount() == 0) {
                ValidationUtil.showError(this, "Tampilkan data laporan terlebih dahulu sebelum pratinjau cetak.");
                return;
            }
            LaporanPrintUtil.showPreview(this, lastJudul, lastParam, tableModel, lastTotal);
        });
        btnCetak.addActionListener(e -> {
            if (tableModel.getRowCount() == 0) {
                ValidationUtil.showError(this, "Tampilkan data laporan terlebih dahulu sebelum mencetak.");
                return;
            }
            LaporanPrintUtil.printTable(this, table, lastJudul, lastParam + " | " + lastTotal);
        });

        JPanel headerInfo = new JPanel(new BorderLayout(4, 2));
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 15));
        headerInfo.add(lblJudul, BorderLayout.NORTH);
        headerInfo.add(lblParam, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(filter, BorderLayout.NORTH);
        top.add(headerInfo, BorderLayout.SOUTH);

        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 13));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bottom.add(lblTotal);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void muatLaporan() {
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

        final boolean isPenjualan = cmbJenis.getSelectedIndex() == 0;
        final String kategori = String.valueOf(cmbKategori.getSelectedItem());

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                if (isPenjualan) {
                    return laporanDAO.getLaporanPenjualan(awal, akhir, kategori);
                }
                return laporanDAO.getLaporanPemakaianBahan(awal, akhir);
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> rows = get();
                    tableModel.setRowCount(0);

                    if (isPenjualan) {
                        tableModel.setColumnIdentifiers(new Object[] {
                            "Tanggal", "No. Nota", "Menu", "Kategori", "Qty", "Harga Satuan", "Diskon", "Subtotal"
                        });
                        double totalPenjualan = 0;
                        int totalQty = 0;
                        for (Object[] r : rows) {
                            int qty = (int) r[4];
                            double harga = (double) r[5];
                            double diskon = (double) r[6];
                            double subtotal = (double) r[7];
                            totalQty += qty;
                            totalPenjualan += subtotal;
                            tableModel.addRow(new Object[] {
                                r[0], r[1], r[2], r[3], qty,
                                FormatUtil.rupiah(harga),
                                FormatUtil.rupiah(diskon),
                                FormatUtil.rupiah(subtotal)
                            });
                        }
                        lastJudul = "Laporan Penjualan Kedai Kopi";
                        lastParam = "Periode: " + awal + " s.d. " + akhir + " | Kategori: " + kategori;
                        lastTotal = "Total Item Terjual: " + totalQty + " | Total Penjualan: " + FormatUtil.rupiah(totalPenjualan);
                    } else {
                        tableModel.setColumnIdentifiers(new Object[] {
                            "Kode Bahan", "Nama Bahan", "Satuan", "Total Pemakaian", "Stok Sisa", "Stok Minimum"
                        });
                        double totalPemakaian = 0;
                        for (Object[] r : rows) {
                            double pakai = (double) r[3];
                            double sisa = (double) r[4];
                            double min = (double) r[5];
                            totalPemakaian += pakai;
                            tableModel.addRow(new Object[] {
                                r[0], r[1], r[2],
                                FormatUtil.angka(pakai),
                                FormatUtil.angka(sisa),
                                FormatUtil.angka(min)
                            });
                        }
                        lastJudul = "Laporan Pemakaian Bahan Baku";
                        lastParam = "Periode: " + awal + " s.d. " + akhir;
                        lastTotal = "Jumlah Jenis Bahan Terpakai: " + rows.size()
                            + " | Akumulasi Unit Terpakai: " + FormatUtil.angka(totalPemakaian);
                    }

                    lblJudul.setText(lastJudul);
                    lblParam.setText(lastParam);
                    lblTotal.setText(lastTotal);

                    if (rows.isEmpty()) {
                        ValidationUtil.showInfo(LaporanPanel.this, "Tidak ada data laporan untuk parameter tersebut.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(LaporanPanel.this,
                        "Gagal memuat laporan: " + (ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage()));
                }
            }
        }.execute();
    }
}
