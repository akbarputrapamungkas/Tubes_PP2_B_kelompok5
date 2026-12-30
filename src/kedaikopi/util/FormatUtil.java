package kedaikopi.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilitas pemformatan mata uang Rupiah, angka, dan tanggal.
 */
public final class FormatUtil {
    private static final DecimalFormat RUPIAH_FORMAT;
    private static final DecimalFormat NUM_FORMAT;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("id", "ID"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        RUPIAH_FORMAT = new DecimalFormat("Rp #,##0", symbols);
        NUM_FORMAT = new DecimalFormat("#,##0.##", symbols);
    }

    private FormatUtil() {
    }

    public static String rupiah(double value) {
        return RUPIAH_FORMAT.format(value);
    }

    public static String angka(double value) {
        return NUM_FORMAT.format(value);
    }

    public static String tanggal(LocalDate date) {
        return date == null ? "" : date.format(DATE_FMT);
    }

    public static String tanggalWaktu(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATETIME_FMT);
    }
}
