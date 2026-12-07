package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import java.util.List;
import model.Member;
import model.Absensi;
import controller.AbsensiController;
import java.time.LocalDate;
import java.time.LocalTime;
import java.sql.Date;
import java.sql.Time;

public class AbsensiPanel extends JPanel {

    // Komponen form
    private JComboBox<Member> cmbMember;

    // Komponen tabel
    private JTable tableAbsensi;
    private DefaultTableModel tableModel;

    // Tombol
    private JButton btnTambah;
    private JButton btnEdit;
    private JButton btnHapus;

    // Controller
    private AbsensiController absensiController;

    public AbsensiPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        absensiController = new AbsensiController(this);

        initComponents();
        absensiController.getAllMember();
        absensiController.getAllAbsensi();
        btnEdit.addActionListener(e -> editAbsensi());
        btnHapus.addActionListener(e -> hapusAbsensi());

    }

    private void initComponents() {

        // Judul halaman
        JLabel lblJudul = new JLabel("Data Absensi Member");
        lblJudul.setFont(new Font("Arial", Font.BOLD, 22));

        // Panel judul
        JPanel panelJudul = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelJudul.add(lblJudul);

        add(panelJudul, BorderLayout.NORTH);

        // Panel form
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 10, 10));

        cmbMember = new JComboBox<>();

        // Komponen form
        panelForm.add(new JLabel("Nama Member"));
        panelForm.add(cmbMember);

        // Bungkus form agar ukurannya tidak ikut meregang
        JPanel panelFormWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelFormWrapper.add(panelForm);

        add(panelFormWrapper, BorderLayout.WEST);

        // Model tabel
        String[] kolom = {
                "ID Absensi",
                "ID Member",
                "Tanggal Absensi",
                "Jam Masuk"
        };

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Tabel
        tableAbsensi = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableAbsensi);

        add(scrollPane, BorderLayout.CENTER);

        // Panel tombol
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));

        btnTambah = new JButton("Tambah");
        btnEdit = new JButton("Edit");
        btnHapus = new JButton("Hapus");

        panelTombol.add(btnTambah);
        panelTombol.add(btnEdit);
        panelTombol.add(btnHapus);

        add(panelTombol, BorderLayout.SOUTH);
        btnTambah.addActionListener(e -> tambahAbsensi());
    }

    public void displayMember(List<Member> listMember) {
        cmbMember.removeAllItems();

        for (Member member : listMember) {
            cmbMember.addItem(member);
        }
    }

    public void displayAbsensi(List<Absensi> listAbsensi) {

        tableModel.setRowCount(0);

        for (Absensi absensi : listAbsensi) {

            Object[] row = {
                    absensi.getIdAbsensi(),
                    absensi.getIdMember(),
                    absensi.getTanggalAbsensi(),
                    absensi.getJamMasuk()
            };

            tableModel.addRow(row);
        }
    }

    private void tambahAbsensi() {
        Member member = (Member) cmbMember.getSelectedItem();

        if (member == null) {
            JOptionPane.showMessageDialog(this, "Pilih member terlebih dahulu!");
            return;
        }

        Date tanggal = Date.valueOf(LocalDate.now());
        Time jamMasuk = Time.valueOf(LocalTime.now());

        Absensi absensi = new Absensi(
                0,
                member.getIdMember(),
                tanggal,
                jamMasuk);

        absensiController.insertAbsensi(absensi);
    }

    private void editAbsensi() {

        int selectedRow = tableAbsensi.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih data absensi yang ingin diedit!");
            return;
        }

        Member member = (Member) cmbMember.getSelectedItem();

        if (member == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih member terlebih dahulu!");
            return;
        }

        int idAbsensi = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString());

        Date tanggal = Date.valueOf(
                tableModel.getValueAt(selectedRow, 2).toString());

        Time jamMasuk = Time.valueOf(
                tableModel.getValueAt(selectedRow, 3).toString());

        Absensi absensi = new Absensi(
                idAbsensi,
                member.getIdMember(),
                tanggal,
                jamMasuk);

        absensiController.updateAbsensi(absensi);
    }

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
