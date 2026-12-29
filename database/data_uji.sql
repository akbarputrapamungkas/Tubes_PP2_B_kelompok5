-- Data Uji Sintetis: db_kedai_kopi
-- Studi Kasus SK-03: Kasir dan Stok Kedai Kopi
-- Catatan akun dummy pengujian:
--   admin / admin123  (ADMIN)
--   kasir / kasir123  (KASIR)

USE db_kedai_kopi;

-- 1. Data pengguna (password disimpan sebagai hash SHA-256)
INSERT INTO pengguna (username, password_hash, nama_lengkap, role, aktif) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Akbar Putra Pamungkas', 'ADMIN', 1),
('kasir', 'f02b7c1e519e4fa436147f7e1399974f9510aa9c8e0cb8be29151eb540f9d214', 'Muhammad Aditya Prahaz', 'KASIR', 1);

-- 2. Data master bahan baku
INSERT INTO bahan (kode_bahan, nama_bahan, satuan, stok, stok_minimum, harga_satuan) VALUES
('BHN-001', 'Biji Kopi Arabica', 'gram', 1500.00, 300.00, 350.00),
('BHN-002', 'Susu Fresh Milk', 'ml', 3000.00, 500.00, 25.00),
('BHN-003', 'Gula Aren Cair', 'ml', 1000.00, 250.00, 40.00),
('BHN-004', 'Bubuk Matcha', 'gram', 200.00, 100.00, 800.00),
('BHN-005', 'Sirup Vanilla', 'ml', 180.00, 200.00, 60.00),
('BHN-006', 'Cup Plastik 14oz', 'pcs', 200.00, 50.00, 600.00),
('BHN-007', 'Roti Croissant', 'pcs', 25.00, 10.00, 8000.00),
('BHN-008', 'Kentang Goreng Beku', 'gram', 2000.00, 500.00, 55.00);

-- 3. Data master menu (MINUMAN & MAKANAN)
INSERT INTO menu (kode_menu, nama_menu, kategori, harga, persen_diskon, tersedia) VALUES
('MNU-001', 'Es Kopi Susu Senja', 'MINUMAN', 22000.00, 10.00, 1),
('MNU-002', 'Caffe Latte', 'MINUMAN', 25000.00, 0.00, 1),
('MNU-003', 'Americano', 'MINUMAN', 18000.00, 0.00, 1),
('MNU-004', 'Matcha Latte', 'MINUMAN', 27000.00, 5.00, 1),
('MNU-005', 'Vanilla Latte', 'MINUMAN', 26000.00, 0.00, 1),
('MNU-006', 'Butter Croissant', 'MAKANAN', 19000.00, 0.00, 1),
('MNU-007', 'French Fries', 'MAKANAN', 17000.00, 5.00, 1);

-- 4. Data resep (komposisi bahan per menu dalam gram/ml/pcs)
-- Es Kopi Susu Senja
INSERT INTO resep (id_menu, id_bahan, jumlah_pakai) VALUES
(1, 1, 18.00),
(1, 2, 120.00),
(1, 3, 25.00),
(1, 6, 1.00),
-- Caffe Latte
(2, 1, 18.00),
(2, 2, 150.00),
(2, 6, 1.00),
-- Americano
(3, 1, 16.00),
(3, 6, 1.00),
-- Matcha Latte
(4, 4, 15.00),
(4, 2, 150.00),
(4, 3, 15.00),
(4, 6, 1.00),
-- Vanilla Latte
(5, 1, 18.00),
(5, 2, 140.00),
(5, 5, 20.00),
(5, 6, 1.00),
-- Butter Croissant
(6, 7, 1.00),
-- French Fries
(7, 8, 150.00);

-- 5. Data pembelian bahan baku
INSERT INTO pembelian_bahan (tanggal, supplier, id_bahan, jumlah_beli, total_biaya, id_pengguna) VALUES
('2026-12-01', 'CV Roastery Bandung', 1, 1000.00, 350000.00, 1),
('2026-12-02', 'PT Dairy Nusantara', 2, 2000.00, 50000.00, 1),
('2026-12-03', 'Toko Bahan Kue Prima', 7, 20.00, 160000.00, 1),
('2026-12-05', 'CV Agro Mandiri', 3, 1000.00, 40000.00, 1);

-- 6. Data penjualan (header)
INSERT INTO penjualan (no_nota, tanggal, total_kotor, total_diskon, total_bayar, id_pengguna) VALUES
('NOTA-20261210-001', '2026-12-10 09:15:00', 63000.00, 4400.00, 58600.00, 2),
('NOTA-20261212-002', '2026-12-12 14:30:00', 44000.00, 850.00, 43150.00, 2),
('NOTA-20261215-003', '2026-12-15 16:45:00', 51000.00, 0.00, 51000.00, 2);

-- 7. Data detail penjualan
INSERT INTO detail_penjualan (id_penjualan, id_menu, qty, harga_satuan, diskon_item, subtotal) VALUES
(1, 1, 2, 22000.00, 4400.00, 39600.00),
(1, 6, 1, 19000.00, 0.00, 19000.00),
(2, 4, 1, 27000.00, 1350.00, 25650.00),
(2, 7, 1, 17000.00, 850.00, 16150.00),
(3, 2, 1, 25000.00, 0.00, 25000.00),
(3, 5, 1, 26000.00, 0.00, 26000.00);

-- 8. Data stok opname
INSERT INTO stok_opname (tanggal, id_bahan, stok_sistem, stok_fisik, selisih, keterangan, id_pengguna) VALUES
('2026-12-16', 1, 1520.00, 1500.00, -20.00, 'Penyusutan kalibrasi grinder pagi', 1),
('2026-12-16', 5, 200.00, 180.00, -20.00, 'Tumpah saat pengemasan', 1);
