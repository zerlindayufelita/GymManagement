package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import model.GymPackage;
import controller.PaketController;

public class PaketPanel extends JPanel {

    private JTextField txtNamaPaket;
    private JTextField txtDurasi;
    private JTextField txtHarga;
    private JTextArea txtDeskripsi;

    private JTable tablePaket;
    private DefaultTableModel tableModel;

    private JButton btnTambah;
    private JButton btnEdit;
    private JButton btnNonaktifkan;
    private JButton btnAktifkan;
    private JButton btnClear;

    private PaketController paketController;

    public PaketPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form input
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 8, 8));

        txtNamaPaket = new JTextField();
        txtDurasi = new JTextField();
        txtHarga = new JTextField();
        txtDeskripsi = new JTextArea(3, 20);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);

        formPanel.add(new JLabel("Nama Paket"));
        formPanel.add(txtNamaPaket);

        formPanel.add(new JLabel("Durasi (Bulan)"));
        formPanel.add(txtDurasi);

        formPanel.add(new JLabel("Harga"));
        formPanel.add(txtHarga);

        formPanel.add(new JLabel("Deskripsi"));
        formPanel.add(new JScrollPane(txtDeskripsi));

        // Tombol
        btnTambah = new JButton("Tambah");
        btnEdit = new JButton("Edit");
        btnNonaktifkan = new JButton("Nonaktifkan");
        btnAktifkan = new JButton("Aktifkan");
        btnClear = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnNonaktifkan);
        buttonPanel.add(btnAktifkan);
        buttonPanel.add(btnClear);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Tabel
        String[] columns = {
                "ID Paket", "Nama Paket", "Durasi (Bulan)",
                "Harga", "Deskripsi", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablePaket = new JTable(tableModel);
        tablePaket.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(tablePaket), BorderLayout.CENTER);

        // Controller
        paketController = new PaketController(this);

        // Event tombol
        btnTambah.addActionListener(e -> tambahPaket());
        btnEdit.addActionListener(e -> editPaket());
        btnNonaktifkan.addActionListener(e -> nonaktifkanPaket());
        btnAktifkan.addActionListener(e -> aktifkanPaket());
        btnClear.addActionListener(e -> clearForm());

        // Event pilih baris
        tablePaket.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihPaket();
            }
        });

        paketController.loadPaket();
    }

    // VALIDASI INPUT
    private boolean validasiInput() {

        String nama = txtNamaPaket.getText().trim();
        String durasiText = txtDurasi.getText().trim();
        String hargaText = txtHarga.getText().trim();

        if (nama.isEmpty()) {
            showMessage("Nama paket wajib diisi.");
            txtNamaPaket.requestFocusInWindow();
            return false;
        }

        if (nama.length() > 50) {
            showMessage("Nama paket maksimal 50 karakter.");
            txtNamaPaket.requestFocusInWindow();
            return false;
        }

        if (!durasiText.matches("\\d+")) {
            showMessage("Durasi harus berupa angka bulat, contoh: 3");
            txtDurasi.requestFocusInWindow();
            return false;
        }

        int durasi = Integer.parseInt(durasiText);
        if (durasi < 1 || durasi > 36) {
            showMessage("Durasi harus antara 1 sampai 36 bulan.");
            txtDurasi.requestFocusInWindow();
            return false;
        }

        double harga;
        try {
            harga = parseHarga(hargaText);
        } catch (NumberFormatException e) {
            showMessage("Harga harus berupa angka, contoh: 150000");
            txtHarga.requestFocusInWindow();
            return false;
        }

        if (harga <= 0) {
            showMessage("Harga harus lebih dari 0.");
            txtHarga.requestFocusInWindow();
            return false;
        }

        return true;
    }

    private void tambahPaket() {

        if (!validasiInput()) {
            return;
        }

        GymPackage paket = new GymPackage(
                0,
                txtNamaPaket.getText().trim(),
                Integer.parseInt(txtDurasi.getText().trim()),
                parseHarga(txtHarga.getText().trim()),
                txtDeskripsi.getText().trim());

        paketController.addPaket(paket);
    }

    private void editPaket() {

        int selectedRow = tablePaket.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Pilih paket yang ingin diedit!");
            return;
        }

        if (!validasiInput()) {
            return;
        }

        int idPaket = (int) tableModel.getValueAt(selectedRow, 0);

        GymPackage paket = new GymPackage(
                idPaket,
                txtNamaPaket.getText().trim(),
                Integer.parseInt(txtDurasi.getText().trim()),
                parseHarga(txtHarga.getText().trim()),
                txtDeskripsi.getText().trim());

        paketController.editPaket(paket);
    }

    private void nonaktifkanPaket() {

        int selectedRow = tablePaket.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Pilih paket yang ingin dinonaktifkan!");
            return;
        }

        String status = tableModel.getValueAt(selectedRow, 5).toString();
        if (status.equals("Nonaktif")) {
            showMessage("Paket ini sudah nonaktif.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menonaktifkan paket ini?\n"
                        + "Riwayat pembayarannya tetap tersimpan.",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            int idPaket = (int) tableModel.getValueAt(selectedRow, 0);
            paketController.deactivatePaket(idPaket);
        }
    }

    private void aktifkanPaket() {

        int selectedRow = tablePaket.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Pilih paket yang ingin diaktifkan!");
            return;
        }

        String status = tableModel.getValueAt(selectedRow, 5).toString();
        if (status.equals("Aktif")) {
            showMessage("Paket ini sudah aktif.");
            return;
        }

        int idPaket = (int) tableModel.getValueAt(selectedRow, 0);
        paketController.activatePaket(idPaket);
    }

    private void pilihPaket() {

        int selectedRow = tablePaket.getSelectedRow();

        if (selectedRow != -1) {

            txtNamaPaket.setText(
                    tableModel.getValueAt(selectedRow, 1).toString());

            txtDurasi.setText(
                    tableModel.getValueAt(selectedRow, 2).toString());

            // Buang "Rp" dan titik, sisakan angkanya saja
            String hargaTabel = tableModel.getValueAt(selectedRow, 3).toString();
            txtHarga.setText(hargaTabel.replaceAll("[^0-9]", ""));

            Object deskripsi = tableModel.getValueAt(selectedRow, 4);
            txtDeskripsi.setText(
                    deskripsi == null ? "" : deskripsi.toString());
        }
    }

    public void displayPaket(List<GymPackage> listPaket) {

        tableModel.setRowCount(0);

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(
                Locale.of("id", "ID"));

        formatRupiah.setMaximumFractionDigits(0);

        for (GymPackage paket : listPaket) {

            Object[] row = {
                    paket.getIdPaket(),
                    paket.getNamaPaket(),
                    paket.getDurasi(),
                    formatRupiah.format(paket.getHarga()),
                    paket.getDeskripsi(),
                    paket.getStatus()
            };

            tableModel.addRow(row);
        }
    }

    public void clearForm() {

        txtNamaPaket.setText("");
        txtDurasi.setText("");
        txtHarga.setText("");
        txtDeskripsi.setText("");

        tablePaket.clearSelection();
    }

    private double parseHarga(String hargaText) {

        String hargaNormal = hargaText.trim()
                .replace(".", "")
                .replace(",", ".");

        if (!hargaNormal.matches("\\d+(\\.\\d{1,2})?")) {
            throw new NumberFormatException("Format harga tidak valid");
        }

        return Double.parseDouble(hargaNormal);
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(this, message);
    }
}