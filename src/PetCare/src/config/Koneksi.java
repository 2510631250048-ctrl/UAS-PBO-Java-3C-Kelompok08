package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    public static Connection getKoneksi() {
        String url = "jdbc:mysql://localhost:3306/petcare";
        String username = "root";
        String password = "";

        try {
            Connection conn = DriverManager.getConnection(
                url, username, password
            );

            System.out.println("Koneksi berhasil!");
            return conn;

        } catch (SQLException e) {
            System.out.println("Koneksi gagal!");
            System.out.println("Pesan error: " + e.getMessage());
            return null;
        }
    }
}
