package model;

import java.sql.Date;
import java.sql.Time;

public class Absensi {

    private int idAbsensi;
    private int idMember;
    private Date tanggalAbsensi;
    private Time jamMasuk;

    public Absensi(int idAbsensi, int idMember,
                   Date tanggalAbsensi, Time jamMasuk) {

        this.idAbsensi = idAbsensi;
        this.idMember = idMember;
        this.tanggalAbsensi = tanggalAbsensi;
        this.jamMasuk = jamMasuk;
    }

    public int getIdAbsensi() {
        return idAbsensi;
    }

    public void setIdAbsensi(int idAbsensi) {
        this.idAbsensi = idAbsensi;
    }

    public int getIdMember() {
        return idMember;
    }

    public void setIdMember(int idMember) {
        this.idMember = idMember;
    }

    public Date getTanggalAbsensi() {
        return tanggalAbsensi;
    }

    public void setTanggalAbsensi(Date tanggalAbsensi) {
        this.tanggalAbsensi = tanggalAbsensi;
    }

    public Time getJamMasuk() {
        return jamMasuk;
    }

    public void setJamMasuk(Time jamMasuk) {
        this.jamMasuk = jamMasuk;
    }

}