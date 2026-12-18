package dao;

import config.Koneksi;
import exception.DatabaseException;
import exception.PostpartumException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Konsultasi;
import model.Pembayaran;

public class PembayaranDAO extends BaseDAO<Pembayaran> {

    private static final String INSERT = "INSERT INTO pembayaran (order_id, id_konsultasi, jumlah, metode_bayar, "
            + "detail_pembayaran, status_bayar, tanggal_bayar) VALUES (?,?,?,?,?,?,?)";

    @Override
    protected Pembayaran petakan(ResultSet rs) throws SQLException, PostpartumException {
        Konsultasi k = new Konsultasi();
        k.setIdKonsultasi(rs.getInt("id_konsultasi"));
        Pembayaran p = new Pembayaran();
        p.setOrderId(rs.getString("order_id"));
        p.setKonsultasi(k);
        p.setJumlah(rs.getInt("jumlah"));
        p.setMetodeBayar(rs.getString("metode_bayar"));
        p.setDetailPembayaran(rs.getString("detail_pembayaran"));
        p.setStatusBayar(rs.getString("status_bayar"));
        p.setTanggalBayar(rs.getDate("tanggal_bayar"));
        return p;
    }

    /**
     * Menyimpan pembayaran. Bila konsultasinya belum punya id, konsultasi ikut disimpan
     * dalam SATU transaksi: kalau salah satu gagal, keduanya dibatalkan (rollback).
     */
    public boolean simpan(Pembayaran p) throws PostpartumException {
        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);
            try {
                Konsultasi k = p.getKonsultasi();
                if (k.getIdKonsultasi() == 0) {
                    new KonsultasiDAO().simpan(con, k);
                }
                update(con, INSERT, p.getOrderId(), k.getIdKonsultasi(), p.getJumlah(), p.getMetodeBayar(),
                        p.getDetailPembayaran(), p.getStatusBayar(), p.getTanggalBayar());
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan pembayaran", e);
        }
    }

    /** Mengambil pembayaran untuk banyak konsultasi sekaligus, dikembalikan sebagai Map id_konsultasi -> Pembayaran. */
    public Map<Integer, Pembayaran> ambilPerKonsultasi(List<Konsultasi> daftar) throws PostpartumException {
        if (daftar.isEmpty()) {
            return Collections.emptyMap();
        }
        StringBuilder tanda = new StringBuilder();
        Object[] ids = new Object[daftar.size()];
        for (int i = 0; i < daftar.size(); i++) {
            tanda.append(i == 0 ? "?" : ",?");
            ids[i] = daftar.get(i).getIdKonsultasi();
        }
        Map<Integer, Pembayaran> hasil = new HashMap<>();
        for (Pembayaran p : query("SELECT * FROM pembayaran WHERE id_konsultasi IN (" + tanda + ")", ids)) {
            hasil.put(p.getKonsultasi().getIdKonsultasi(), p);
        }
        return hasil;
    }
}
