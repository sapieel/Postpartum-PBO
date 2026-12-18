package controller;

import dao.KonsultasiDAO;
import dao.MoodCheckinDAO;
import exception.PostpartumException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Admin;
import model.Pengguna;
import util.Json;
import util.JsonMapper;

/**
 * GET /api/admin : ringkasan untuk dashboard admin
 * (akun per role, layanan & relaksasi yang dikelola, statistik mood, hasil verifikasi konten).
 */
@WebServlet(name = "AdminController", urlPatterns = {"/api/admin"})
public class AdminController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesGet(HttpServletRequest req) throws PostpartumException {
        Admin admin = butuhRole(req, Admin.class);
        admin.kelolaAkunPengguna();
        admin.kelolaFiturPengguna();
        boolean kontenValid = admin.verifikasiKonten();

        Map<String, Object> akun = new LinkedHashMap<>();
        for (Map.Entry<String, List<Pengguna>> e : admin.getAkunPerRole().entrySet()) {
            akun.put(e.getKey(), JsonMapper.daftar(e.getValue(), JsonMapper::pengguna));
        }
        return Json.obj(
                "akun", akun,
                "layanan", JsonMapper.daftar(admin.getDaftarLayanan(), JsonMapper::layanan),
                "relaksasi", JsonMapper.daftar(admin.getDaftarRelaksasi(), JsonMapper::relaksasi),
                "statistik_mood", new MoodCheckinDAO().hitungPerSkala(),
                "jumlah_konsultasi", new KonsultasiDAO().ambilSemua().size(),
                "konten_valid", kontenValid,
                "catatan_verifikasi", admin.getCatatanVerifikasi());
    }
}
