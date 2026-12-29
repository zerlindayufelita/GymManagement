
package dao;

import database.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;

public class PembayaranDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    // MENAMPILKAN SEMUA PEMBAYARAN
    public List<Pembayaran> getAllPembayaran() {
        List<Pembayaran> data = new ArrayList<>();

        String sql = "SELECT p.*, m.nama AS nama_member, pg.nama_paket "
                + "FROM pembayaran p "
                + "JOIN member m ON p.id_member = m.id_member "
                + "JOIN paket_gym pg ON p.id_paket = pg.id_paket "
                + "ORDER BY p.id_pembayaran DESC";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pembayaran p = new Pembayaran(
                        rs.getInt("id_pembayaran"),
                        rs.getInt("id_member"),
                        rs.getInt("id_paket"),
                        rs.getDate("tanggal_pembayaran"),
                        rs.getDouble("jumlah_bayar"),
                        rs.getString("metode_pembayaran"),
                        rs.getString("status_pembayaran"));

                p.setNamaMember(rs.getString("nama_member"));
                p.setNamaPaket(rs.getString("nama_paket"));

                data.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return data;
    }

    // MENGAMBIL DURASI PAKET
    private int getDurasiPaket(Connection conn, int idPaket)
            throws SQLException {

        String sql = "SELECT durasi FROM paket_gym "
                + "WHERE id_paket = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPaket);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int durasi = rs.getInt("durasi");

                    if (durasi <= 0) {
                        throw new SQLException(
                                "Durasi paket harus lebih dari 0 hari.");
                    }

                    return durasi;
                }
            }
        }

        throw new SQLException("Paket tidak ditemukan.");
    }

    // MEMBUAT MEMBERSHIP DARI PEMBAYARAN LUNAS
    private void buatMembership(
            Connection conn,
            int idPembayaran,
            int idPaket) throws SQLException {

        // Cegah membership ganda
        String cekSql = "SELECT id_member_paket "
                + "FROM member_paket "
                + "WHERE id_pembayaran = ?";

        try (PreparedStatement cek = conn.prepareStatement(cekSql)) {
            cek.setInt(1, idPembayaran);

            try (ResultSet rs = cek.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        int durasi = getDurasiPaket(conn, idPaket);

        LocalDate tanggalMulai = LocalDate.now();
        LocalDate tanggalBerakhir = tanggalMulai.plusMonths(durasi).minusDays(1);

        String sql = "INSERT INTO member_paket "
                + "(id_pembayaran, tanggal_mulai, tanggal_berakhir) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            ps.setDate(2, Date.valueOf(tanggalMulai));
            ps.setDate(3, Date.valueOf(tanggalBerakhir));

            ps.executeUpdate();
        }
    }

    // TAMBAH PEMBAYARAN
    public boolean tambahPembayaran(Pembayaran p) {

        String sql = "INSERT INTO pembayaran "
                + "(id_member, id_paket, tanggal_pembayaran, "
                + "jumlah_bayar, metode_pembayaran, status_pembayaran) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection()) {

            conn.setAutoCommit(false);

            try {
                int idPembayaran;

                try (PreparedStatement ps = conn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, p.getIdMember());
                    ps.setInt(2, p.getIdPaket());
                    ps.setDate(3, p.getTanggalPembayaran());
                    ps.setDouble(4, p.getJumlahBayar());
                    ps.setString(5, p.getMetodePembayaran());
                    ps.setString(6, p.getStatusPembayaran());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "ID pembayaran gagal dibuat.");
                        }

                        idPembayaran = rs.getInt(1);
                    }
                }

                // Jika Lunas, langsung buat membership
                if ("Lunas".equalsIgnoreCase(
                        p.getStatusPembayaran())) {

                    buatMembership(
                            conn,
                            idPembayaran,
                            p.getIdPaket());
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // UBAH PEMBAYARAN
    public boolean updatePembayaran(Pembayaran p) {

        String cekSql = "SELECT id_member, id_paket, status_pembayaran "
                + "FROM pembayaran "
                + "WHERE id_pembayaran = ? FOR UPDATE";

        String updateSql = "UPDATE pembayaran SET "
                + "id_member = ?, id_paket = ?, "
                + "tanggal_pembayaran = ?, jumlah_bayar = ?, "
                + "metode_pembayaran = ?, status_pembayaran = ? "
                + "WHERE id_pembayaran = ?";

        try (Connection conn = getConnection()) {

            conn.setAutoCommit(false);

            try {
                int idMemberLama;
                int idPaketLama;
                String statusLama;

                // Ambil data pembayaran sebelumnya
                try (PreparedStatement ps = conn.prepareStatement(cekSql)) {

                    ps.setInt(1, p.getIdPembayaran());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        idMemberLama = rs.getInt("id_member");
                        idPaketLama = rs.getInt("id_paket");
                        statusLama = rs.getString("status_pembayaran");
                    }
                }

                boolean sudahLunas = "Lunas".equalsIgnoreCase(statusLama);

                boolean akanLunas = "Lunas".equalsIgnoreCase(
                        p.getStatusPembayaran());

                // Pembayaran yang sudah Lunas tidak boleh
                // dikembalikan menjadi Belum Lunas
                if (sudahLunas && !akanLunas) {
                    conn.rollback();
                    return false;
                }

                // Member dan paket tidak boleh diganti
                // setelah pembayaran menghasilkan membership
                if (sudahLunas &&
                        (idMemberLama != p.getIdMember()
                                || idPaketLama != p.getIdPaket())) {

                    conn.rollback();
                    return false;
                }

                // Update data pembayaran
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {

                    ps.setInt(1, p.getIdMember());
                    ps.setInt(2, p.getIdPaket());
                    ps.setDate(3, p.getTanggalPembayaran());
                    ps.setDouble(4, p.getJumlahBayar());
                    ps.setString(5, p.getMetodePembayaran());
                    ps.setString(6, p.getStatusPembayaran());
                    ps.setInt(7, p.getIdPembayaran());

                    ps.executeUpdate();
                }

                // Jika sekarang Lunas, buat membership.
                // Method ini mengecek agar tidak terjadi duplikasi.
                if (akanLunas) {
                    buatMembership(
                            conn,
                            p.getIdPembayaran(),
                            p.getIdPaket());
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // HAPUS PEMBAYARAN
    public boolean hapusPembayaran(int id) {

        String cekSql = "SELECT id_member_paket "
                + "FROM member_paket "
                + "WHERE id_pembayaran = ?";

        String deleteSql = "DELETE FROM pembayaran "
                + "WHERE id_pembayaran = ?";

        try (Connection conn = getConnection()) {

            // Jangan hapus transaksi yang sudah memiliki membership
            try (PreparedStatement cek = conn.prepareStatement(cekSql)) {

                cek.setInt(1, id);

                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {

                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
