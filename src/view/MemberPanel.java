package view;

import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import model.Member;
import controller.MemberController;

public class MemberPanel extends JPanel {

    private JTextField txtNama;
    private JComboBox<String> cmbJenisKelamin;
    private JTextField txtNoTelepon;
    private JTextField txtAlamat;
    private JTextField txtCari;

    private JTable tableMember;
    private DefaultTableModel tableModel;

    private JButton btnTambah;
    private JButton btnEdit;
    private JButton btnNonaktifkan;
    private JButton btnAktifkan;
    private JButton btnClear;
    private JButton btnCari;
    private JButton btnReset;

    private MemberController memberController;

    public MemberPanel() {

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // Judul panel
        JLabel lblJudul = new JLabel("DATA MEMBER GYM");
        lblJudul.setFont(new Font("Arial", Font.BOLD, 24));
        lblJudul.setHorizontalAlignment(SwingConstants.CENTER);

        add(lblJudul, BorderLayout.NORTH);

        // Panel utama
        JPanel panelUtama = new JPanel();
        panelUtama.setLayout(new BoxLayout(panelUtama, BoxLayout.Y_AXIS));
        panelUtama.setBackground(Color.WHITE);

        // Form input
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Member"));

        txtNama = new JTextField();

        cmbJenisKelamin = new JComboBox<>(
                new String[] { "Laki-laki", "Perempuan" });

        txtNoTelepon = new JTextField();
        txtAlamat = new JTextField();

        panelForm.add(new JLabel("Nama Member"));
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Jenis Kelamin"));
        panelForm.add(cmbJenisKelamin);

        panelForm.add(new JLabel("No Telepon"));
        panelForm.add(txtNoTelepon);

        panelForm.add(new JLabel("Alamat"));
        panelForm.add(txtAlamat);

        panelUtama.add(panelForm);

        // Panel tombol
        JPanel panelTombol = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10));

        btnTambah = new JButton("Tambah");
        btnEdit = new JButton("Edit");
        btnNonaktifkan = new JButton("Nonaktifkan");
        btnAktifkan = new JButton("Aktifkan");
        btnClear = new JButton("Clear");

        panelTombol.add(btnTambah);
        panelTombol.add(btnEdit);
        panelTombol.add(btnNonaktifkan);
        panelTombol.add(btnAktifkan);
        panelTombol.add(btnClear);

        panelUtama.add(panelTombol);

        // Tabel member
        String[] kolom = {
                "ID Member",
                "Nama",
                "Jenis Kelamin",
                "No Telepon",
                "Alamat",
                "Tanggal Daftar",
                "Status",
                "Berlaku sampai"
        };

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableMember = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableMember);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Data Member"));

        // Panel pencarian
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelCari.setBackground(Color.WHITE);

        txtCari = new JTextField(25);
        btnCari = new JButton("Cari");
        btnReset = new JButton("Reset");

        panelCari.add(new JLabel("Cari (nama / no telepon / ID):"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnReset);

        panelUtama.add(panelCari);

        panelUtama.add(scrollPane);

        add(panelUtama, BorderLayout.CENTER);

        // Controller
        memberController = new MemberController(this);

        // Event tombol

        btnCari.addActionListener(e -> cariMember());
        txtCari.addActionListener(e -> cariMember()); // tekan Enter di kotak cari
        btnReset.addActionListener(e -> resetPencarian());
        btnTambah.addActionListener(e -> tambahMember());

        btnEdit.addActionListener(e -> editMember());

        btnNonaktifkan.addActionListener(e -> nonaktifkanMember());

        btnAktifkan.addActionListener(e -> aktifkanMember());

        btnClear.addActionListener(e -> clearForm());

        // Event pilih tabel
        tableMember.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihMember();
            }
        });

        // Load data awal
        memberController.loadMember();
    }

    // VALIDASI INPUT
    private boolean validasiInput() {

        String nama = txtNama.getText().trim();
        String noTelepon = txtNoTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();

        // 1. Nama: tidak kosong, minimal 3 karakter
        if (nama.length() < 3) {
            showMessage("Nama minimal 3 huruf.");
            txtNama.requestFocusInWindow();
            return false;
        }

        // 2. Nama: hanya huruf, spasi, titik, atau apostrof
        if (!nama.matches("[\\p{L} .']+")) {
            showMessage("Nama hanya boleh berisi huruf, tidak boleh ada angka.");
            txtNama.requestFocusInWindow();
            return false;
        }

        // 3. Nomor telepon: kosong
        if (noTelepon.isEmpty()) {
            showMessage("Nomor telepon wajib diisi.");
            txtNoTelepon.requestFocusInWindow();
            return false;
        }

        // 4. Nomor telepon: 08 + 8 sampai 11 angka (total 10-13 digit)
        if (!noTelepon.matches("08\\d{8,11}")) {
            showMessage("Nomor telepon harus 10-13 angka dan diawali 08.\n"
                    + "Contoh: 081234567890");
            txtNoTelepon.requestFocusInWindow();
            return false;
        }

        // 5. Alamat
        if (alamat.isEmpty()) {
            showMessage("Alamat wajib diisi.");
            txtAlamat.requestFocusInWindow();
            return false;
        }

        return true;
    }

    // Tambah member
    private void tambahMember() {

        if (!validasiInput()) {
            return;
        }

        Member member = new Member(
                0,
                txtNama.getText().trim(),
                cmbJenisKelamin.getSelectedItem().toString(),
                txtNoTelepon.getText().trim(),
                txtAlamat.getText().trim(),
                LocalDate.now().toString());

        memberController.addMember(member);
    }

    // Edit member
    private void editMember() {

        int selectedRow = tableMember.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Pilih data member yang ingin diedit!");
            return;
        }

        if (!validasiInput()) {
            return;
        }

        int idMember = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString());

        // Ambil tanggal daftar asli dari tabel, bukan tanggal hari ini
        String tanggalDaftar = tableModel.getValueAt(selectedRow, 5).toString();

        Member member = new Member(
                idMember,
                txtNama.getText().trim(),
                cmbJenisKelamin.getSelectedItem().toString(),
                txtNoTelepon.getText().trim(),
                txtAlamat.getText().trim(),
                tanggalDaftar);

        memberController.editMember(member);
    }

    // Memilih data dari tabel
    private void pilihMember() {

        int selectedRow = tableMember.getSelectedRow();

        if (selectedRow != -1) {

            txtNama.setText(
                    tableModel.getValueAt(selectedRow, 1).toString());

            cmbJenisKelamin.setSelectedItem(
                    tableModel.getValueAt(selectedRow, 2).toString());

            txtNoTelepon.setText(
                    tableModel.getValueAt(selectedRow, 3).toString());

            txtAlamat.setText(
                    tableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    // Menampilkan data ke tabel
    public void displayMember(List<Member> listMember) {

        tableModel.setRowCount(0);

        for (Member member : listMember) {

            Object[] row = {
                    member.getIdMember(),
                    member.getNama(),
                    member.getJenisKelamin(),
                    member.getNoTelepon(),
                    member.getAlamat(),
                    member.getTanggalDaftar(),
                    member.getStatus(),
                    formatMasaBerlaku(member.getMasaBerlaku())
            };

            tableModel.addRow(row);
        }
    }

    // Menampilkan "-" kalau belum pernah berlangganan,
    // dan tanda Expired kalau tanggalnya sudah lewat
    private String formatMasaBerlaku(String tanggal) {

        if (tanggal == null) {
            return "-";
        }

        if (LocalDate.parse(tanggal).isBefore(LocalDate.now())) {
            return tanggal + " (Expired)";
        }

        return tanggal;
    }

    // Mencari member
    private void cariMember() {
        memberController.searchMember(txtCari.getText().trim());
    }

    // Mengembalikan tabel ke semua data
    private void resetPencarian() {
        txtCari.setText("");
        memberController.loadMember();
    }

    // Membersihkan form
    public void clearForm() {

        txtNama.setText("");
        cmbJenisKelamin.setSelectedIndex(0);
        txtNoTelepon.setText("");
        txtAlamat.setText("");

        tableMember.clearSelection();
    }

    // Nonaktifkan member
    private void nonaktifkanMember() {

        int selectedRow = tableMember.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Pilih member yang ingin dinonaktifkan!");
            return;
        }

        String status = tableModel.getValueAt(selectedRow, 6).toString();
        if (status.equals("Nonaktif")) {
            showMessage("Member ini sudah nonaktif.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menonaktifkan member ini?\n"
                        + "Riwayat pembayaran dan absensinya tetap tersimpan.",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int idMember = Integer.parseInt(
                    tableModel.getValueAt(selectedRow, 0).toString());

            memberController.deactivateMember(idMember);
        }
    }

    // Aktifkan kembali member
    private void aktifkanMember() {

        int selectedRow = tableMember.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Pilih member yang ingin diaktifkan!");
            return;
        }

        String status = tableModel.getValueAt(selectedRow, 6).toString();
        if (status.equals("Aktif")) {
            showMessage("Member ini sudah aktif.");
            return;
        }

        int idMember = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString());

        memberController.activateMember(idMember);
    }

    // Menampilkan pesan
    public void showMessage(String message) {

        JOptionPane.showMessageDialog(this, message);
    }
}
