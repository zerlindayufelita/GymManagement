
package controller;

import java.sql.SQLException;
import java.util.List;

import dao.MemberDAO;
import model.Member;
import view.MemberPanel;

public class MemberController {

    private MemberDAO memberDAO;
    private MemberPanel memberPanel;

    public MemberController(MemberPanel memberPanel) {
        this.memberDAO = new MemberDAO();
        this.memberPanel = memberPanel;
    }

    // Menampilkan data member
    public void loadMember() {
        try {
            List<Member> listMember = memberDAO.getAllMember();
            memberPanel.displayMember(listMember);

        } catch (SQLException e) {
            memberPanel.showMessage(
                    "Gagal menampilkan data member: " + e.getMessage());
        }
    }

    // Mencari member
    public void searchMember(String keyword) {
        try {
            List<Member> hasil;

            if (keyword.isEmpty()) {
                hasil = memberDAO.getAllMember();
            } else {
                hasil = memberDAO.searchMember(keyword);
            }

            memberPanel.displayMember(hasil);

        } catch (SQLException e) {
            memberPanel.showMessage(
                    "Gagal mencari member: " + e.getMessage());
        }
    }

    // Menambahkan member
    public void addMember(Member member) {
        try {
            boolean success = memberDAO.insertMember(member);

            if (success) {
                memberPanel.showMessage("Member berhasil ditambahkan!");
                loadMember();
                memberPanel.clearForm();
            } else {
                memberPanel.showMessage("Member gagal ditambahkan!");
            }

        } catch (SQLException e) {
            memberPanel.showMessage(
                    "Error menambahkan member: " + e.getMessage());
        }
    }

    // Mengedit member
    public void editMember(Member member) {
        try {
            boolean success = memberDAO.updateMember(member);

            if (success) {
                memberPanel.showMessage("Data member berhasil diperbarui!");
                loadMember();
                memberPanel.clearForm();
            } else {
                memberPanel.showMessage("Data member gagal diperbarui!");
            }

        } catch (SQLException e) {
            memberPanel.showMessage(
                    "Error mengedit member: " + e.getMessage());
        }
    }

    // Menonaktifkan member (soft delete)
    public void deactivateMember(int idMember) {
        try {
            boolean success = memberDAO.nonaktifkanMember(idMember);

            if (success) {
                memberPanel.showMessage("Member berhasil dinonaktifkan!");
                loadMember();
                memberPanel.clearForm();
            } else {
                memberPanel.showMessage("Member gagal dinonaktifkan!");
            }

        } catch (SQLException e) {
            memberPanel.showMessage(
                    "Error menonaktifkan member: " + e.getMessage());
        }
    }

    // Mengaktifkan kembali member
    public void activateMember(int idMember) {
        try {
            boolean success = memberDAO.aktifkanMember(idMember);

            if (success) {
                memberPanel.showMessage("Member berhasil diaktifkan kembali!");
                loadMember();
                memberPanel.clearForm();
            } else {
                memberPanel.showMessage("Member gagal diaktifkan!");
            }

        } catch (SQLException e) {
            memberPanel.showMessage(
                    "Error mengaktifkan member: " + e.getMessage());
        }
    }
}
