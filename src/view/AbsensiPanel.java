package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import model.Absensi;
import model.MembershipOption;
import controller.AbsensiController;
import dao.AbsensiDAO;

public class AbsensiPanel extends JPanel {

    private JComboBox<MembershipOption> cmbMembership;

    private JTable tableAbsensi;
    private DefaultTableModel tableModel;

    private JButton btnCheckIn;
    private JButton btnHapus;

    private AbsensiController absensiController;

    public AbsensiPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        absensiController = new AbsensiController(this);

        initComponents();

        absensiController.getMembershipAktif();
        absensiController.getAllAbsensi();

    }

    // REFRESH DATA ABSENSI
    public void refreshData() {
        absensiController.getMembershipAktif();
        absensiController.getAllAbsensi();
    }

    private void initComponents() {

        // JUDUL
        JLabel lblJudul = new JLabel("Data Absensi Member");
        lblJudul.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel panelJudul = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        panelJudul.add(lblJudul);

        add(panelJudul, BorderLayout.NORTH);

        // FORM MEMBERSHIP
        JPanel panelForm = new JPanel();
        panelForm.setLayout(
                new BoxLayout(panelForm, BoxLayout.Y_AXIS));

        JLabel lblMembership = new JLabel("Pilih Membership Aktif");

        cmbMembership = new JComboBox<>();
        cmbMembership.setPreferredSize(new Dimension(280, 30));
        cmbMembership.setMaximumSize(new Dimension(280, 30));

        btnCheckIn = new JButton("Check-in");

        panelForm.add(lblMembership);
        panelForm.add(Box.createVerticalStrut(8));
        panelForm.add(cmbMembership);
        panelForm.add(Box.createVerticalStrut(10));
        panelForm.add(btnCheckIn);

        JPanel panelFormWrapper = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        panelFormWrapper.add(panelForm);

        add(panelFormWrapper, BorderLayout.WEST);

        // TABEL ABSENSI
        String[] kolom = {
                "ID Absensi",
                "Nama Member",
                "Nama Paket",
                "Tanggal Absensi",
                "Jam Masuk"
        };

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableAbsensi = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(tableAbsensi);

        add(scrollPane, BorderLayout.CENTER);

        // TOMBOL
        JPanel panelTombol = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        btnHapus = new JButton("Hapus");

        panelTombol.add(btnHapus);

        add(panelTombol, BorderLayout.SOUTH);

        // EVENT
        btnCheckIn.addActionListener(e -> checkIn());
        btnHapus.addActionListener(e -> hapusAbsensi());
    }

    // MENAMPILKAN MEMBERSHIP AKTIF
    public void displayMembership(
            List<MembershipOption> listMembership) {

        cmbMembership.removeAllItems();

        for (MembershipOption membership : listMembership) {
            cmbMembership.addItem(membership);
        }
    }

    // MENAMPILKAN RIWAYAT ABSENSI
    public void displayAbsensi(List<Absensi> listAbsensi) {

        tableModel.setRowCount(0);

        for (Absensi absensi : listAbsensi) {

            Object[] row = {
                    absensi.getIdAbsensi(),
                    absensi.getNamaMember(),
                    absensi.getNamaPaket(),
                    absensi.getTanggalAbsensi(),
                    absensi.getJamMasuk()
            };

            tableModel.addRow(row);
        }
    }

    // CHECK-IN MEMBER
    private void checkIn() {

        MembershipOption membership = (MembershipOption) cmbMembership.getSelectedItem();

        if (membership == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada membership aktif yang tersedia!");

            return;

        }
        AbsensiDAO dao = new AbsensiDAO();
        if (dao.sudahCheckInHariIni(membership.getIdMemberPaket())) {
            JOptionPane.showMessageDialog(this,
                    membership.getNamaMember() + " sudah check-in hari ini.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Check-in sebagai "
                        + membership.getNamaMember()
                        + " dengan paket "
                        + membership.getNamaPaket()
                        + "?",
                "Konfirmasi Check-in",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {

            absensiController.insertAbsensi(
                    membership.getIdMemberPaket());
        }
    }

    // HAPUS ABSENSI
    private void hapusAbsensi() {

        int selectedRow = tableAbsensi.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih data absensi yang ingin dihapus!");

            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus data absensi ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {

            int idAbsensi = Integer.parseInt(
                    tableModel.getValueAt(selectedRow, 0).toString());

            absensiController.deleteAbsensi(idAbsensi);
        }
    }

}
