
package model;

import java.sql.Date;

public class MembershipOption {

    private int idMemberPaket;
    private String namaMember;
    private String namaPaket;
    private Date tanggalMulai;
    private Date tanggalBerakhir;

    public MembershipOption(int idMemberPaket, String namaMember,
            String namaPaket, Date tanggalMulai, Date tanggalBerakhir) {

        this.idMemberPaket = idMemberPaket;
        this.namaMember = namaMember;
        this.namaPaket = namaPaket;
        this.tanggalMulai = tanggalMulai;
        this.tanggalBerakhir = tanggalBerakhir;
    }

    public int getIdMemberPaket() {
        return idMemberPaket;
    }

    public String getNamaMember() {
        return namaMember;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public Date getTanggalMulai() {
        return tanggalMulai;
    }

    public Date getTanggalBerakhir() {
        return tanggalBerakhir;
    }

    @Override
    public String toString() {
        return namaMember + " - " + namaPaket
                + " (" + tanggalBerakhir + ")";
    }
}
