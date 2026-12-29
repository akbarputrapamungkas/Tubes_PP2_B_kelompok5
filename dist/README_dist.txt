Folder dist/ disiapkan untuk file JAR aplikasi yang sudah di-build bersama mysql-connector-j-9.5.0.jar.
Langkah ekspor dari Eclipse:
1. Klik kanan proyek KedaiKopiSK03 -> Export -> Java -> Runnable JAR file.
2. Pilih Launch configuration: Main - KedaiKopiSK03.
3. Export destination: dist/KedaiKopiSK03.jar.
4. Library handling: Package required libraries into generated JAR (atau Copy required libraries).
5. Pastikan folder config/db.properties tersedia di sebelah file JAR saat dijalankan:
   java -jar KedaiKopiSK03.jar
