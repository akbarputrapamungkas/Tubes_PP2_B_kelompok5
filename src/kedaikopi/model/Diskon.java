package kedaikopi.model;

/**
 * Kontrak perhitungan diskon promo untuk setiap menu.
 */
public interface Diskon {
    double hitungDiskon(double subtotal);
}
