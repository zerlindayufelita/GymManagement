package view;

import dao.PembayaranDAO;
import dao.MemberDAO;
import dao.PaketDAO;

import model.Pembayaran;
import model.Member;
import model.GymPackage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class PembayaranPanel extends JPanel {

    private PembayaranDAO pembayaranDAO;
    private MemberDAO memberDAO;
    private PaketDAO paketDAO;

    private JTable tabelPembayaran;
    private DefaultTableModel modelTabel;

    private JComboBox<Member> cmbMember;
    private JComboBox<GymPackage> cmbPaket;
    private JTextField txtTanggal;
    private JTextField txtJumlah;
    private JComboBox<String> cmbMetode;
    private JComboBox<String> cmbStatus;

    public void refreshData() {
        muatPilihan();
        tampilkanData();
    }

    public PembayaranPanel() {

        pembayaranDAO = new PembayaranDAO();
        memberDAO = new MemberDAO();
        paketDAO = new PaketDAO();

        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel("Manajemen Pembayaran");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 5, 10));

        add(judul, BorderLayout.NORTH);

        String[] kolom = {
                "ID Pembayaran",
                "Nama Member",
                "Nama Paket",
                "Tanggal Pembayaran",
                "Jumlah Bayar",
                "Metode Pembayaran",
                "Status",
                "ID Member",
                "ID Paket"
        };
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPembayaran = new JTable(modelTabel);
        tabelPembayaran.removeColumn(tabelPembayaran.getColumnModel().getColumn(8));
        tabelPembayaran.removeColumn(tabelPembayaran.getColumnModel().getColumn(7));
        tabelPembayaran.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(tabelPembayaran), BorderLayout.CENTER);

        // FORM PEMBAYARAN
        JPanel panelForm = new JPanel(new GridLayout(6, 2, 8, 8));
        panelForm.setBorder(
                BorderFactory.createTitledBorder("Form Pembayaran"));

        cmbMember = new JComboBox<>();
        cmbPaket = new JComboBox<>();

        txtTanggal = new JTextField();
        txtTanggal.setEditable(false);

        txtJumlah = new JTextField();
        txtJumlah.setEditable(false);

        cmbMetode = new JComboBox<>(
                new String[] { "Tunai", "Transfer", "QRIS" });

        cmbStatus = new JComboBox<>(
                new String[] { "Lunas", "Belum Lunas" });

        // Menampilkan nama member pada dropdown
        cmbMember.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Member) {
                    setText(((Member) value).getNama());
                }

                return this;
            }
        });

        // Menampilkan nama paket pada dropdown
        cmbPaket.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof GymPackage) {
                    setText(((GymPackage) value).getNamaPaket());
                }

                return this;
            }
        });

        panelForm.add(new JLabel("Nama Member"));
        panelForm.add(cmbMember);

        panelForm.add(new JLabel("Paket Gym"));
        panelForm.add(cmbPaket);

        panelForm.add(new JLabel("Tanggal Pembayaran"));
        panelForm.add(txtTanggal);

        panelForm.add(new JLabel("Jumlah Bayar"));
        panelForm.add(txtJumlah);

        panelForm.add(new JLabel("Metode Pembayaran"));
        panelForm.add(cmbMetode);

        panelForm.add(new JLabel("Status Pembayaran"));
        panelForm.add(cmbStatus);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnBersih = new JButton("Bersihkan");

        JPanel panelTombol = new JPanel();

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnRefresh);
        panelTombol.add(btnBersih);

        JPanel panelBawah = new JPanel(new BorderLayout(5, 5));
        panelBawah.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 10, 10));

        panelBawah.add(panelForm, BorderLayout.CENTER);
        panelBawah.add(panelTombol, BorderLayout.SOUTH);

        add(panelBawah, BorderLayout.SOUTH);

        // EVENT
        cmbPaket.addActionListener(e -> isiHargaPaket());

        btnTambah.addActionListener(e -> tambahData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnRefresh.addActionListener(e -> refreshData());
        btnBersih.addActionListener(e -> bersihkanForm());

        tabelPembayaran.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()
                            && tabelPembayaran.getSelectedRow() != -1) {
                        pilihData();
                    }
                });

        muatPilihan();
        tampilkanData();
        bersihkanForm();
    }

    // MENGAMBIL DATA MEMBER DAN PAKET DARI DATABASE
    private void muatPilihan() {

        try {
            cmbMember.removeAllItems();

            cmbPaket.removeAllItems();

            List<Member> listMember = memberDAO.getMemberAktif();

            for (Member m : listMember) {
                cmbMember.addItem(m);
            }

            List<GymPackage> listPaket = paketDAO.getPaketAktif();

            for (GymPackage p : listPaket) {
                cmbPaket.addItem(p);
            }

            isiHargaPaket();

        } catch (SQLException e) {
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data member dan paket!");
        }
    }

    // HARGA OTOMATIS MENGIKUTI PAKET
    private void isiHargaPaket() {

        GymPackage paket = (GymPackage) cmbPaket.getSelectedItem();

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(
                Locale.of("id", "ID"));
    }

    // MENAMPILKAN DATA PEMBAYARAN
    private void tampilkanData() {

        modelTabel.setRowCount(0);

        List<Pembayaran> data = pembayaranDAO.getAllPembayaran();

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(
                Locale.of("id", "ID"));
        rupiah.setMaximumFractionDigits(0);

        for (Pembayaran p : data) {
            modelTabel.addRow(new Object[] {
                    p.getIdPembayaran(),
                    p.getNamaMember(),
                    p.getNamaPaket(),
                    p.getTanggalPembayaran(),
                    rupiah.format(p.getJumlahBayar()),
                    p.getMetodePembayaran(),
                    p.getStatusPembayaran(),
                    p.getIdMember(),
                    p.getIdPaket()
            });
        }
    }

    // MENGAMBIL INPUT FORM
    private Pembayaran ambilInput(int id) {

        Member member = (Member) cmbMember.getSelectedItem();
        GymPackage paket = (GymPackage) cmbPaket.getSelectedItem();

        if (member == null || paket == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih member dan paket terlebih dahulu!");
            return null;
        }

        Date tanggal = Date.valueOf(txtTanggal.getText());
        double jumlah = paket.getHarga();
        String metode = cmbMetode.getSelectedItem().toString();
        String status = cmbStatus.getSelectedItem().toString();

        return new Pembayaran(
                id,
                member.getIdMember(),
                paket.getIdPaket(),
                tanggal,
                jumlah,
                metode,
                status);
    }

    // TAMBAH PEMBAYARAN
    private void tambahData() {

        try {
            Pembayaran p = ambilInput(0);
            if (p == null) {
                return; // pesan sudah ditampilkan di ambilInput
            }

            if (pembayaranDAO.tambahPembayaran(p)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran berhasil ditambahkan!");
                tampilkanData();
                bersihkanForm();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menambahkan pembayaran!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Terjadi kesalahan saat menambahkan pembayaran!");
        }
    }

    // MEMILIH DATA PADA TABEL
    private void pilihData() {

        int row = tabelPembayaran.getSelectedRow();

        int idMember = Integer.parseInt(
                modelTabel.getValueAt(row, 7).toString());

        int idPaket = Integer.parseInt(
                modelTabel.getValueAt(row, 8).toString());

        for (int i = 0; i < cmbMember.getItemCount(); i++) {
            if (cmbMember.getItemAt(i).getIdMember() == idMember) {
                cmbMember.setSelectedIndex(i);
                break;
            }
        }

        for (int i = 0; i < cmbPaket.getItemCount(); i++) {
            if (cmbPaket.getItemAt(i).getIdPaket() == idPaket) {
                cmbPaket.setSelectedIndex(i);
                break;
            }
        }

        txtTanggal.setText(
                modelTabel.getValueAt(row, 3).toString());

        txtJumlah.setText(
                modelTabel.getValueAt(row, 4).toString());

        cmbMetode.setSelectedItem(
                modelTabel.getValueAt(row, 5).toString());

        cmbStatus.setSelectedItem(
                modelTabel.getValueAt(row, 6).toString());
    }

    // UBAH PEMBAYARAN
    private void ubahData() {

        int row = tabelPembayaran.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih pembayaran yang ingin diubah!");
            return;
        }

        try {
            int id = Integer.parseInt(
                    modelTabel.getValueAt(row, 0).toString());

            Pembayaran p = ambilInput(id);

            if (pembayaranDAO.updatePembayaran(p)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran berhasil diubah!");

                tampilkanData();
                bersihkanForm();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal mengubah pembayaran!");
            }

        } catch (Exception e) {
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Periksa kembali data pembayaran!");
        }
    }

    // HAPUS PEMBAYARAN
    private void hapusData() {

        int row = tabelPembayaran.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih pembayaran yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah yakin ingin menghapus pembayaran ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {

            int id = Integer.parseInt(
                    modelTabel.getValueAt(row, 0).toString());

            if (pembayaranDAO.hapusPembayaran(id)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran berhasil dihapus!");

                tampilkanData();
                bersihkanForm();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menghapus pembayaran!");
            }
        }
    }

    // MEMBERSIHKAN FORM
    private void bersihkanForm() {

        if (cmbMember.getItemCount() > 0) {
            cmbMember.setSelectedIndex(0);
        }

        if (cmbPaket.getItemCount() > 0) {
            cmbPaket.setSelectedIndex(0);
        }

        txtTanggal.setText(
                Date.valueOf(LocalDate.now()).toString());

        isiHargaPaket();

        cmbMetode.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);

        tabelPembayaran.clearSelection();
    }
}
