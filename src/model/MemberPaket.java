
package model;

import java.sql.Date;

public class MemberPaket {
    private int idMemberPaket;
    private int idPembayaran;
    private Date tanggalMulai;
    private Date tanggalBerakhir;

    public MemberPaket(int idMemberPaket, int idPembayaran,
            Date tanggalMulai, Date tanggalBerakhir) {
        this.idMemberPaket = idMemberPaket;
        this.idPembayaran = idPembayaran;
        this.tanggalMulai = tanggalMulai;
        this.tanggalBerakhir = tanggalBerakhir;
    }

    public int getIdMemberPaket() {
        return idMemberPaket;
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public Date getTanggalMulai() {
        return tanggalMulai;
    }

    public Date getTanggalBerakhir() {
        return tanggalBerakhir;
    }
}
