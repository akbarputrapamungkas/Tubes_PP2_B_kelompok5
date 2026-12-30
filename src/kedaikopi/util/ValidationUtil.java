package kedaikopi.util;

import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;

/**
 * Utilitas validasi masukan form dan tampilan pesan kesalahan/informasi.
 */
public final class ValidationUtil {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private ValidationUtil() {
    }

    public static String requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
        return value.trim();
    }

    public static double parseNonNegativeDouble(String value, String fieldName) {
        String text = requireNonEmpty(value, fieldName);
        try {
            double result = Double.parseDouble(text.replace(",", "."));
            if (Double.isNaN(result) || Double.isInfinite(result) || result < 0) {
                throw new IllegalArgumentException(fieldName + " tidak boleh bernilai negatif.");
            }
            return result;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka yang valid.");
        }
    }

    public static double parsePositiveDouble(String value, String fieldName) {
        double result = parseNonNegativeDouble(value, fieldName);
        if (result <= 0) {
            throw new IllegalArgumentException(fieldName + " harus lebih dari 0.");
        }
        return result;
    }

    public static int parsePositiveInt(String value, String fieldName) {
        String text = requireNonEmpty(value, fieldName);
        try {
            int result = Integer.parseInt(text);
            if (result <= 0) {
                throw new IllegalArgumentException(fieldName + " harus berupa bilangan bulat lebih dari 0.");
            }
            return result;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa bilangan bulat yang valid.");
        }
    }

    public static LocalDate parseDate(String value, String fieldName) {
        String text = requireNonEmpty(value, fieldName);
        try {
            return LocalDate.parse(text, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " harus berformat yyyy-MM-dd (contoh: 2026-12-26).");
        }
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validasi / Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
}
