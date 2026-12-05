package config;

import java.sql.Connection;
import java.sql.SQLException;

public class TesKoneksi {
    public static void main(String[] args) {
        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Koneksi ke database petcare berhasil!");
            } else {
                System.out.println("Koneksi ke database gagal.");
            }
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
            System.out.println("Periksa MySQL, nama database, username, dan password MySQL.");
        }
    }
}
