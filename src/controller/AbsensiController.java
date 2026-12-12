
package controller;

import java.util.List;
import javax.swing.JOptionPane;

import dao.AbsensiDAO;
import model.Absensi;
import model.MembershipOption;
import view.AbsensiPanel;

public class AbsensiController {

    private AbsensiDAO absensiDAO;
    private AbsensiPanel absensiPanel;

    public AbsensiController(AbsensiPanel absensiPanel) {
        this.absensiDAO = new AbsensiDAO();
        this.absensiPanel = absensiPanel;
    }

    // MENAMPILKAN MEMBERSHIP AKTIF
    public void getMembershipAktif() {
        List<MembershipOption> list = absensiDAO.getMembershipAktif();

        absensiPanel.displayMembership(list);
    }

    // MENAMPILKAN RIWAYAT ABSENSI
    public void getAllAbsensi() {
        List<Absensi> listAbsensi = absensiDAO.getAllAbsensi();

        absensiPanel.displayAbsensi(listAbsensi);
    }

    // CHECK-IN
    public void insertAbsensi(int idMemberPaket) {

        boolean berhasil = absensiDAO.insertAbsensi(idMemberPaket);

        if (berhasil) {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Check-in berhasil! Selamat berlatih.");

            getAllAbsensi();
        } else {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Check-in gagal! Membership tidak aktif "
                            + "atau terjadi kesalahan.");
        }

        getMembershipAktif();
    }

    // HAPUS ABSENSI
    public void deleteAbsensi(int idAbsensi) {

        boolean berhasil = absensiDAO.deleteAbsensi(idAbsensi);

        if (berhasil) {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Data absensi berhasil dihapus!");

            getAllAbsensi();
        } else {
            JOptionPane.showMessageDialog(
                    absensiPanel,
                    "Gagal menghapus data absensi!");
        }
    }
}