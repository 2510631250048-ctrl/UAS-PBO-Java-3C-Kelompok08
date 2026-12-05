package dao;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDAO {

    public boolean cekLogin(String username, String password) throws SQLException {
        String sql =
            "SELECT id_admin FROM admin " +
            "WHERE username = ? AND password = SHA2(?, 256)";

        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn == null) {
                throw new SQLException(
                    "Koneksi database gagal. Periksa MySQL dan konfigurasi Koneksi.java."
                );
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    // kalau ada 1 baris yang cocok berarti login berhasil
                    return rs.next();
                }
            }
        }
    }
}
