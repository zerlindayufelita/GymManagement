package controller;

import java.sql.SQLException;
import java.util.List;

import javax.swing.JOptionPane;

import dao.PaketDAO;
import model.GymPackage;
import view.PaketPanel;

public class PaketController {

    private PaketDAO paketDAO;
    private PaketPanel paketPanel;

    public PaketController(PaketPanel paketPanel) {
        this.paketDAO = new PaketDAO();
        this.paketPanel = paketPanel;
    }

    public void loadPaket() {
        try {
            List<GymPackage> listPaket = paketDAO.getAllPaket();
            paketPanel.displayPaket(listPaket);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(paketPanel,
                    "Gagal memuat data paket: " + e.getMessage());
        }
    }

    public void addPaket(GymPackage paket) {
        try {
            if (paketDAO.insertPaket(paket)) {
                JOptionPane.showMessageDialog(paketPanel,
                        "Paket berhasil ditambahkan!");
                loadPaket();
                paketPanel.clearForm();
            } else {
                JOptionPane.showMessageDialog(paketPanel,
                        "Paket gagal ditambahkan!");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(paketPanel,
                    "Gagal menambahkan paket: " + e.getMessage());
        }
    }

    public void editPaket(GymPackage paket) {
        try {
            if (paketDAO.updatePaket(paket)) {
                JOptionPane.showMessageDialog(paketPanel,
                        "Paket berhasil diperbarui!");
                loadPaket();
                paketPanel.clearForm();
            } else {
                JOptionPane.showMessageDialog(paketPanel,
                        "Paket gagal diperbarui!");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(paketPanel,
                    "Gagal mengedit paket: " + e.getMessage());
        }
    }

    public void deactivatePaket(int idPaket) {
        try {
            if (paketDAO.nonaktifkanPaket(idPaket)) {
                JOptionPane.showMessageDialog(paketPanel,
                        "Paket berhasil dinonaktifkan!");
                loadPaket();
                paketPanel.clearForm();
            } else {
                JOptionPane.showMessageDialog(paketPanel,
                        "Paket gagal dinonaktifkan!");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(paketPanel,
                    "Gagal menonaktifkan paket: " + e.getMessage());
        }
    }

    public void activatePaket(int idPaket) {
        try {
            if (paketDAO.aktifkanPaket(idPaket)) {
                JOptionPane.showMessageDialog(paketPanel,
                        "Paket berhasil diaktifkan kembali!");
                loadPaket();
                paketPanel.clearForm();
            } else {
                JOptionPane.showMessageDialog(paketPanel,
                        "Paket gagal diaktifkan!");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(paketPanel,
                    "Gagal mengaktifkan paket: " + e.getMessage());
        }
    }
}