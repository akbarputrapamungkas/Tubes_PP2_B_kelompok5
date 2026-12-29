package kedaikopi.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import kedaikopi.dao.BahanDAO;
import kedaikopi.dao.PembelianBahanDAO;
import kedaikopi.dao.impl.BahanDAOImpl;
import kedaikopi.dao.impl.PembelianBahanDAOImpl;
import kedaikopi.model.Bahan;
import kedaikopi.model.PembelianBahan;
import kedaikopi.util.FormatUtil;
import kedaikopi.util.SessionManager;
import kedaikopi.util.ValidationUtil;

/**
 * Panel Proses Bisnis 1: Pembelian Bahan Baku (menambah stok bahan).
 */
public class PembelianBahanPanel extends JPanel {
    private final BahanDAO bahanDAO = new BahanDAOImpl();
    private final PembelianBahanDAO pembelianDAO = new PembelianBahanDAOImpl();

    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField txtSupplier = new JTextField(20);
    private final JComboBox<Bahan> cmbBahan = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField(10);
    private final JTextField txtTotalBiaya = new JTextField(12);
    private final JButton btnSimpan = new JButton("Simpan Pembelian");

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[] {"ID", "Tanggal", "Supplier", "Bahan", "Jumlah Beli", "Total Biaya", "Petugas"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public PembelianBahanPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Input Pembelian Bahan Baku (Stok Masuk)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Tanggal (yyyy-MM-dd)"), gbc);
        gbc.gridx = 1; form.add(txtTanggal, gbc);
        gbc.gridx = 2; form.add(new JLabel("Supplier"), gbc);
        gbc.gridx = 3; form.add(txtSupplier, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Bahan Baku"), gbc);
        gbc.gridx = 1; form.add(cmbBahan, gbc);
        gbc.gridx = 2; form.add(new JLabel("Jumlah Beli"), gbc);
        gbc.gridx = 3; form.add(txtJumlah, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Total Biaya (Rp)"), gbc);
        gbc.gridx = 1; form.add(txtTotalBiaya, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnRefresh = new JButton("Muat Ulang");
        actions.add(btnSimpan);
        actions.add(btnRefresh);
        gbc.gridx = 2; gbc.gridwidth = 2; form.add(actions, gbc);

        btnSimpan.addActionListener(e -> simpan());
        btnRefresh.addActionListener(e -> refreshBahanAndHistory());

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void refreshBahanAndHistory() {
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                List<Bahan> bahanList = bahanDAO.findAll();
                List<PembelianBahan> riwayat = pembelianDAO.findAll();
                return new Object[] {bahanList, riwayat};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] result = get();
                    List<Bahan> bahanList = (List<Bahan>) result[0];
                    List<PembelianBahan> riwayat = (List<PembelianBahan>) result[1];

                    cmbBahan.removeAllItems();
                    for (Bahan b : bahanList) {
                        cmbBahan.addItem(b);
                    }

                    tableModel.setRowCount(0);
                    for (PembelianBahan p : riwayat) {
                        tableModel.addRow(new Object[] {
                            p.getIdPembelian(),
                            FormatUtil.tanggal(p.getTanggal()),
                            p.getSupplier(),
                            p.getNamaBahan() + " (" + p.getSatuan() + ")",
                            FormatUtil.angka(p.getJumlahBeli()),
                            FormatUtil.rupiah(p.getTotalBiaya()),
                            p.getNamaPengguna()
                        });
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(PembelianBahanPanel.this,
                        "Gagal memuat data pembelian: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void simpan() {
        Bahan selectedBahan = (Bahan) cmbBahan.getSelectedItem();
        if (selectedBahan == null) {
            ValidationUtil.showError(this, "Pilih bahan baku terlebih dahulu.");
            return;
        }
        final PembelianBahan pb = new PembelianBahan();
        try {
            pb.setTanggal(ValidationUtil.parseDate(txtTanggal.getText(), "Tanggal"));
            pb.setSupplier(ValidationUtil.requireNonEmpty(txtSupplier.getText(), "Supplier"));
            pb.setIdBahan(selectedBahan.getIdBahan());
            pb.setJumlahBeli(ValidationUtil.parsePositiveDouble(txtJumlah.getText(), "Jumlah beli"));
            pb.setTotalBiaya(ValidationUtil.parseNonNegativeDouble(txtTotalBiaya.getText(), "Total biaya"));
            pb.setIdPengguna(SessionManager.getCurrentUser().getIdPengguna());
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }

        btnSimpan.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                pembelianDAO.simpanPembelian(pb);
                return null;
            }

            @Override
            protected void done() {
                btnSimpan.setEnabled(true);
                try {
                    get();
                    ValidationUtil.showInfo(PembelianBahanPanel.this,
                        "Pembelian berhasil disimpan dan stok bahan otomatis bertambah.");
                    txtSupplier.setText("");
                    txtJumlah.setText("");
                    txtTotalBiaya.setText("");
                    refreshBahanAndHistory();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(PembelianBahanPanel.this,
                        "Gagal menyimpan pembelian: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private String getCauseMsg(ExecutionException ex) {
        return ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
    }
}
