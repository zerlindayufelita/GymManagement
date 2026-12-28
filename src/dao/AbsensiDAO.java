
package dao;

import database.DBConnection;
import model.Absensi;
import model.MembershipOption;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AbsensiDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    // MENGAMBIL MEMBERSHIP YANG MASIH AKTIF
    public List<MembershipOption> getMembershipAktif() {

        List<MembershipOption> list = new ArrayList<>();

        String sql = "SELECT mp.id_member_paket, m.nama, "
                + "pg.nama_paket, mp.tanggal_mulai, "
                + "mp.tanggal_berakhir "
                + "FROM member_paket mp "
                + "JOIN pembayaran p "
                + "ON mp.id_pembayaran = p.id_pembayaran "
                + "JOIN member m "
                + "ON p.id_member = m.id_member "
                + "JOIN paket_gym pg "
                + "ON p.id_paket = pg.id_paket "
                + "WHERE p.status_pembayaran = 'Lunas' "
                + "AND m.status = 'Aktif' "
                + "AND CURRENT_DATE BETWEEN "
                + "mp.tanggal_mulai AND mp.tanggal_berakhir "
                + "ORDER BY m.nama";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new MembershipOption(
                        rs.getInt("id_member_paket"),
                        rs.getString("nama"),
                        rs.getString("nama_paket"),
                        rs.getDate("tanggal_mulai"),
                        rs.getDate("tanggal_berakhir")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // MENAMPILKAN RIWAYAT ABSENSI
    public List<Absensi> getAllAbsensi() {

        List<Absensi> list = new ArrayList<>();

        String sql = "SELECT a.id_absensi, a.id_member_paket, "
                + "m.nama, pg.nama_paket, "
                + "a.tanggal_absensi, a.jam_masuk "
                + "FROM absensi a "
                + "JOIN member_paket mp "
                + "ON a.id_member_paket = mp.id_member_paket "
                + "JOIN pembayaran p "
                + "ON mp.id_pembayaran = p.id_pembayaran "
                + "JOIN member m "
                + "ON p.id_member = m.id_member "
                + "JOIN paket_gym pg "
                + "ON p.id_paket = pg.id_paket "
                + "ORDER BY a.id_absensi DESC";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Absensi(
                        rs.getInt("id_absensi"),
                        rs.getInt("id_member_paket"),
                        rs.getString("nama"),
                        rs.getString("nama_paket"),
                        rs.getDate("tanggal_absensi"),
                        rs.getTime("jam_masuk")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // CHECK-IN MEMBER
    public boolean insertAbsensi(int idMemberPaket) {

        String cekSql = "SELECT mp.id_member_paket "
                + "FROM member_paket mp "
                + "JOIN pembayaran p ON mp.id_pembayaran = p.id_pembayaran "
                + "JOIN member m ON p.id_member = m.id_member "
                + "WHERE mp.id_member_paket = ? "
                + "AND p.status_pembayaran = 'Lunas' "
                + "AND m.status = 'Aktif' "
                + "AND CURRENT_DATE BETWEEN "
                + "mp.tanggal_mulai AND mp.tanggal_berakhir";

        String insertSql = "INSERT INTO absensi "
                + "(id_member_paket, tanggal_absensi, jam_masuk) "
                + "VALUES (?, CURRENT_DATE, CURRENT_TIME)";

        try (Connection conn = getConnection()) {

            // Periksa apakah membership masih aktif
            try (PreparedStatement cek = conn.prepareStatement(cekSql)) {

                cek.setInt(1, idMemberPaket);

                try (ResultSet rs = cek.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {

                ps.setInt(1, idMemberPaket);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cek apakah member (pemilik membership ini) sudah check-in hari ini
    public boolean sudahCheckInHariIni(int idMemberPaket) {

        String sql = "SELECT 1 FROM absensi a "
                + "JOIN member_paket mp ON a.id_member_paket = mp.id_member_paket "
                + "JOIN pembayaran p ON mp.id_pembayaran = p.id_pembayaran "
                + "WHERE a.tanggal_absensi = CURRENT_DATE "
                + "AND p.id_member = ("
                + "SELECT p2.id_member FROM member_paket mp2 "
                + "JOIN pembayaran p2 ON mp2.id_pembayaran = p2.id_pembayaran "
                + "WHERE mp2.id_member_paket = ?) "
                + "LIMIT 1";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMemberPaket);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return true; // kalau gagal cek, lebih aman menolak
        }
    }

    // HAPUS ABSENSI
    public boolean deleteAbsensi(int idAbsensi) {

        String sql = "DELETE FROM absensi WHERE id_absensi = ?";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAbsensi);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
