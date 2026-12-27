
package dao;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardDAO {

    // Mengambil ringkasan Dashboard
    // Urutan: total member, member aktif, member expired, pendapatan bulan ini
    public long[] getRingkasan() throws SQLException {

        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM member), "

                + "(SELECT COUNT(*) FROM member m "
                + "WHERE EXISTS ("
                + "SELECT 1 FROM member_paket mp "
                + "JOIN pembayaran p ON mp.id_pembayaran = p.id_pembayaran "
                + "WHERE p.id_member = m.id_member "
                + "AND mp.tanggal_mulai <= CURRENT_DATE "
                + "AND mp.tanggal_berakhir >= CURRENT_DATE"
                + ")), "

                + "(SELECT COUNT(*) FROM member m "
                + "WHERE EXISTS ("
                + "SELECT 1 FROM member_paket mp "
                + "JOIN pembayaran p ON mp.id_pembayaran = p.id_pembayaran "
                + "WHERE p.id_member = m.id_member "
                + "AND mp.tanggal_berakhir < CURRENT_DATE"
                + ") AND NOT EXISTS ("
                + "SELECT 1 FROM member_paket mp "
                + "JOIN pembayaran p ON mp.id_pembayaran = p.id_pembayaran "
                + "WHERE p.id_member = m.id_member "
                + "AND mp.tanggal_mulai <= CURRENT_DATE "
                + "AND mp.tanggal_berakhir >= CURRENT_DATE"
                + ")), "

                + "(SELECT COALESCE(SUM(jumlah_bayar), 0) "
                + "FROM pembayaran "
                + "WHERE status_pembayaran = 'Lunas' "
                + "AND MONTH(tanggal_pembayaran) = MONTH(CURRENT_DATE) "
                + "AND YEAR(tanggal_pembayaran) = YEAR(CURRENT_DATE))";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new long[] {
                        rs.getLong(1),
                        rs.getLong(2),
                        rs.getLong(3),
                        rs.getLong(4)
                };
            }
        }

        return new long[] { 0, 0, 0, 0 };
    }

    // Mengambil pendapatan 6 bulan terakhir
    public List<Object[]> getPendapatan6Bulan() throws SQLException {

        Map<String, Double> data = new LinkedHashMap<>();

        YearMonth bulanAwal = YearMonth.now().minusMonths(5);
        YearMonth bulanAkhir = YearMonth.now();

        for (int i = 0; i < 6; i++) {
            YearMonth bulan = bulanAwal.plusMonths(i);
            data.put(bulan.toString(), 0.0);
        }

        String sql = "SELECT DATE_FORMAT(tanggal_pembayaran, '%Y-%m') AS bulan, "
                + "SUM(jumlah_bayar) AS total "
                + "FROM pembayaran "
                + "WHERE status_pembayaran = 'Lunas' "
                + "AND tanggal_pembayaran >= ? "
                + "AND tanggal_pembayaran < ? "
                + "GROUP BY DATE_FORMAT(tanggal_pembayaran, '%Y-%m')";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bulanAwal.atDay(1).toString());
            ps.setString(2, bulanAkhir.plusMonths(1).atDay(1).toString());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.put(rs.getString("bulan"), rs.getDouble("total"));
                }
            }
        }

        List<Object[]> hasil = new ArrayList<>();

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            YearMonth bulan = YearMonth.parse(entry.getKey());

            String namaBulan = bulan.format(
                    DateTimeFormatter.ofPattern("MMM"));

            hasil.add(new Object[] {
                    namaBulan,
                    entry.getValue()
            });
        }

        return hasil;
    }

    // Mengambil 10 aktivitas terbaru
    public List<String[]> getAktivitasTerbaru() throws SQLException {

        List<String[]> aktivitas = new ArrayList<>();

        String sql = "SELECT jenis, keterangan, waktu FROM ("

                + "SELECT 'Member Baru' AS jenis, "
                + "nama AS keterangan, "
                + "CAST(tanggal_daftar AS DATETIME) AS waktu "
                + "FROM member "

                + "UNION ALL "

                + "SELECT 'Pembayaran' AS jenis, "
                + "CONCAT(m.nama, ' - ', p.status_pembayaran) AS keterangan, "
                + "CAST(p.tanggal_pembayaran AS DATETIME) AS waktu "
                + "FROM pembayaran p "
                + "JOIN member m ON p.id_member = m.id_member "

                + "UNION ALL "

                + "SELECT 'Absensi' AS jenis, "
                + "CONCAT(m.nama, ' melakukan absensi') AS keterangan, "
                + "CAST(CONCAT(a.tanggal_absensi, ' ', a.jam_masuk) AS DATETIME) AS waktu "
                + "FROM absensi a "
                + "JOIN member_paket mp ON a.id_member_paket = mp.id_member_paket "
                + "JOIN pembayaran p ON mp.id_pembayaran = p.id_pembayaran "
                + "JOIN member m ON p.id_member = m.id_member "

                + ") AS data_aktivitas "
                + "ORDER BY waktu DESC LIMIT 10";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                aktivitas.add(new String[] {
                        rs.getString("jenis"),
                        rs.getString("keterangan"),
                        rs.getString("waktu")
                });
            }
        }

        return aktivitas;
    }
}
