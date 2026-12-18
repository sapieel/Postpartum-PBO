package controller;

import dao.KontenRelaksasiDAO;
import exception.DataTidakDitemukanException;
import exception.PostpartumException;
import exception.ValidasiException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Admin;
import model.KontenRelaksasi;
import util.JsonMapper;

/**
 * /api/relaksasi
 * GET                                     : daftar konten relaksasi
 * POST aksi=putar&id_relaksasi=..          : Ibu memutar audio (dicek dulu oleh model)
 * POST aksi=simpan&judul&tipe_file&file_url : Admin menambah konten
 */
@WebServlet(name = "RelaksasiController", urlPatterns = {"/api/relaksasi"})
public class RelaksasiController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesGet(HttpServletRequest req) throws PostpartumException {
        penggunaLogin(req);
        return JsonMapper.daftar(new KontenRelaksasiDAO().ambilSemua(), JsonMapper::relaksasi);
    }

    @Override
    protected Object prosesPost(HttpServletRequest req) throws PostpartumException {
        String aksi = param(req, "aksi");
        if ("putar".equals(aksi)) {
            penggunaLogin(req);
            int id = paramInt(req, "id_relaksasi");
            KontenRelaksasi k = new KontenRelaksasiDAO().cariById(id);
            if (k == null) {
                throw new DataTidakDitemukanException("Konten relaksasi", id);
            }
            k.putarAudio();
            return JsonMapper.relaksasi(k);
        }
        if ("simpan".equals(aksi)) {
            Admin admin = butuhRole(req, Admin.class);
            KontenRelaksasi k = admin.tambahRelaksasi(param(req, "judul"), param(req, "tipe_file"),
                    paramOpsional(req, "file_url"));
            k.simpanData();
            return JsonMapper.relaksasi(k);
        }
        throw new ValidasiException("Aksi '" + aksi + "' tidak dikenal");
    }
}
