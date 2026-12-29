package kedaikopi.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import kedaikopi.dao.BahanDAO;
import kedaikopi.dao.impl.BahanDAOImpl;
import kedaikopi.model.Bahan;
import kedaikopi.util.FormatUtil;
import kedaikopi.util.ValidationUtil;

/**
 * Panel master bahan baku dan pencarian stok di bawah minimum (F5).
 * Kasir hanya dapat melihat/mencari stok, sedangkan Admin dapat menambah/mengubah/menghapus.
 */
public class BahanPanel extends JPanel {
    private final BahanDAO bahanDAO = new BahanDAOImpl();
    private final boolean editable;

    private final JTextField txtCari = new JTextField(18);
    private final JCheckBox chkMin = new JCheckBox("Hanya stok di bawah minimum");
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnResetCari = new JButton("Tampilkan Semua");

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[] {"ID", "Kode", "Nama Bahan", "Satuan", "Stok", "Stok Min.", "Harga Satuan", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private int selectedId = 0;
    private final JTextField txtKode = new JTextField(12);
    private final JTextField txtNama = new JTextField(20);
    private final JComboBox<String> cmbSatuan = new JComboBox<>(new String[] {"gram", "ml", "pcs"});
    private final JTextField txtStok = new JTextField(10);
    private final JTextField txtStokMin = new JTextField(10);
    private final JTextField txtHarga = new JTextField(12);

    public BahanPanel(boolean editable) {
        this.editable = editable;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Panel pencarian (F5)
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setBorder(BorderFactory.createTitledBorder("Pencarian Bahan Baku"));
        searchBar.add(new JLabel("Kode / Nama:"));
        searchBar.add(txtCari);
        searchBar.add(chkMin);
        searchBar.add(btnCari);
        searchBar.add(btnResetCari);

        btnCari.addActionListener(e -> loadData());
        btnResetCari.addActionListener(e -> {
            txtCari.setText("");
            chkMin.setSelected(false);
            loadData();
        });

        add(searchBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (editable) {
            JPanel formPanel = buildFormPanel();
            add(formPanel, BorderLayout.SOUTH);

            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                    int row = table.getSelectedRow();
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    txtKode.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                    txtNama.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                    cmbSatuan.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 3)));
                    txtStok.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                    txtStokMin.setText(String.valueOf(tableModel.getValueAt(row, 5)));
                    txtHarga.setText(String.valueOf(tableModel.getValueAt(row, 6)).replaceAll("[^0-9,]", "").replace(",", "."));
                }
            });
        }
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Kelola Master Bahan Baku"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Kode Bahan"), gbc);
        gbc.gridx = 1; form.add(txtKode, gbc);
        gbc.gridx = 2; form.add(new JLabel("Nama Bahan"), gbc);
        gbc.gridx = 3; form.add(txtNama, gbc);
        gbc.gridx = 4; form.add(new JLabel("Satuan"), gbc);
        gbc.gridx = 5; form.add(cmbSatuan, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Stok Awal"), gbc);
        gbc.gridx = 1; form.add(txtStok, gbc);
        gbc.gridx = 2; form.add(new JLabel("Stok Minimum"), gbc);
        gbc.gridx = 3; form.add(txtStokMin, gbc);
        gbc.gridx = 4; form.add(new JLabel("Harga Satuan"), gbc);
        gbc.gridx = 5; form.add(txtHarga, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnSimpan = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Reset Form");
        btnPanel.add(btnSimpan);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnBersih);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        form.add(btnPanel, gbc);

        btnSimpan.addActionListener(e -> simpanData(false));
        btnUbah.addActionListener(e -> simpanData(true));
        btnHapus.addActionListener(e -> hapusData());
        btnBersih.addActionListener(e -> resetForm());

        return form;
    }

    private void resetForm() {
        selectedId = 0;
        txtKode.setText("");
        txtNama.setText("");
        cmbSatuan.setSelectedIndex(0);
        txtStok.setText("0");
        txtStokMin.setText("0");
        txtHarga.setText("0");
        table.clearSelection();
    }

    public void loadData() {
        final String keyword = txtCari.getText().trim();
        final boolean onlyMin = chkMin.isSelected();

        new SwingWorker<List<Bahan>, Void>() {
            @Override
            protected List<Bahan> doInBackground() throws Exception {
                return bahanDAO.search(keyword, onlyMin);
            }

            @Override
            protected void done() {
                try {
                    List<Bahan> list = get();
                    tableModel.setRowCount(0);
                    for (Bahan b : list) {
                        tableModel.addRow(new Object[] {
                            b.getIdBahan(),
                            b.getKodeBahan(),
                            b.getNamaBahan(),
                            b.getSatuan(),
                            b.getStok(),
                            b.getStokMinimum(),
                            FormatUtil.rupiah(b.getHargaSatuan()),
                            b.isDiBawahMinimum() ? "STOK RENDAH" : "AMAN"
                        });
                    }
                    if (list.isEmpty()) {
                        ValidationUtil.showInfo(BahanPanel.this, "Data bahan baku tidak ditemukan.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(BahanPanel.this, "Gagal memuat data bahan: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void simpanData(boolean isUpdate) {
        if (isUpdate && selectedId == 0) {
            ValidationUtil.showError(this, "Pilih baris bahan yang ingin diubah terlebih dahulu.");
            return;
        }
        final Bahan bahan;
        try {
            bahan = new Bahan(
                isUpdate ? selectedId : 0,
                ValidationUtil.requireNonEmpty(txtKode.getText(), "Kode bahan"),
                ValidationUtil.requireNonEmpty(txtNama.getText(), "Nama bahan"),
                String.valueOf(cmbSatuan.getSelectedItem()),
                ValidationUtil.parseNonNegativeDouble(txtStok.getText(), "Stok"),
                ValidationUtil.parseNonNegativeDouble(txtStokMin.getText(), "Stok minimum"),
                ValidationUtil.parseNonNegativeDouble(txtHarga.getText(), "Harga satuan")
            );
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (bahanDAO.isKodeExists(bahan.getKodeBahan(), isUpdate ? bahan.getIdBahan() : 0)) {
                    throw new IllegalArgumentException("Kode bahan '" + bahan.getKodeBahan() + "' sudah terdaftar.");
                }
                if (isUpdate) {
                    bahanDAO.update(bahan);
                } else {
                    bahanDAO.insert(bahan);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    ValidationUtil.showInfo(BahanPanel.this,
                        isUpdate ? "Data bahan berhasil diperbarui." : "Data bahan berhasil ditambahkan.");
                    resetForm();
                    loadData();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(BahanPanel.this, getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void hapusData() {
        if (!editable || selectedId == 0) {
            ValidationUtil.showError(this, "Pilih baris bahan yang ingin dihapus terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Hapus data bahan terpilih?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        final int id = selectedId;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                bahanDAO.delete(id);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    ValidationUtil.showInfo(BahanPanel.this, "Data bahan berhasil dihapus.");
                    resetForm();
                    loadData();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(BahanPanel.this,
                        "Tidak dapat menghapus bahan (kemungkinan masih dipakai di resep/transaksi): " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private String getCauseMsg(ExecutionException ex) {
        return ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
    }
}
