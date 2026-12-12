
package controller;

import dao.PembayaranDAO;
import model.Pembayaran;
import java.util.List;

public class PembayaranController {

    private PembayaranDAO pembayaranDAO;

    public PembayaranController() {
        pembayaranDAO = new PembayaranDAO();
    }

    public List<Pembayaran> getAllPembayaran() {
        return pembayaranDAO.getAllPembayaran();
    }

    public boolean tambahPembayaran(Pembayaran pembayaran) {
        return pembayaranDAO.tambahPembayaran(pembayaran);
    }

    public boolean updatePembayaran(Pembayaran pembayaran) {
        return pembayaranDAO.updatePembayaran(pembayaran);
    }

    public boolean hapusPembayaran(int idPembayaran) {
        return pembayaranDAO.hapusPembayaran(idPembayaran);
    }

    public boolean refreshData
}
