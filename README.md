# Aplikasi POS (Point of Sale) untuk Fashion Preloved

Aplikasi desktop ini dirancang untuk mengelola penjualan dan inventaris di toko fashion preloved (bekas). Dibangun dengan arsitektur yang bersih dan teknologi Java modern.

## Teknologi yang Digunakan

*   **Bahasa & Framework:** Java 17, Spring Framework 5 (tanpa Spring Boot)
*   **Database:** Hibernate 5.6 (JPA), MySQL 8, HikariCP (Connection Pooling)
*   **Antarmuka (UI):** Java Swing dengan tema modern FlatLaf
*   **Build Tool:** Apache Maven

---

## Cara Menjalankan Program

Ikuti langkah-langkah berikut untuk menjalankan aplikasi di komputer Anda.

### 1. Prasyarat

Pastikan Anda sudah menginstal perangkat lunak berikut:

*   **Java JDK 17** (atau versi yang lebih baru).
*   **Apache Maven 3.8** (atau versi yang lebih baru).
*   **Server Database MySQL 8**.

### 2. Persiapan Database

Aplikasi ini memerlukan database bernama `pos_preloved`.

1.  **Nyalakan server MySQL** Anda.
2.  **Buat database** dengan menjalankan skrip yang sudah disediakan. Buka terminal atau Command Prompt, arahkan ke direktori proyek, lalu jalankan perintah berikut:

    ```bash
    mysql -u root -p < sql/schema.sql
    ```

    *Catatan: Perintah ini akan meminta password user `root` MySQL Anda. Skrip ini akan membuat database `pos_preloved` beserta semua tabel yang dibutuhkan.*

### 3. Konfigurasi Aplikasi

Selanjutnya, sesuaikan konfigurasi koneksi database.

1.  Salin file contoh konfigurasi:

    ```bash
    cp src/main/resources/db.properties.example src/main/resources/db.properties
    ```

    Jika menggunakan Windows PowerShell:

    ```powershell
    Copy-Item src/main/resources/db.properties.example src/main/resources/db.properties
    ```

2.  Buka file `src/main/resources/db.properties`.
3.  Ubah baris `db.password` sesuai dengan password MySQL Anda. Contoh:

    ```properties
    # Ganti nilainya sesuai dengan password MySQL di komputer Anda
    db.username=root
    db.password=password_mysql_anda
    ```

### 4. Build dan Jalankan Aplikasi

Setelah konfigurasi selesai, Anda siap untuk menjalankan aplikasi.

1.  **Build Aplikasi (Compile)**
    Buka terminal di direktori utama proyek, lalu jalankan perintah Maven berikut untuk meng-compile kode dan mengemasnya menjadi satu file JAR.

    ```bash
    mvn clean package
    ```

2.  **Jalankan Aplikasi**
    Setelah proses build selesai, jalankan aplikasi dengan perintah berikut:

    ```bash
    java -jar target/pos-preloved-desktop-1.0.0-SNAPSHOT.jar
    ```

    Jendela login aplikasi akan muncul di layar Anda.

### 5. Build Release (Untuk Distribusi/Deploy)

Untuk membuat artifact release (tanpa suffix `-SNAPSHOT`), jalankan:

```bash
mvn -Drevision=1.0.0 -DskipTests clean package
```

Jika menggunakan Windows PowerShell, gunakan versi dengan quote:

```powershell
mvn "-Drevision=1.0.0" "-DskipTests" clean package
```

Hasil build release akan tersedia di:

```text
target/pos-preloved-desktop-1.0.0.jar
```

Jalankan artifact release:

```bash
java -jar target/pos-preloved-desktop-1.0.0.jar
```

### Penggunaan Pertama Kali

Jika ini adalah pertama kalinya Anda menjalankan aplikasi, database pengguna akan kosong. Sebuah tombol **"Buat Akun Owner (Pertama Kali)"** akan muncul di halaman login. Klik tombol tersebut untuk membuat akun administrator pertama Anda.

---

## Fitur Utama

*   **Manajemen Item:** Tambah, lihat, ubah, dan hapus data item fashion (CRUD).
*   **Point of Sale (POS):** Proses transaksi penjualan dengan antarmuka keranjang belanja.
*   **Otentikasi Pengguna:** Sistem login dengan dua peran: `OWNER` dan `STAFF`.
*   **Riwayat Transaksi:** Melihat daftar semua transaksi yang pernah terjadi.
*   **Laporan Penjualan:** Menampilkan rekap penjualan harian.
