# PetCare — Sistem Informasi Pet Care & Pet Hotel

Proyek Ujian Akhir Semester (UAS) mata kuliah Pemrograman Berorientasi Objek (PBO).

## Identitas Kelompok

| No | Nama | NIM |
|----|------|-----|
| 1 | _(isi nama anggota 1)_ | _(isi NIM)_ |
| 2 | _(isi nama anggota 2)_ | _(isi NIM)_ |
| 3 | _(isi nama anggota 3)_ | _(isi NIM)_ |

**Tema yang dipilih:** Sistem Informasi Pet Care & Pet Hotel

## Deskripsi Aplikasi

PetCare adalah aplikasi desktop berbasis Java Swing untuk membantu admin tempat penitipan dan perawatan hewan peliharaan (pet hotel) mengelola data harian. Aplikasi menerapkan empat pilar PBO (enkapsulasi, inheritance, polimorfisme, abstraksi) dan terhubung ke database lewat JDBC.

### Fitur

- **Login admin** sebelum masuk ke aplikasi.
- **Daftar (Create):** mendaftarkan hewan peliharaan (nama, pemilik, jenis: Kucing / Anjing / Reptil) beserta layanan (Boarding / Grooming) dan lama hari.
- **Lihat dan cari (Read):** data tampil di tabel; tersedia pencarian berdasarkan ID hewan dan tombol Reset Cari.
- **Ubah (Update):** mengubah data penitipan lewat form, dan mengubah status.
- **Hapus (Delete):** menghapus data penitipan dari tabel.
- **Tracking status penitipan:** Check-in, Perawatan, Check-out.
- **Hitung tagihan:** otomatis berdasarkan jenis hewan, layanan, dan lama hari.
- **Kartu statistik:** jumlah hewan per jenis (Kucing, Anjing, Reptil) beserta rincian statusnya.

### Aturan tagihan

| Jenis hewan | Boarding (per hari) | Grooming (sekali layanan) |
|-------------|---------------------|---------------------------|
| Anjing | Rp 70.000 | Rp 100.000 |
| Reptil | Rp 40.000 | Rp 60.000 |
| Kucing | Rp 50.000 | Rp 75.000 |

Boarding = tarif per hari × lama hari. Grooming = tarif tetap (lama hari tidak memengaruhi).

### Rancangan kelas

- `Hewan` (abstract) → `Kucing`, `Anjing`, `Reptil`
- `Layanan` (abstract) → `GroomingService`, `BoardingService`
- `Penitipan` — menghubungkan hewan, layanan, lama hari, status, dan total biaya
- Package: `config` (koneksi database), `dao` (akses data), `gui` (tampilan), `model` (kelas data)

## Kebutuhan Sistem

| Komponen | Keterangan |
|----------|------------|
| Bahasa | Java, JDK 25.0.2 (LTS). File `.jar` di folder `release` dikompilasi dengan target Java 8, sehingga dapat dijalankan di JDK/JRE 8 atau lebih baru (termasuk 17, 21, dan 25) |
| GUI | Java Swing dan AWT |
| Basis Data | MariaDB 10.4.32 (paket XAMPP, kompatibel MySQL), dikelola lewat phpMyAdmin |
| Driver | MySQL Connector/J (`mysql-connector-j-26.10.0.jar`, sudah disertakan di `release/lib/`) |
| IDE | Visual Studio Code |

## Struktur Repositori

```
.
├── README.md
├── src/          # kode sumber Java (package: config, dao, gui, model)
├── database/     # petcare.sql (struktur tabel + data awal)
├── docs/         # laporan akhir (.pdf) + gambar Class Diagram
└── release/      # PetCare.jar + lib/ (library MySQL Connector/J), siap dijalankan
```

## Langkah Menjalankan Program

Ikuti urutan berikut dari Langkah 1 sampai 5.

### Langkah 1 — Pastikan Java terpasang

1. Buka **Command Prompt** (tekan tombol Windows, ketik `cmd`, Enter).
2. Ketik perintah berikut lalu tekan Enter:
   ```
   java -version
   ```
3. Hasil yang benar: muncul tulisan versi Java (misalnya `java version "25.0.2"`). Jika muncul `'java' is not recognized`, pasang JDK terlebih dahulu.

### Langkah 2 — Jalankan database (XAMPP)

1. Buka **XAMPP Control Panel**.
2. Klik **Start** pada baris **MySQL**, dan tunggu sampai berwarna **hijau**.
3. Klik **Start** pada baris **Apache** (dibutuhkan agar phpMyAdmin dapat dibuka).

