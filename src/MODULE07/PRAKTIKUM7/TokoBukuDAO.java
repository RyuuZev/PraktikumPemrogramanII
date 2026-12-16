package MODULE07.PRAKTIKUM7;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class TokoBukuDAO {

    @FunctionalInterface
    private interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private <T> ObservableList<T> queryList(String sql, RowMapper<T> mapper) throws SQLException {
        ObservableList<T> list = FXCollections.observableArrayList();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapper.map(rs));
            }
        }
        return list;
    }

    private void executeUpdate(String sql, Object... params) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            stmt.executeUpdate();
        }
    }

    public ObservableList<Pelanggan> getAllPelanggan() throws SQLException {
        return queryList(
                "SELECT pelanggan_id, nama, email, telepon FROM pelanggan ORDER BY pelanggan_id",
                rs -> new Pelanggan(
                        rs.getInt("pelanggan_id"),
                        rs.getString("nama"),
                        rs.getString("email"),
                        rs.getString("telepon")
                )
        );
    }

    public void insertPelanggan(Pelanggan pelanggan) throws SQLException {
        executeUpdate(
                "INSERT INTO pelanggan (nama, email, telepon) VALUES (?, ?, ?)",
                pelanggan.getNama(), pelanggan.getEmail(), pelanggan.getTelepon()
        );
    }

    public void updatePelanggan(Pelanggan pelanggan) throws SQLException {
        executeUpdate(
                "UPDATE pelanggan SET nama = ?, email = ?, telepon = ? WHERE pelanggan_id = ?",
                pelanggan.getNama(), pelanggan.getEmail(), pelanggan.getTelepon(), pelanggan.getPelangganId()
        );
    }

    public void deletePelanggan(int pelangganId) throws SQLException {
        executeUpdate("DELETE FROM pelanggan WHERE pelanggan_id = ?", pelangganId);
    }

    public ObservableList<Buku> getAllBuku() throws SQLException {
        return queryList(
                "SELECT buku_id, judul, penulis, harga, stok FROM buku ORDER BY buku_id",
                rs -> new Buku(
                        rs.getInt("buku_id"),
                        rs.getString("judul"),
                        rs.getString("penulis"),
                        rs.getDouble("harga"),
                        rs.getInt("stok")
                )
        );
    }

    public void insertBuku(Buku buku) throws SQLException {
        executeUpdate(
                "INSERT INTO buku (judul, penulis, harga, stok) VALUES (?, ?, ?, ?)",
                buku.getJudul(), buku.getPenulis(), buku.getHarga(), buku.getStok()
        );
    }

    public void updateBuku(Buku buku) throws SQLException {
        executeUpdate(
                "UPDATE buku SET judul = ?, penulis = ?, harga = ?, stok = ? WHERE buku_id = ?",
                buku.getJudul(), buku.getPenulis(), buku.getHarga(), buku.getStok(), buku.getBukuId()
        );
    }

    public void deleteBuku(int bukuId) throws SQLException {
        executeUpdate("DELETE FROM buku WHERE buku_id = ?", bukuId);
    }

    public ObservableList<Penjualan> getAllPenjualan() throws SQLException {
        String sql = "SELECT p.penjualan_id, p.jumlah, p.total_harga, p.tanggal, "
                + "p.pelanggan_id, p.buku_id, pl.nama AS nama_pelanggan, b.judul AS judul_buku "
                + "FROM penjualan p "
                + "JOIN pelanggan pl ON p.pelanggan_id = pl.pelanggan_id "
                + "JOIN buku b ON p.buku_id = b.buku_id "
                + "ORDER BY p.penjualan_id";
        return queryList(sql, rs -> {
            Date sqlDate = rs.getDate("tanggal");
            LocalDate date = sqlDate != null ? sqlDate.toLocalDate() : null;
            return new Penjualan(
                    rs.getInt("penjualan_id"),
                    rs.getInt("jumlah"),
                    rs.getDouble("total_harga"),
                    date,
                    rs.getInt("pelanggan_id"),
                    rs.getInt("buku_id"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("judul_buku")
            );
        });
    }

    public void insertPenjualan(Penjualan penjualan) throws SQLException {
        executeUpdate(
                "INSERT INTO penjualan (jumlah, total_harga, tanggal, pelanggan_id, buku_id) VALUES (?, ?, ?, ?, ?)",
                penjualan.getJumlah(), penjualan.getTotalHarga(), Date.valueOf(penjualan.getTanggal()),
                penjualan.getPelangganId(), penjualan.getBukuId()
        );
    }

    public void updatePenjualan(Penjualan penjualan) throws SQLException {
        executeUpdate(
                "UPDATE penjualan SET jumlah = ?, total_harga = ?, tanggal = ?, pelanggan_id = ?, buku_id = ? WHERE penjualan_id = ?",
                penjualan.getJumlah(), penjualan.getTotalHarga(), Date.valueOf(penjualan.getTanggal()),
                penjualan.getPelangganId(), penjualan.getBukuId(), penjualan.getPenjualanId()
        );
    }

    public void deletePenjualan(int penjualanId) throws SQLException {
        executeUpdate("DELETE FROM penjualan WHERE penjualan_id = ?", penjualanId);
    }
}
