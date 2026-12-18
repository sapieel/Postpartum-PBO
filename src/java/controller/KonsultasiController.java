package controller;

import dao.KonsultasiDAO;
import dao.LayananDukunganDAO;
import dao.PembayaranDAO;
import dao.PenggunaDAO;
import exception.DataTidakDitemukanException;
import exception.PostpartumException;
import exception.ValidasiException;
import java.util.List;
import java.util.Map;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Admin;
import model.Ibu;
import model.Konsultasi;
import model.LayananDukungan;
import model.Pembayaran;
import model.Pengguna;
import model.TenagaProfesional;
import util.JsonMapper;

/**
 * /api/konsultasi
 * GET : daftar konsultasi sesuai role (Ibu: miliknya, Profesional: yang ditujukan kepadanya, Admin: semua)
 * POST aksi=ajukan   (Ibu)         : pro_key, tanggal, waktu, media, metode_bayar, detail_pembayaran, order_id
 * POST aksi=tanggapi (Profesional) : id_konsultasi, status (Dikonfirmasi | Selesai | Dibatalkan)
 */
@WebServlet(name = "KonsultasiController", urlPatterns = {"/api/konsultasi"})
public class KonsultasiController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesGet(HttpServletRequest req) throws PostpartumException {
        Pengguna p = penggunaLogin(req);
        KonsultasiDAO dao = new KonsultasiDAO();
        List<Konsultasi> daftar;
        if (p instanceof Ibu) {
            daftar = dao.ambilByIbu(((Ibu) p).getIdIbu());
        } else if (p instanceof TenagaProfesional) {
            daftar = dao.ambilByProfesional(((TenagaProfesional) p).getIdProfesional());
        } else if (p instanceof Admin) {
            daftar = dao.ambilSemua();
        } else {
            throw new ValidasiException("Role tidak dikenal");
        }
        Map<Integer, Pembayaran> bayar = new PembayaranDAO().ambilPerKonsultasi(daftar);
        return JsonMapper.daftar(daftar, k -> JsonMapper.konsultasi(k, bayar.get(k.getIdKonsultasi())));
    }

    @Override
    protected Object prosesPost(HttpServletRequest req) throws PostpartumException {
        String aksi = param(req, "aksi");
        if ("ajukan".equals(aksi)) {
            return ajukan(req);
        }
        if ("tanggapi".equals(aksi)) {
            return tanggapi(req);
        }
        throw new ValidasiException("Aksi '" + aksi + "' tidak dikenal");
    }

    private Object ajukan(HttpServletRequest req) throws PostpartumException {
        Ibu ibu = butuhRole(req, Ibu.class);
        String proKey = param(req, "pro_key");
        TenagaProfesional pro = new PenggunaDAO().cariProfesionalByKey(proKey);
        if (pro == null) {
            throw new DataTidakDitemukanException("Tenaga profesional", proKey);
        }

        Konsultasi k = ibu.ajukanKonsultasi();
        k.setProfesional(pro);
        k.setTanggalKonsultasi(paramTanggal(req, "tanggal"));
        k.setWaktu(paramWaktu(req, "waktu"));
        k.setMediaKomunikasi(param(req, "media"));
        k.setBiayaKonsultasi(tarifProfesional(pro));
        k.validasi();

        Pembayaran bayar = ibu.bayar(k, param(req, "metode_bayar"), paramOpsional(req, "detail_pembayaran"));
        bayar.pakaiOrderIdDariForm(paramOpsional(req, "order_id"));
        bayar.prosesPembayaran();
        bayar.simpanData(); // konsultasi + pembayaran disimpan dalam satu transaksi
        k.tampilkanDetail();
        bayar.tampilkanDetail();
        return JsonMapper.konsultasi(k, bayar);
    }

    private Object tanggapi(HttpServletRequest req) throws PostpartumException {
        TenagaProfesional pro = butuhRole(req, TenagaProfesional.class);
        int id = paramInt(req, "id_konsultasi");
        Konsultasi k = new KonsultasiDAO().cariById(id);
        if (k == null) {
            throw new DataTidakDitemukanException("Konsultasi", id);
        }
        k.ubahStatus(param(req, "status"));
        pro.tanggapiKonsultasi(k);
        return JsonMapper.konsultasi(k, null);
    }

    /** Tarif diambil dari layanan dukungan pertama milik profesional (bukan dari browser, agar tidak bisa diubah). */
    private static int tarifProfesional(TenagaProfesional pro) throws PostpartumException {
        List<LayananDukungan> layanan = new LayananDukunganDAO().ambilByProfesional(pro.getIdProfesional());
        int biaya = layanan.isEmpty() ? 0 : layanan.get(0).getBiayaAngka();
        if (biaya <= 0) {
            throw new ValidasiException(pro.getNama() + " belum menentukan tarif layanan");
        }
        return biaya;
    }
}
