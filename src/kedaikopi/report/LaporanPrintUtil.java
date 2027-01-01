package kedaikopi.report;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.TableModel;

/**
 * Fasilitas pratinjau cetak dan cetak Swing untuk laporan berparameter (F6).
 */
public final class LaporanPrintUtil {
    private LaporanPrintUtil() {
    }

    public static void showPreview(Component parent, String judul, String parameterInfo,
                                   TableModel model, String ringkasanTotal) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), "Pratinjau Cetak - " + judul);
        dialog.setModal(true);
        dialog.setSize(820, 560);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 6, 16));
        JLabel lblJudul = new JLabel(judul, SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel lblParam = new JLabel(parameterInfo, SwingConstants.CENTER);
        lblParam.setFont(new Font("SansSerif", Font.PLAIN, 12));
        header.add(lblJudul, BorderLayout.NORTH);
        header.add(lblParam, BorderLayout.SOUTH);

        JTable previewTable = new JTable(model);
        previewTable.setFillsViewportHeight(true);
        previewTable.setRowHeight(22);

        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.setBorder(BorderFactory.createEmptyBorder(6, 16, 12, 16));
        JLabel lblTotal = new JLabel(ringkasanTotal);
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel actions = new JPanel();
        JButton btnCetak = new JButton("Cetak");
        JButton btnTutup = new JButton("Tutup");
        btnCetak.addActionListener(e -> printTable(dialog, previewTable, judul, parameterInfo + " | " + ringkasanTotal));
        btnTutup.addActionListener(e -> dialog.dispose());
        actions.add(btnCetak);
        actions.add(btnTutup);

        footer.add(lblTotal, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(new JScrollPane(previewTable), BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public static void printTable(Component parent, JTable table, String judul, String footerText) {
        try {
            MessageFormat header = new MessageFormat(judul);
            MessageFormat footer = new MessageFormat(footerText + " | Hal. {0}");
            boolean complete = table.print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (complete) {
                JOptionPane.showMessageDialog(parent, "Laporan berhasil dikirim ke printer.", "Cetak",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(parent, "Gagal mencetak laporan: " + ex.getMessage(), "Kesalahan Cetak",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
