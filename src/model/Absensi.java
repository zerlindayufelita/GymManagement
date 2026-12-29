
package model;

import java.sql.Date;
import java.sql.Time;

public class Absensi {

    private int idAbsensi;
    private int idMemberPaket;
    private String namaMember;
    private String namaPaket;
    private Date tanggalAbsensi;
    private Time jamMasuk;

    public Absensi(int idAbsensi, int idMemberPaket,
            String namaMember, String namaPaket,
            Date tanggalAbsensi, Time jamMasuk) {

        this.idAbsensi = idAbsensi;
        this.idMemberPaket = idMemberPaket;
        this.namaMember = namaMember;
        this.namaPaket = namaPaket;
        this.tanggalAbsensi = tanggalAbsensi;
        this.jamMasuk = jamMasuk;
    }

    public int getIdAbsensi() {
        return idAbsensi;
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

    public Date getTanggalAbsensi() {
        return tanggalAbsensi;
    }

    public Time getJamMasuk() {
        return jamMasuk;
    }

}
