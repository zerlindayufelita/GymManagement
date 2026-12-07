package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.Absensi;

public class AbsensiDAO {
    public List<Absensi> getAllAbsensi() throws SQLException {

        List<Absensi> listAbsensi = new ArrayList<>();

        String sql = "SELECT * FROM absensi";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Absensi absensi = new Absensi(
                        rs.getInt("id_absensi"),
                        rs.getInt("id_member"),
                        rs.getDate("tanggal_absensi"),
                        rs.getTime("jam_masuk"));

                listAbsensi.add(absensi);
            }
        }

        return listAbsensi;
    }

    public boolean insertAbsensi(Absensi absensi) throws SQLException {

        String sql = "INSERT INTO absensi "
                + "(id_member, tanggal_absensi, jam_masuk) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, absensi.getIdMember());
            ps.setDate(2, absensi.getTanggalAbsensi());
            ps.setTime(3, absensi.getJamMasuk());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateAbsensi(Absensi absensi) throws SQLException {
        String sql = "UPDATE absensi SET "
                + "id_member = ?, "
                + "tanggal_absensi = ?, "
                + "jam_masuk = ? "
                + "WHERE id_absensi = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, absensi.getIdMember());
            ps.setDate(2, absensi.getTanggalAbsensi());
            ps.setTime(3, absensi.getJamMasuk());
            ps.setInt(4, absensi.getIdAbsensi());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteAbsensi(int idAbsensi) throws SQLException {
        String sql = "DELETE FROM absensi WHERE id_absensi = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAbsensi);
            return ps.executeUpdate() > 0;

        }
    }
}