package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.Member;

public class MemberDAO {

    // Query dasar: member + tanggal berakhir terjauh dari membership lunas
    private static final String SELECT_MEMBER = "SELECT m.*, b.berlaku_sampai "
            + "FROM member m "
            + "LEFT JOIN ("
            + "SELECT p.id_member, MAX(mp.tanggal_berakhir) AS berlaku_sampai "
            + "FROM member_paket mp "
            + "JOIN pembayaran p ON mp.id_pembayaran = p.id_pembayaran "
            + "WHERE p.status_pembayaran = 'Lunas' "
            + "GROUP BY p.id_member"
            + ") b ON b.id_member = m.id_member ";

    // CREATE: Menambahkan member baru
    public boolean insertMember(Member member) throws SQLException {

        String sql = "INSERT INTO member "
                + "(nama, jenis_kelamin, no_telepon, alamat, tanggal_daftar) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getNama());
            stmt.setString(2, member.getJenisKelamin());
            stmt.setString(3, member.getNoTelepon());
            stmt.setString(4, member.getAlamat());
            stmt.setString(5, member.getTanggalDaftar());

            return stmt.executeUpdate() > 0;
        }
    }

    // UPDATE: Mengedit data member
    public boolean updateMember(Member member) throws SQLException {

        String sql = "UPDATE member SET "
                + "nama = ?, "
                + "jenis_kelamin = ?, "
                + "no_telepon = ?, "
                + "alamat = ? "
                + "WHERE id_member = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getNama());
            stmt.setString(2, member.getJenisKelamin());
            stmt.setString(3, member.getNoTelepon());
            stmt.setString(4, member.getAlamat());
            stmt.setInt(5, member.getIdMember());

            return stmt.executeUpdate() > 0;
        }
    }

    // Helper: ubah satu baris hasil query menjadi objek Member
    private Member mapMember(ResultSet rs) throws SQLException {
        Member member = new Member(
                rs.getInt("id_member"),
                rs.getString("nama"),
                rs.getString("jenis_kelamin"),
                rs.getString("no_telepon"),
                rs.getString("alamat"),
                rs.getString("tanggal_daftar"));
        member.setStatus(rs.getString("status"));
        member.setMasaBerlaku(rs.getString("berlaku_sampai"));
        return member;
    }

    // READ: semua member (Aktif dan Nonaktif), untuk halaman Member
    public List<Member> getAllMember() throws SQLException {

        List<Member> listMember = new ArrayList<>();
        String sql = SELECT_MEMBER + "ORDER BY m.id_member";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                listMember.add(mapMember(rs));
            }
        }
        return listMember;
    }

    // READ: hanya member Aktif, untuk dropdown Pembayaran
    public List<Member> getMemberAktif() throws SQLException {

        List<Member> listMember = new ArrayList<>();
        String sql = SELECT_MEMBER + "WHERE m.status = 'Aktif' ORDER BY m.id_member";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                listMember.add(mapMember(rs));
            }
        }
        return listMember;
    }

    // SEARCH: cari member berdasarkan nama, no telepon, atau ID
    public List<Member> searchMember(String keyword) throws SQLException {

        List<Member> listMember = new ArrayList<>();

        String sql = SELECT_MEMBER
                + "WHERE m.nama LIKE ? "
                + "OR m.no_telepon LIKE ? "
                + "OR CAST(m.id_member AS CHAR) LIKE ? "
                + "ORDER BY m.id_member";

        String pola = "%" + keyword + "%";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pola);
            stmt.setString(2, pola);
            stmt.setString(3, pola);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    listMember.add(mapMember(rs));
                }
            }
        }
        return listMember;
    }

    public boolean nonaktifkanMember(int idMember) throws SQLException {
        String sql = "UPDATE member SET status = 'Nonaktif' WHERE id_member = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMember);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean aktifkanMember(int idMember) throws SQLException {
        String sql = "UPDATE member SET status = 'Aktif' WHERE id_member = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMember);
            return stmt.executeUpdate() > 0;
        }
    }
}