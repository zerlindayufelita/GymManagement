
package view;

import dao.DashboardDAO;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {

    private static final Color LATAR = new Color(0xF9F9FB);

    private final JLabel[] angka = new JLabel[5];
    private final DashboardDAO dao = new DashboardDAO();

    private final DefaultTableModel modelAktivitas = new DefaultTableModel(
            new String[] { "Jenis", "Keterangan", "Waktu" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabelAktivitas = new JTable(modelAktivitas);
    private final GrafikPendapatan grafik = new GrafikPendapatan();

    public DashboardPanel(String nama) {

        setLayout(new BorderLayout(0, 20));
        setBackground(LATAR);
        setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));

        // Header
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);

        header.add(label("Dashboard Admin", Font.BOLD, 28));
        header.add(label("Selamat datang, " + nama + "!", Font.PLAIN, 16));

        add(header, BorderLayout.NORTH);

        // Kartu statistik
        String[] judul = {
                "Total Member",
                "Membership Aktif",
                "Member Expired",
                "Belum Berlangganan",
                "Pendapatan Bulan Ini"
        };

        int[] warna = { 0xD1E2FB, 0xD8F7EA, 0xF6CECF, 0xFDEFC8, 0xE4D9FB };

        JPanel kartu = new JPanel(new GridLayout(1, 5, 12, 0));
        kartu.setOpaque(false);

        for (int i = 0; i < 5; i++) {
            angka[i] = label("-", Font.BOLD, 22);
            kartu.add(buatKartu(judul[i], angka[i], new Color(warna[i])));
        }

        // Bagian grafik dan aktivitas
        JPanel bawah = new JPanel(new GridLayout(1, 2, 16, 0));
        bawah.setOpaque(false);

        JPanel panelGrafik = buatPanel("Pendapatan 6 Bulan Terakhir");
        panelGrafik.add(grafik, BorderLayout.CENTER);

        JPanel panelAktivitas = buatPanel("Aktivitas Terbaru");

        tabelAktivitas.setRowHeight(28);
        tabelAktivitas.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabelAktivitas.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12));

        panelAktivitas.add(
                new JScrollPane(tabelAktivitas),
                BorderLayout.CENTER);

        bawah.add(panelGrafik);
        bawah.add(panelAktivitas);

        // Susunan tengah
        JPanel tengah = new JPanel(new BorderLayout(0, 20));
        tengah.setOpaque(false);

        tengah.add(kartu, BorderLayout.NORTH);
        tengah.add(bawah, BorderLayout.CENTER);

        add(tengah, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {

        try {
            // Mengambil ringkasan
            long[] data = dao.getRingkasan();

            angka[0].setText(String.valueOf(data[0]));
            angka[1].setText(String.valueOf(data[1]));
            angka[2].setText(String.valueOf(data[2]));
            angka[3].setText(String.valueOf(data[3]));

            NumberFormat rupiah = NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID"));

            angka[4].setText(rupiah.format(data[4]));

            // Mengambil data grafik
            grafik.setData(dao.getPendapatan6Bulan());

            // Mengambil aktivitas terbaru
            modelAktivitas.setRowCount(0);

            List<String[]> aktivitas = dao.getAktivitasTerbaru();

            for (String[] item : aktivitas) {
                modelAktivitas.addRow(item);
            }

        } catch (SQLException e) {
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat dashboard: " + e.getMessage());
        }
    }

    private JPanel buatKartu(
            String judul, JLabel nilai, Color warna) {

        JPanel card = new JPanel(new GridLayout(2, 1)) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(warna);
                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 24, 24);

                g2.dispose();
            }
        };

        card.setOpaque(false);
        card.setPreferredSize(new Dimension(160, 130));
        card.setBorder(
                BorderFactory.createEmptyBorder(20, 8, 20, 8));

        JLabel teksJudul = label(judul, Font.PLAIN, 14);
        teksJudul.setHorizontalAlignment(SwingConstants.CENTER);

        nilai.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(teksJudul);
        card.add(nilai);

        return card;
    }

    private JPanel buatPanel(String judul) {

        JPanel panel = new JPanel(new BorderLayout(0, 12));

        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(0xE5E7EB)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        panel.add(
                label(judul, Font.BOLD, 16),
                BorderLayout.NORTH);

        return panel;
    }

    private JLabel label(String teks, int gaya, int ukuran) {

        JLabel l = new JLabel(teks);
        l.setFont(new Font("SansSerif", gaya, ukuran));

        return l;
    }

    // Grafik batang pendapatan
    private class GrafikPendapatan extends JPanel {

        private List<Object[]> data;

        public GrafikPendapatan() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(400, 280));
        }

        public void setData(List<Object[]> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (data == null || data.isEmpty()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            double maksimum = 0;

            for (Object[] item : data) {
                maksimum = Math.max(
                        maksimum, (double) item[1]);
            }

            if (maksimum == 0) {
                maksimum = 1;
            }

            int kiri = 45;
            int bawah = getHeight() - 40;
            int atas = 20;
            int tinggi = bawah - atas;

            int lebar = getWidth() - kiri - 20;
            int jarak = lebar / data.size();
            int lebarBar = Math.min(35, jarak / 2);

            g2.setColor(new Color(0xD1D5DB));
            g2.drawLine(kiri, atas, kiri, bawah);
            g2.drawLine(kiri, bawah, getWidth() - 15, bawah);

            for (int i = 0; i < data.size(); i++) {

                String bulan = (String) data.get(i)[0];
                double nilai = (double) data.get(i)[1];

                int tinggiBar = (int) (nilai / maksimum * (tinggi - 15));

                int x = kiri + (i * jarak)
                        + (jarak - lebarBar) / 2;

                int y = bawah - tinggiBar;

                g2.setColor(new Color(0x477CC8));
                g2.fillRoundRect(
                        x, y, lebarBar, tinggiBar, 8, 8);

                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));

                g2.drawString(
                        bulan, x, bawah + 20);
            }

            g2.dispose();
        }
    }
}
