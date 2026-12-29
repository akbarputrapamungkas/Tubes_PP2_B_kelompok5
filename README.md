# Kasir dan Stok Kedai Kopi (SK-03)

Aplikasi desktop berbasis Java Swing dan MySQL (JDBC) untuk mengelola pembelian bahan baku, komposisi resep menu, transaksi penjualan kasir dengan pemotongan stok otomatis, stok opname, pencarian database (`PreparedStatement`), serta laporan berparameter dengan fasilitas pratinjau cetak dan cetak Swing.

## Anggota Kelompok 5 – Kelas B

| No | NIM | Nama | Username GitHub |
|----|-----|------|-----------------|
| 1 | 243040093 | Akbar Putra Pamungkas | `akbarputrapamungkas` |
| 2 | 243040096 | Muhammad Aditya Prahaz | `aditprahaz30` |

## Lingkungan Pengembangan

- **JDK**: 23
- **IDE**: Eclipse 2024 - 12
- **Laragon**: 6.0
- **MySQL**: 8.0.30
- **Driver JDBC**: MySQL Connector/J 9.5.0

## Cara Impor Basis Data

1. Jalankan Laragon dan pastikan layanan **MySQL** aktif.
2. Buka HeidiSQL / phpMyAdmin, lalu impor secara berurutan:
   - `database/schema.sql` (membuat database `db_kedai_kopi` dan 8 tabel berelasi PK/FK)
   - `database/data_uji.sql` (memasukkan data uji sintetis termasuk akun dummy)

## Konfigurasi Koneksi Database

1. Salin `config/db.properties.example` menjadi `source/config/db.properties`.
2. Sesuaikan `db.url`, `db.user`, dan `db.password` dengan kredensial MySQL lokal Anda.
3. Jangan mengunggah file `db.properties` asli ke repositori GitHub.

## Cara Build dan Menjalankan di Eclipse

1. Buka Eclipse 2024-12 → **File → Import → Existing Projects into Workspace**.
2. Pilih folder `source/`.
3. Letakkan file `mysql-connector-j-9.5.0.jar` ke dalam folder `source/lib/` (sesuai referensi di `.classpath`).
4. Pastikan file `source/config/db.properties` sudah ada di root working directory proyek.
5. Jalankan kelas utama `kedaikopi.Main`.

## Akun Dummy Pengujian

| Role | Username | Password | Hak Akses |
|------|----------|----------|-----------|
| ADMIN | `admin` | `admin123` | Semua menu (Bahan, Pembelian, Menu, Resep, Penjualan, Riwayat, Stok Opname, Laporan) |
| KASIR | `kasir` | `kasir123` | Penjualan Kasir, Pencarian Menu, Lihat Stok Bahan, Riwayat Transaksi |

Password pada tabel `pengguna` disimpan dalam bentuk hash **SHA-256**.
