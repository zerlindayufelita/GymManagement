package controller;

import java.sql.SQLException;
import java.util.List;

import javax.swing.JOptionPane;

import dao.AbsensiDAO;
import model.Absensi;
import view.AbsensiPanel;
import dao.MemberDAO;
import model.Member;

public class AbsensiController {

    private AbsensiDAO absensiDAO;
    private AbsensiPanel absensiPanel;
    private MemberDAO memberDAO;

    public AbsensiController(AbsensiPanel absensiPanel) {
        this.absensiDAO = new AbsensiDAO();
        this.memberDAO = new MemberDAO();
        this.absensiPanel = absensiPanel;
    }

    public void getAllAbsensi() {
        try {
            List<Absensi> listAbsensi = absensiDAO.getAllAbsensi();

            absensiPanel.displayAbsensi(listAbsensi);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Gagal memuat data absensi: " + e.getMessage());
        }
    }

    public void insertAbsensi(Absensi absensi) {
        try {
            boolean berhasil = absensiDAO.insertAbsensi(absensi);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        absensiPanel,
                        "Data absensi berhasil ditambahkan!");

                getAllAbsensi();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Gagal menambahkan absensi: " + e.getMessage());
        }
    }

    public void updateAbsensi(Absensi absensi) {
        try {
            boolean berhasil = absensiDAO.updateAbsensi(absensi);
            if (berhasil) {
                JOptionPane.showMessageDialog(
                        absensiPanel,
                        "Data absensi berhasil diperbarui!");

                getAllAbsensi();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Gagal memperbarui absensi: " + e.getMessage());
        }
    }

    public void updateAbsensi(Absensi absensi) {
        try {
            boolean berhasil = absensiDAO.updateAbsensi(absensi);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        absensiPanel,
                        "Data absensi berhasil diperbarui!");

                getAllAbsensi();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Gagal memperbarui absensi: " + e.getMessage());
        }
    }

    public void deleteAbsensi(int idAbsensi) {
        try {
            boolean berhasil = absensiDAO.deleteAbsensi(idAbsensi);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        absensiPanel,
                        "Data absensi berhasil dihapus!");

                getAllAbsensi();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Gagal menghapus absensi: " + e.getMessage());
        }
    }

    public void getAllMember() {
        try {
            List<Member> listMember = memberDAO.getAllMember();

            absensiPanel.displayMember(listMember);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Gagal memuat data member: " + e.getMessage());
        }
    }
}