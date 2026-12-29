package model;

import java.sql.Date;

public class Pembayaran {
    private int idPembayaran;
    private int idMember;
    private int idPaket;
    private String namaMember;
    private String namaPaket;
    private Date tanggalPembayaran;
    private double jumlahBayar;
    private String metodePembayaran;
    private String statusPembayaran;

    public Pembayaran(int idPembayaran, int idMember, int idPaket,
            Date tanggalPembayaran, double jumlahBayar,
            String metodePembayaran, String statusPembayaran) {
        this.idPembayaran = idPembayaran;
        this.idMember = idMember;
        this.idPaket = idPaket;
        this.tanggalPembayaran = tanggalPembayaran;
        this.jumlahBayar = jumlahBayar;
        this.metodePembayaran = metodePembayaran;
        this.statusPembayaran = statusPembayaran;
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public int getIdMember() {
        return idMember;
    }

    public int getIdPaket() {
        return idPaket;
    }

    public String getNamaMember() {
        return namaMember;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public Date getTanggalPembayaran() {
        return tanggalPembayaran;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setNamaMember(String namaMember) {
        this.namaMember = namaMember;
    }

    public void setNamaPaket(String namaPaket) {
        this.namaPaket = namaPaket;
    }
}