### Langkah 3 — Buat database dan import data awal

1. Buka browser, ketik alamat berikut (lengkap dengan `http://`):
   ```
   http://localhost/phpmyadmin
   ```
2. Di panel kiri, klik **New**.
3. Pada kolom **Database name**, ketik `petcare` (huruf kecil semua). Pada pilihan collation, pilih `utf8mb4_general_ci`. Klik **Create**.
4. Klik nama database **`petcare`** di panel kiri sampai di bagian atas halaman tertulis `Database: petcare`.
5. Klik tab **Import**.
6. Klik **Choose File**, pilih berkas `database/petcare.sql` dari repositori ini.
7. Gulir ke bawah, klik **Import** (atau **Go**).
8. Hasil yang benar: muncul pesan hijau **"Import has been successfully finished"**, dan di bawah database `petcare` terlihat 4 tabel: `admin`, `hewan`, `layanan`, `penitipan`.

> Database harus dipilih (Langkah 3 butir 4) sebelum import. Jika tidak, akan muncul error `#1046 - No database selected`.

### Langkah 4 — Jalankan aplikasi

1. Buka folder **`release`** di File Explorer. Di dalamnya harus terlihat `PetCare.jar` dan folder `lib`.
2. Klik pada address bar File Explorer (bagian atas yang menampilkan lokasi folder), ketik `cmd`, lalu tekan Enter. Command Prompt akan terbuka tepat di folder tersebut.
3. Ketik perintah berikut lalu tekan Enter:
   ```
   java -jar PetCare.jar
   ```
4. Hasil yang benar: jendela **login** aplikasi PetCare muncul.

> Folder `lib` harus tetap berada di samping `PetCare.jar`, karena driver database dibaca dari folder tersebut.

### Langkah 5 — Login

Gunakan akun admin dari data awal:

| Username | Password |
|----------|----------|
| `Lia` | `123` |

Setelah login, tabel data penitipan, kartu statistik, dan tombol fitur akan tampil. Silakan coba mendaftarkan hewan, mengubah status, menghitung tagihan, mencari berdasarkan ID, dan menghapus data.

## Konfigurasi Koneksi Database

Pengaturan koneksi ada di `src/config/Koneksi.java`:

```java
url      = "jdbc:mysql://localhost:3306/petcare"
username = "root"
password = ""        // kosong (bawaan XAMPP)
```

Sesuaikan jika MySQL/MariaDB di komputer Anda memakai port, username, atau password yang berbeda, lalu build ulang (lihat bagian berikut).

## Build Ulang dari Source (Opsional)

Dari folder utama repositori, buka Command Prompt, lalu jalankan (Windows):

```bat
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp release\lib\mysql-connector-j-26.10.0.jar -d out @sources.txt
java -cp "out;release\lib\mysql-connector-j-26.10.0.jar" gui.LoginFrame
```

Di Linux/macOS gunakan `/` sebagai pemisah folder dan `:` sebagai pemisah classpath (bukan `\` dan `;`).

Titik masuk program (main class) adalah `gui.LoginFrame`. Untuk mengecek koneksi database saja, jalankan kelas `config.TesKoneksi`.

## Pemecahan Masalah

| Gejala | Penyebab dan solusi |
|--------|---------------------|
| `UnsupportedClassVersionError ... class file version` | Versi Java di komputer terlalu lama untuk file `.jar`. Gunakan JDK 8 atau lebih baru, lalu cek `java -version`. |
| `'java' is not recognized` | Java belum terpasang atau belum masuk PATH. Pasang JDK, lalu buka Command Prompt baru. |
| `Unable to access jarfile PetCare.jar` | Command Prompt tidak berada di folder `release`. Ulangi Langkah 4 butir 2. |
| Pesan `Koneksi gagal!` di Command Prompt | MySQL belum menyala (Langkah 2) atau database `petcare` belum di-import (Langkah 3). |
| `ClassNotFoundException: com.mysql...` | Folder `lib` tidak berada di samping `PetCare.jar`. |
| phpMyAdmin error `#1046 - No database selected` | Database `petcare` belum dipilih saat import. Ulangi Langkah 3 mulai butir 4. |
| phpMyAdmin tidak terbuka | Pastikan Apache dan MySQL hijau, dan alamat yang diketik `http://localhost/phpmyadmin`. |
| Login ditolak | Pastikan username `Lia` (huruf L besar) dan password `123`, dan data `admin` sudah ter-import. |
