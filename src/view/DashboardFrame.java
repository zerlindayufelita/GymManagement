
package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import controller.LoginController;

public class DashboardFrame extends JFrame {

        private CardLayout cardLayout;
        private JPanel contentPanel;

        private PembayaranPanel pembayaranPanel;
        private AbsensiPanel absensiPanel;
        private DashboardPanel dashboardPanel;

        private JButton tombolAktif;

        // Warna tema
        private final Color NAVY = new Color(23, 59, 103);

        private final Color BIRU = new Color(40, 120, 200);

        private final Color HOVER = new Color(52, 91, 139);

        private final Color MERAH = new Color(190, 65, 65);

        public DashboardFrame(String username) {

                setTitle("Gym Management - Dashboard");
                setSize(1200, 800);
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                setLocationRelativeTo(null);

                setLayout(new BorderLayout());

                // =========================
                // SIDEBAR
                // =========================

                JPanel sidebar = new JPanel();

                sidebar.setLayout(new GridLayout(6, 1, 0, 10));

                sidebar.setBackground(NAVY);

                sidebar.setPreferredSize(
                                new Dimension(200, 0));

                sidebar.setBorder(
                                BorderFactory.createEmptyBorder(
                                                20, 12, 20, 12));

                JButton dashboardButton = buatTombol("Dashboard");

                JButton memberButton = buatTombol("Member");

                JButton paketButton = buatTombol("Paket");

                JButton pembayaranButton = buatTombol("Pembayaran");

                JButton absensiButton = buatTombol("Absensi");

                JButton logoutButton = buatTombol("Logout");

                logoutButton.setBackground(MERAH);

                sidebar.add(dashboardButton);
                sidebar.add(memberButton);
                sidebar.add(paketButton);
                sidebar.add(pembayaranButton);
                sidebar.add(absensiButton);
                sidebar.add(logoutButton);

                // =========================
                // CONTENT
                // =========================

                cardLayout = new CardLayout();

                contentPanel = new JPanel(cardLayout);

                dashboardPanel = new DashboardPanel(username);

                contentPanel.add(
                                dashboardPanel, "Dashboard");

                contentPanel.add(
                                new MemberPanel(), "Member");

                contentPanel.add(
                                new PaketPanel(), "Paket");

                pembayaranPanel = new PembayaranPanel();

                contentPanel.add(
                                pembayaranPanel, "Pembayaran");

                absensiPanel = new AbsensiPanel();

                contentPanel.add(
                                absensiPanel, "Absensi");

                // =========================
                // MENU ACTIONS
                // =========================

                dashboardButton.addActionListener(e -> {
                        aktifkanTombol(dashboardButton);
                        showPage("Dashboard");
                });

                memberButton.addActionListener(e -> {
                        aktifkanTombol(memberButton);
                        showPage("Member");
                });

                paketButton.addActionListener(e -> {
                        aktifkanTombol(paketButton);
                        showPage("Paket");
                });

                pembayaranButton.addActionListener(e -> {
                        aktifkanTombol(pembayaranButton);
                        showPage("Pembayaran");
                });

                absensiButton.addActionListener(e -> {
                        aktifkanTombol(absensiButton);
                        showPage("Absensi");
                });

                // =========================
                // LOGOUT
                // =========================

                logoutButton.addActionListener(e -> {

                        int confirm = JOptionPane.showConfirmDialog(
                                        this,
                                        "Apakah kamu yakin ingin logout?",
                                        "Konfirmasi Logout",
                                        JOptionPane.YES_NO_OPTION);

                        if (confirm == JOptionPane.YES_OPTION) {

                                dispose();

                                LoginFrame login = new LoginFrame();

                                new LoginController(login);

                                login.setVisible(true);
                        }
                });

                add(sidebar, BorderLayout.WEST);
                add(contentPanel, BorderLayout.CENTER);

                // Halaman awal
                aktifkanTombol(dashboardButton);

        }

        // Membuat tombol sidebar
        private JButton buatTombol(String teks) {

                JButton button = new JButton(teks);

                button.setFont(
                                new Font("SansSerif", Font.BOLD, 14));

                button.setForeground(Color.WHITE);
                button.setBackground(NAVY);

                button.setFocusPainted(false);
                button.setBorderPainted(false);
                button.setOpaque(true);

                button.setCursor(
                                new Cursor(Cursor.HAND_CURSOR));

                button.setHorizontalAlignment(
                                SwingConstants.LEFT);

                button.setBorder(
                                BorderFactory.createEmptyBorder(
                                                0, 20, 0, 10));

                // Efek hover
                button.addMouseListener(new MouseAdapter() {

                        @Override
                        public void mouseEntered(MouseEvent e) {

                                if (button != tombolAktif &&
                                                !button.getText().equals("Logout")) {

                                        button.setBackground(HOVER);
                                }
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {

                                if (button != tombolAktif &&
                                                !button.getText().equals("Logout")) {

                                        button.setBackground(NAVY);
                                }
                        }
                });

                return button;
        }

        // Mengatur tombol yang sedang aktif
        private void aktifkanTombol(JButton button) {

                if (tombolAktif != null) {

                        tombolAktif.setBackground(NAVY);
                }

                tombolAktif = button;

                tombolAktif.setBackground(BIRU);
        }

        // Berpindah halaman
        private void showPage(String page) {

                if (page.equals("Dashboard")) {

                        dashboardPanel.refreshData();

                } else if (page.equals("Pembayaran")) {

                        pembayaranPanel.refreshData();

                } else if (page.equals("Absensi")) {

                        absensiPanel.refreshData();
                }

                cardLayout.show(contentPanel, page);
        }
}
