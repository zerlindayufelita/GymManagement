package view;

import javax.swing.*;

import controller.LoginController;
import java.awt.*;

public class DashboardFrame extends JFrame {

        private CardLayout cardLayout;
        private JPanel contentPanel;
        private PembayaranPanel pembayaranPanel;
        private AbsensiPanel absensiPanel;
        private DashboardPanel dashboardPanel;

        public DashboardFrame(String username) {

                setTitle("Gym Management - Dashboard");
                setSize(1200, 800);
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                setLocationRelativeTo(null);

                // SIDEBAR
                JPanel sidebar = new JPanel();
                sidebar.setLayout(new GridLayout(6, 1, 5, 5));
                sidebar.setPreferredSize(new Dimension(180, 0));

                JButton dashboardButton = new JButton("Dashboard");
                JButton memberButton = new JButton("Member");
                JButton paketButton = new JButton("Paket");
                JButton pembayaranButton = new JButton("Pembayaran");
                JButton absensiButton = new JButton("Absensi");
                JButton logoutButton = new JButton("Logout");

                sidebar.add(dashboardButton);
                sidebar.add(memberButton);
                sidebar.add(paketButton);
                sidebar.add(pembayaranButton);
                sidebar.add(absensiButton);
                sidebar.add(logoutButton);

                // CONTENT
                cardLayout = new CardLayout();
                contentPanel = new JPanel(cardLayout);

                dashboardPanel = new DashboardPanel(username);
                contentPanel.add(dashboardPanel, "Dashboard");
                contentPanel.add(new MemberPanel(), "Member");
                contentPanel.add(new PaketPanel(), "Paket");

                pembayaranPanel = new PembayaranPanel();
                contentPanel.add(pembayaranPanel, "Pembayaran");

                absensiPanel = new AbsensiPanel();
                contentPanel.add(absensiPanel, "Absensi");

                // MENU ACTIONS
                dashboardButton.addActionListener(
                                e -> showPage("Dashboard"));

                memberButton.addActionListener(
                                e -> showPage("Member"));

                paketButton.addActionListener(
                                e -> showPage("Paket"));

                pembayaranButton.addActionListener(
                                e -> showPage("Pembayaran"));

                absensiButton.addActionListener(e -> showPage("Absensi"));

                // LOGOUT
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
        }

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