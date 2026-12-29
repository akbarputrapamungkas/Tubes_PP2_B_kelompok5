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
import kedaikopi.dao.StokOpnameDAO;
import kedaikopi.dao.impl.BahanDAOImpl;
import kedaikopi.dao.impl.StokOpnameDAOImpl;
import kedaikopi.model.Bahan;
import kedaikopi.model.StokOpname;
import kedaikopi.util.FormatUtil;
import kedaikopi.util.SessionManager;
import kedaikopi.util.ValidationUtil;

/**
 * Panel Proses Bisnis 4: Stok Opname (membandingkan stok fisik vs sistem dan memperbarui stok).
 */
public class StokOpnamePanel extends JPanel {
    private final BahanDAO bahanDAO = new BahanDAOImpl();
    private final StokOpnameDAO opnameDAO = new StokOpnameDAOImpl();

    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 12);
    private final JComboBox<Bahan> cmbBahan = new JComboBox<>();
    private final JLabel lblStokSistem = new JLabel("0");
    private final JTextField txtStokFisik = new JTextField(10);
    private final JTextField txtKeterangan = new JTextField(24);
    private final JButton btnSimpan = new JButton("Simpan & Sesuaikan Stok");

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[] {"ID", "Tanggal", "Bahan", "Stok Sistem", "Stok Fisik", "Selisih", "Keterangan", "Petugas"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public StokOpnamePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Pencatatan Stok Opname"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Tanggal (yyyy-MM-dd)"), gbc);
        gbc.gridx = 1; form.add(txtTanggal, gbc);
        gbc.gridx = 2; form.add(new JLabel("Bahan Baku"), gbc);
        gbc.gridx = 3; form.add(cmbBahan, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Stok Sistem"), gbc);
        gbc.gridx = 1; form.add(lblStokSistem, gbc);
        gbc.gridx = 2; form.add(new JLabel("Stok Fisik Aktual"), gbc);
        gbc.gridx = 3; form.add(txtStokFisik, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Keterangan"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; form.add(txtKeterangan, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnRefresh = new JButton("Muat Ulang");
        actions.add(btnSimpan);
        actions.add(btnRefresh);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4; form.add(actions, gbc);

        cmbBahan.addActionListener(e -> {
            Bahan b = (Bahan) cmbBahan.getSelectedItem();
            lblStokSistem.setText(b != null ? FormatUtil.angka(b.getStok()) + " " + b.getSatuan() : "0");
        });
        btnSimpan.addActionListener(e -> simpan());
        btnRefresh.addActionListener(e -> refreshBahanAndHistory());

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void refreshBahanAndHistory() {
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                return new Object[] {bahanDAO.findAll(), opnameDAO.findAll()};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] result = get();
                    List<Bahan> bahanList = (List<Bahan>) result[0];
                    List<StokOpname> riwayat = (List<StokOpname>) result[1];

                    cmbBahan.removeAllItems();
                    for (Bahan b : bahanList) {
                        cmbBahan.addItem(b);
                    }

                    tableModel.setRowCount(0);
                    for (StokOpname o : riwayat) {
                        tableModel.addRow(new Object[] {
                            o.getIdOpname(),
                            FormatUtil.tanggal(o.getTanggal()),
                            o.getNamaBahan() + " (" + o.getSatuan() + ")",
                            FormatUtil.angka(o.getStokSistem()),
                            FormatUtil.angka(o.getStokFisik()),
                            FormatUtil.angka(o.getSelisih()),
                            o.getKeterangan(),
                            o.getNamaPengguna()
                        });
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(StokOpnamePanel.this,
                        "Gagal memuat data stok opname: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void simpan() {
        Bahan selected = (Bahan) cmbBahan.getSelectedItem();
        if (selected == null) {
            ValidationUtil.showError(this, "Pilih bahan baku terlebih dahulu.");
            return;
        }
        final StokOpname opname = new StokOpname();
        try {
            opname.setTanggal(ValidationUtil.parseDate(txtTanggal.getText(), "Tanggal"));
            opname.setIdBahan(selected.getIdBahan());
            opname.setStokFisik(ValidationUtil.parseNonNegativeDouble(txtStokFisik.getText(), "Stok fisik"));
            opname.setKeterangan(txtKeterangan.getText());
            opname.setIdPengguna(SessionManager.getCurrentUser().getIdPengguna());
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }

        btnSimpan.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                opnameDAO.simpanOpname(opname);
                return null;
            }

            @Override
            protected void done() {
                btnSimpan.setEnabled(true);
                try {
                    get();
                    ValidationUtil.showInfo(StokOpnamePanel.this,
                        "Stok opname tersimpan. Selisih: " + FormatUtil.angka(opname.getSelisih())
                        + " " + selected.getSatuan() + ". Stok sistem telah diperbarui.");
                    txtStokFisik.setText("");
                    txtKeterangan.setText("");
                    refreshBahanAndHistory();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(StokOpnamePanel.this,
                        "Gagal menyimpan stok opname: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private String getCauseMsg(ExecutionException ex) {
        return ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
    }
}
