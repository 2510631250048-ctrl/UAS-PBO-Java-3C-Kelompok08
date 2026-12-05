package dao;

import config.Koneksi;

import model.Hewan;
import model.Kucing;
import model.Anjing;
import model.Reptil;
import model.Layanan;
import model.BoardingService;
import model.GroomingService;
import model.Penitipan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PenitipanDAO {

    // Menyimpan data hewan dan penitipan dalam satu transaksi.
    public void simpanPenitipan(Penitipan p) throws SQLException {
        String sqlHewan =
            "INSERT INTO hewan (id_hewan, nama, pemilik, jenis) VALUES (?, ?, ?, ?)";

        String sqlLayanan =
            "SELECT id_layanan FROM layanan WHERE nama_layanan = ?";

        String sqlPenitipan =
            "INSERT INTO penitipan " +
            "(id_hewan, id_layanan, lama_hari, status, total_biaya) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal. Periksa MySQL dan konfigurasi Koneksi.java.");
            }

            conn.setAutoCommit(false);

            try {
                // 1. Simpan data hewan.
                try (PreparedStatement ps = conn.prepareStatement(sqlHewan)) {
                    ps.setString(1, p.getHewan().getId());
                    ps.setString(2, p.getHewan().getNama());
                    ps.setString(3, p.getHewan().getPemilik());
                    ps.setString(4, p.getHewan().getJenis());
                    ps.executeUpdate();
                }

                // 2. Cari ID layanan berdasarkan nama layanan.
                int idLayanan;
                try (PreparedStatement ps = conn.prepareStatement(sqlLayanan)) {
                    ps.setString(1, p.getLayanan().getNama());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                "Layanan '" + p.getLayanan().getNama()
                                + "' belum tersedia pada tabel layanan."
                            );
                        }
                        idLayanan = rs.getInt("id_layanan");
                    }
                }

                // 3. Simpan data penitipan.
                try (PreparedStatement ps = conn.prepareStatement(sqlPenitipan)) {
                    ps.setString(1, p.getHewan().getId());
                    ps.setInt(2, idLayanan);
                    ps.setInt(3, p.getHari());
                    ps.setString(4, p.getStatus());
                    ps.setDouble(5, p.hitungTagihan());
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Mengambil data dari MySQL untuk ditampilkan kembali pada GUI.
    public ArrayList<Penitipan> ambilSemuaPenitipan() throws SQLException {
        ArrayList<Penitipan> hasil = new ArrayList<Penitipan>();

        String sql =
            "SELECT h.id_hewan, h.nama, h.pemilik, h.jenis, " +
            "l.nama_layanan, p.lama_hari, p.status " +
            "FROM penitipan p " +
            "JOIN hewan h ON p.id_hewan = h.id_hewan " +
            "JOIN layanan l ON p.id_layanan = l.id_layanan " +
            "ORDER BY h.id_hewan";

        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal. Periksa MySQL dan konfigurasi Koneksi.java.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String id = rs.getString("id_hewan");
                    String nama = rs.getString("nama");
                    String pemilik = rs.getString("pemilik");
                    String jenis = rs.getString("jenis");
                    String namaLayanan = rs.getString("nama_layanan");
                    int hari = rs.getInt("lama_hari");
                    String status = rs.getString("status");

                    Hewan hewan;
                    if ("Kucing".equalsIgnoreCase(jenis)) {
                        hewan = new Kucing(id, nama, pemilik);
                    } else if ("Anjing".equalsIgnoreCase(jenis)) {
                        hewan = new Anjing(id, nama, pemilik);
                    } else if ("Reptil".equalsIgnoreCase(jenis)) {
                        hewan = new Reptil(id, nama, pemilik);
                    } else {
                        throw new SQLException("Jenis hewan tidak dikenal: " + jenis);
                    }

                    Layanan layanan;
                    if ("Boarding".equalsIgnoreCase(namaLayanan)) {
                        layanan = new BoardingService();
                    } else if ("Grooming".equalsIgnoreCase(namaLayanan)) {
                        layanan = new GroomingService();
                    } else {
                        throw new SQLException("Jenis layanan tidak dikenal: " + namaLayanan);
                    }

                    Penitipan penitipan = new Penitipan(hewan, layanan, hari);
                    penitipan.setStatus(status);
                    hasil.add(penitipan);
                }
            }
        }

        return hasil;
    }

    // Memperbarui status pada database.
    public void ubahStatus(String idHewan, String statusBaru) throws SQLException {
        String sql = "UPDATE penitipan SET status = ? WHERE id_hewan = ?";

        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, statusBaru);
                ps.setString(2, idHewan);

                int jumlah = ps.executeUpdate();
                if (jumlah == 0) {
                    throw new SQLException("Data penitipan dengan ID " + idHewan + " tidak ditemukan.");
                }
            }
        }
    }

    // Memperbarui seluruh data satu penitipan (nama, pemilik, jenis, layanan,
    // lama hari, dan total biaya). ID hewan dipakai sebagai kunci (WHERE)
    // sehingga tidak ikut diubah. Status tidak diubah di sini (lihat ubahStatus).
    public void ubahDataPenitipan(Penitipan p) throws SQLException {
        String sqlHewan =
            "UPDATE hewan SET nama = ?, pemilik = ?, jenis = ? WHERE id_hewan = ?";

        String sqlLayanan =
            "SELECT id_layanan FROM layanan WHERE nama_layanan = ?";

        String sqlPenitipan =
            "UPDATE penitipan SET id_layanan = ?, lama_hari = ?, total_biaya = ? " +
            "WHERE id_hewan = ?";

        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal.");
            }

            conn.setAutoCommit(false);

            try {
                // 1. Perbarui data hewan.
                try (PreparedStatement ps = conn.prepareStatement(sqlHewan)) {
                    ps.setString(1, p.getHewan().getNama());
                    ps.setString(2, p.getHewan().getPemilik());
                    ps.setString(3, p.getHewan().getJenis());
                    ps.setString(4, p.getHewan().getId());

                    int jumlah = ps.executeUpdate();
                    if (jumlah == 0) {
                        throw new SQLException(
                            "Data hewan dengan ID " + p.getHewan().getId()
                            + " tidak ditemukan."
                        );
                    }
                }

                // 2. Cari ID layanan berdasarkan nama layanan.
                int idLayanan;
                try (PreparedStatement ps = conn.prepareStatement(sqlLayanan)) {
                    ps.setString(1, p.getLayanan().getNama());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                "Layanan '" + p.getLayanan().getNama()
                                + "' belum tersedia pada tabel layanan."
                            );
                        }
                        idLayanan = rs.getInt("id_layanan");
                    }
                }

                // 3. Perbarui data penitipan (total biaya dihitung ulang).
                try (PreparedStatement ps = conn.prepareStatement(sqlPenitipan)) {
                    ps.setInt(1, idLayanan);
                    ps.setInt(2, p.getHari());
                    ps.setDouble(3, p.hitungTagihan());
                    ps.setString(4, p.getHewan().getId());

                    int jumlah = ps.executeUpdate();
                    if (jumlah == 0) {
                        throw new SQLException(
                            "Data penitipan dengan ID " + p.getHewan().getId()
                            + " tidak ditemukan."
                        );
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Menghapus data penitipan terlebih dahulu, lalu data hewannya.
    public void hapusPenitipan(String idHewan) throws SQLException {
        String sqlPenitipan = "DELETE FROM penitipan WHERE id_hewan = ?";
        String sqlHewan = "DELETE FROM hewan WHERE id_hewan = ?";

        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal.");
            }

            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlPenitipan)) {
                    ps.setString(1, idHewan);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlHewan)) {
                    ps.setString(1, idHewan);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}