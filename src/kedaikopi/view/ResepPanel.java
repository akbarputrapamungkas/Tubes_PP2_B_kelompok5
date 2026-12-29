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
import kedaikopi.dao.MenuDAO;
import kedaikopi.dao.ResepDAO;
import kedaikopi.dao.impl.BahanDAOImpl;
import kedaikopi.dao.impl.MenuDAOImpl;
import kedaikopi.dao.impl.ResepDAOImpl;
import kedaikopi.model.Bahan;
import kedaikopi.model.Menu;
import kedaikopi.model.Resep;
import kedaikopi.util.FormatUtil;
import kedaikopi.util.ValidationUtil;

/**
 * Panel Proses Bisnis 2: Pengelolaan Resep Menu (komposisi gram/ml/pcs per menu).
 */
public class ResepPanel extends JPanel {
    private final MenuDAO menuDAO = new MenuDAOImpl();
    private final BahanDAO bahanDAO = new BahanDAOImpl();
    private final ResepDAO resepDAO = new ResepDAOImpl();

    private final JComboBox<Menu> cmbMenu = new JComboBox<>();
    private final JComboBox<Bahan> cmbBahan = new JComboBox<>();
    private final JTextField txtJumlahPakai = new JTextField(10);
    private int selectedResepId = 0;

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[] {"ID Resep", "Menu", "Bahan Baku", "Jumlah Pakai", "Satuan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public ResepPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setBorder(BorderFactory.createTitledBorder("Pilih Menu untuk Melihat / Mengelola Resep"));
        top.add(new JLabel("Menu:"));
        top.add(cmbMenu);
        JButton btnMuat = new JButton("Tampilkan Resep");
        top.add(btnMuat);

        btnMuat.addActionListener(e -> loadResepBySelectedMenu());
        cmbMenu.addActionListener(e -> {
            if (cmbMenu.getSelectedItem() != null) {
                loadResepBySelectedMenu();
            }
        });

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Tambah / Ubah Komposisi Bahan"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Bahan Baku"), gbc);
        gbc.gridx = 1; form.add(cmbBahan, gbc);
        gbc.gridx = 2; form.add(new JLabel("Jumlah Pakai (gram/ml/pcs)"), gbc);
        gbc.gridx = 3; form.add(txtJumlahPakai, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah Jumlah");
        JButton btnHapus = new JButton("Hapus");
        btns.add(btnTambah);
        btns.add(btnUbah);
        btns.add(btnHapus);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 4; form.add(btns, gbc);

        btnTambah.addActionListener(e -> simpanResep(false));
        btnUbah.addActionListener(e -> simpanResep(true));
        btnHapus.addActionListener(e -> hapusResep());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedResepId = (int) tableModel.getValueAt(row, 0);
                txtJumlahPakai.setText(String.valueOf(tableModel.getValueAt(row, 3)).replace(".", "").replace(",", "."));
            }
        });

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);
    }

    public void refreshMasterCombos() {
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                return new Object[] {menuDAO.findAll(), bahanDAO.findAll()};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] result = get();
                    List<Menu> menuList = (List<Menu>) result[0];
                    List<Bahan> bahanList = (List<Bahan>) result[1];

                    cmbMenu.removeAllItems();
                    for (Menu m : menuList) {
                        cmbMenu.addItem(m);
                    }
                    cmbBahan.removeAllItems();
                    for (Bahan b : bahanList) {
                        cmbBahan.addItem(b);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(ResepPanel.this, "Gagal memuat data master: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void loadResepBySelectedMenu() {
        Menu menu = (Menu) cmbMenu.getSelectedItem();
        if (menu == null) {
            return;
        }
        final int idMenu = menu.getIdMenu();
        new SwingWorker<List<Resep>, Void>() {
            @Override
            protected List<Resep> doInBackground() throws Exception {
                return resepDAO.findByMenu(idMenu);
            }

            @Override
            protected void done() {
                try {
                    List<Resep> list = get();
                    tableModel.setRowCount(0);
                    selectedResepId = 0;
                    for (Resep r : list) {
                        tableModel.addRow(new Object[] {
                            r.getIdResep(),
                            r.getNamaMenu(),
                            r.getNamaBahan(),
                            FormatUtil.angka(r.getJumlahPakai()),
                            r.getSatuan()
                        });
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(ResepPanel.this, "Gagal memuat resep: " + getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void simpanResep(boolean isUpdate) {
        Menu menu = (Menu) cmbMenu.getSelectedItem();
        Bahan bahan = (Bahan) cmbBahan.getSelectedItem();
        if (menu == null || bahan == null) {
            ValidationUtil.showError(this, "Pilih menu dan bahan baku terlebih dahulu.");
            return;
        }
        if (isUpdate && selectedResepId == 0) {
            ValidationUtil.showError(this, "Pilih baris resep yang ingin diubah.");
            return;
        }
        final Resep resep;
        try {
            double jumlah = ValidationUtil.parsePositiveDouble(txtJumlahPakai.getText(), "Jumlah pakai");
            resep = new Resep(isUpdate ? selectedResepId : 0, menu.getIdMenu(), bahan.getIdBahan(), jumlah);
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (!isUpdate && resepDAO.isKomposisiExists(resep.getIdMenu(), resep.getIdBahan(), 0)) {
                    throw new IllegalArgumentException("Bahan tersebut sudah ada pada resep menu ini.");
                }
                if (isUpdate) {
                    resepDAO.update(resep);
                } else {
                    resepDAO.insert(resep);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    ValidationUtil.showInfo(ResepPanel.this,
                        isUpdate ? "Komposisi resep berhasil diperbarui." : "Komposisi resep berhasil ditambahkan.");
                    txtJumlahPakai.setText("");
                    loadResepBySelectedMenu();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(ResepPanel.this, getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private void hapusResep() {
        if (selectedResepId == 0) {
            ValidationUtil.showError(this, "Pilih baris resep yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Hapus bahan ini dari resep menu?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        final int id = selectedResepId;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                resepDAO.delete(id);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    ValidationUtil.showInfo(ResepPanel.this, "Komposisi resep berhasil dihapus.");
                    loadResepBySelectedMenu();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ValidationUtil.showError(ResepPanel.this, getCauseMsg(ex));
                }
            }
        }.execute();
    }

    private String getCauseMsg(ExecutionException ex) {
        return ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
    }
}
