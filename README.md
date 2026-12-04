# UAS-PBO-Java-3C-Kelompok08

# Pet Care & Pet Hotel

## Identitas Kelompok

**Nama Kelompok:** Kelompok 8

| No. | Nama Anggota | NPM |
|---|---|---|
| 1 | Shinta Aprilia | 2510631250048 |
| 2 | Kireina Oktaviani | 2510631250066 |

## Deskripsi Aplikasi

Pet Care & Pet Hotel merupakan aplikasi desktop berbasis Java untuk membantu administrator mengelola layanan penitipan dan perawatan hewan peliharaan. Aplikasi ini menyediakan fitur pengelolaan data hewan dan penitipan, pencatatan layanan Boarding dan Grooming, perhitungan biaya, serta pemantauan status penitipan.

## Fitur Utama

- Login administrator.
- Pengelolaan data hewan peliharaan.
- Pengelolaan data penitipan.
- Layanan Boarding dan Grooming.
- Perhitungan total biaya layanan.
- Pembaruan dan pemantauan status penitipan.
- Pencarian dan filter data penitipan.

## Teknologi dan Kebutuhan Sistem

| Komponen | Keterangan |
|---|---|
| Bahasa Pemrograman | Java, JDK 25.0.2 (LTS) |
| GUI | Java Swing dan AWT |
| Basis Data | MariaDB 10.4.32 (paket XAMPP), kompatibel dengan MySQL |
| Pengelolaan Basis Data | phpMyAdmin |
| JDBC Driver | MySQL Connector/J 26.10.0 |
| IDE | Visual Studio Code |

## Akun Login

Gunakan akun berikut untuk masuk ke aplikasi:

| Informasi | Kredensial |
|---|---|
| Username | `Lia` |
| Password | `123` |

## Struktur Repositori

```text
PetCare/
├── README.md
├── src/
│   └── (source code Java beserta struktur package)
├── database/
│   └── petcare.sql
├── docs/
│   ├── Laporan_Akhir.pdf
│   └── Class_Diagram.png
└── release/
    ├── PetCare.jar
    └── lib/
        └── mysql-connector-j-26.10.0.jar
```

## Cara Menjalankan Aplikasi

### 1. Persiapan Database

1. Jalankan XAMPP dan aktifkan layanan MySQL (MariaDB).
2. Buka phpMyAdmin melalui `http://localhost/phpmyadmin`.
3. Buat database dengan nama `petcare`.
4. Pilih database `petcare`, kemudian buka menu **Import**.
5. Pilih file `database/petcare.sql`, lalu jalankan proses import.

### 2. Konfigurasi Koneksi

Pastikan konfigurasi koneksi pada file `src/config/Koneksi.java` sesuai dengan pengaturan MariaDB lokal.

Contoh konfigurasi default:

```java
String url = "jdbc:mysql://localhost:3306/petcare";
String username = "root";
String password = "";
```

Sesuaikan username, password, atau port apabila konfigurasi MariaDB di komputer berbeda.

### 3. Menjalankan Aplikasi

Pastikan MariaDB aktif dan database `petcare` telah berhasil diimpor. Buka terminal pada direktori `release`, kemudian jalankan perintah:

```bash
java -jar PetCare.jar
```

Pastikan library MySQL Connector/J tersedia pada folder `lib` dan dapat diakses oleh aplikasi.
