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
import kedaikopi.dao.MenuDAO;
import kedaikopi.dao.impl.MenuDAOImpl;
import kedaikopi.model.Makanan;
import kedaikopi.model.Menu;
import kedaikopi.model.Minuman;
import kedaikopi.util.FormatUtil;
import kedaikopi.util.ValidationUtil;

/**
 * Panel master menu dan pencarian menu berdasarkan nama/kategori (F5).
 */
public class MenuPanel extends JPanel {
    private final MenuDAO menuDAO = new MenuDAOImpl();
    private final boolean editable;

    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilterKategori = new JComboBox<>(new String[] {"SEMUA", "MINUMAN", "MAKANAN"});
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnReset = new JButton("Tampilkan Semua");

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[] {"ID", "Kode", "Nama Menu", "Kategori", "Harga", "Diskon (%)", "Harga Akhir", "Tersedia"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private int selectedId = 0;
    private final JTextField txtKode = new JTextField(10);
    private final JTextField txtNama = new JTextField(18);
    private final JComboBox<String> cmbKategori = new JComboBox<>(new String[] {"MINUMAN", "MAKANAN"});
    private final JTextField txtHarga = new JTextField(10);
    private final JTextField txtDiskon = new JTextField(6);
    private final JCheckBox chkTersedia = new JCheckBox("Tersedia", true);

    public MenuPanel(boolean editable) {
        this.editable = editable;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setBorder(BorderFactory.createTitledBorder("Pencarian Menu"));
        searchBar.add(new JLabel("Kode / Nama:"));
        searchBar.add(txtCari);
        searchBar.add(new JLabel("Kategori:"));
        searchBar.add(cmbFilterKategori);
        searchBar.add(btnCari);
        searchBar.add(btnReset);

        btnCari.addActionListener(e -> loadData());
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterKategori.setSelectedIndex(0);
            loadData();
        });

        add(searchBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (editable) {
            add(buildFormPanel(), BorderLayout.SOUTH);
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                    int row = table.getSelectedRow();
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    txtKode.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                    txtNama.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                    cmbKategori.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 3)));
                    txtHarga.setText(String.valueOf(tableModel.getValueAt(row, 4)).replaceAll("[^0-9,]", "").replace(",", "."));
                    txtDiskon.setText(String.valueOf(tableModel.getValueAt(row, 5)));
                    chkTersedia.setSelected("Ya".equals(tableModel.getValueAt(row, 7)));
                }
            });
        }
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Kelola Data Menu"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Kode Menu"), gbc);
        gbc.gridx = 1; form.add(txtKode, gbc);
        gbc.gridx = 2; form.add(new JLabel("Nama Menu"), gbc);
        gbc.gridx = 3; form.add(txtNama, gbc);
        gbc.gridx = 4; form.add(new JLabel("Kategori"), gbc);
        gbc.gridx = 5; form.add(cmbKategori, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Harga"), gbc);
        gbc.gridx = 1; form.add(txtHarga, gbc);
        gbc.gridx = 2; form.add(new JLabel("Diskon (%)"), gbc);
        gbc.gridx = 3; form.add(txtDiskon, gbc);
        gbc.gridx = 4; gbc.gridwidth = 2; form.add(chkTersedia, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnResetForm = new JButton("Reset Form");
        btnPanel.add(btnTambah);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnResetForm);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        form.add(btnPanel, gbc);

        btnTambah.addActionListener(e -> simpanData(false));
        btnUbah.addActionListener(e -> simpanData(true));
        btnHapus.addActionListener(e -> hapusData());
        btnResetForm.addActionListener(e -> resetForm());

        return form;
    }

    private void resetForm() {
        selectedId = 0;
        txtKode.setText("");
        txtNama.setText("");
        cmbKategori.setSelectedIndex(0);
        txtHarga.setText("0");
        txtDiskon.setText("0");
        chkTersedia.setSelected(true);
        table.clearSelection();
    }

    public void loadData() {
        final String keyword = txtCari.getText().trim();
        final String kategori = String.valueOf(cmbFilterKategori.getSelectedItem());

        new SwingWorker<List<Menu>, Void>() {
            @Override
            protected List<Menu> doInBackground() throws Exception {
                return menuDAO.search(keyword, kategori);
            }

            @Override
            protected void done() {
                try {
                    List<Menu> list = get();
                    tableModel.setRowCount(0);
                    for (Menu m : list) {
                        tableModel.addRow(new Object[] {
                            m.getIdMenu(),
                            m.getKodeMenu(),
                            m.getNamaMenu(),
                            m.getInfoKategori(),
                            FormatUtil.rupiah(m.getHarga()),
                            m.getPersenDiskon(),
                            FormatUtil.rupiah(m.hitungHargaAkhir()),
                            m.isTersedia() ? "Ya" : "Tidak"
                        });
                    }
                    if (list.isEmpty()) {
                        ValidationUtil.showInfo(MenuPanel.this, "Menu yang dicari tidak ditemukan.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(MenuPanel.this, "Gagal memuat data menu: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void simpanData(boolean isUpdate) {
        if (isUpdate && selectedId == 0) {
            ValidationUtil.showError(this, "Pilih menu yang ingin diubah terlebih dahulu.");
            return;
        }
        final Menu menu;
        try {
            int id = isUpdate ? selectedId : 0;
            String kode = ValidationUtil.requireNonEmpty(txtKode.getText(), "Kode menu");
            String nama = ValidationUtil.requireNonEmpty(txtNama.getText(), "Nama menu");
            String kategori = String.valueOf(cmbKategori.getSelectedItem());
            double harga = ValidationUtil.parseNonNegativeDouble(txtHarga.getText(), "Harga");
            double diskon = ValidationUtil.parseNonNegativeDouble(txtDiskon.getText(), "Persen diskon");
            boolean tersedia = chkTersedia.isSelected();

            if ("MINUMAN".equalsIgnoreCase(kategori)) {
                menu = new Minuman(id, kode, nama, harga, diskon, tersedia, "Regular", "Dingin");
            } else {
                menu = new Makanan(id, kode, nama, harga, diskon, tersedia, "Reguler", false);
            }
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (menuDAO.isKodeExists(menu.getKodeMenu(), isUpdate ? menu.getIdMenu() : 0)) {
                    throw new IllegalArgumentException("Kode menu '" + menu.getKodeMenu() + "' sudah terdaftar.");
                }
                if (isUpdate) {
                    menuDAO.update(menu);
                } else {
                    menuDAO.insert(menu);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    ValidationUtil.showInfo(MenuPanel.this,
                        isUpdate ? "Menu berhasil diperbarui." : "Menu berhasil ditambahkan.");
                    resetForm();
                    loadData();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(MenuPanel.this, getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void hapusData() {
        if (!editable || selectedId == 0) {
            ValidationUtil.showError(this, "Pilih menu yang ingin dihapus terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Hapus data menu terpilih?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        final int id = selectedId;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                menuDAO.delete(id);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    ValidationUtil.showInfo(MenuPanel.this, "Menu berhasil dihapus.");
                    resetForm();
                    loadData();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(MenuPanel.this,
                        "Tidak dapat menghapus menu (kemungkinan sudah dipakai pada transaksi): " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private String getCauseMsg(ExecutionException ex) {
        return ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
    }
}
