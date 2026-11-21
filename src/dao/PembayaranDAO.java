
package dao;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;

public class PembayaranDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    public List<Pembayaran> getAllPembayaran() {
        List<Pembayaran> data = new ArrayList<>();

        String sql = "SELECT * FROM pembayaran ORDER BY id_pembayaran DESC";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(new Pembayaran(
                        rs.getInt("id_pembayaran"),
                        rs.getInt("id_member"),
                        rs.getInt("id_paket"),
                        rs.getDate("tanggal_pembayaran"),
                        rs.getDouble("jumlah_bayar"),
                        rs.getString("metode_pembayaran"),
                        rs.getString("status_pembayaran")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return data;
    }

    public boolean tambahPembayaran(Pembayaran p) {
        String sql = "INSERT INTO pembayaran "
                + "(id_member, id_paket, tanggal_pembayaran, "
                + "jumlah_bayar, metode_pembayaran, status_pembayaran) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdMember());
            ps.setInt(2, p.getIdPaket());
            ps.setDate(3, p.getTanggalPembayaran());
            ps.setDouble(4, p.getJumlahBayar());
            ps.setString(5, p.getMetodePembayaran());
            ps.setString(6, p.getStatusPembayaran());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePembayaran(Pembayaran p) {
        String sql = "UPDATE pembayaran SET id_member=?, id_paket=?, "
                + "tanggal_pembayaran=?, jumlah_bayar=?, "
                + "metode_pembayaran=?, status_pembayaran=? "
                + "WHERE id_pembayaran=?";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdMember());
            ps.setInt(2, p.getIdPaket());
            ps.setDate(3, p.getTanggalPembayaran());
            ps.setDouble(4, p.getJumlahBayar());
            ps.setString(5, p.getMetodePembayaran());
            ps.setString(6, p.getStatusPembayaran());
            ps.setInt(7, p.getIdPembayaran());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hapusPembayaran(int id) {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
