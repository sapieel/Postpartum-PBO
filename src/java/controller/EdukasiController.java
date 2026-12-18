package controller;

import dao.KontenEdukasiDAO;
import exception.AutentikasiException;
import exception.DataTidakDitemukanException;
import exception.PostpartumException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.KontenEdukasi;
import model.TenagaProfesional;
import util.JsonMapper;

/**
 * /api/edukasi
 * GET ?q=kata (opsional)                    : daftar / pencarian artikel (semua role)
 * GET ?milik=saya                           : artikel milik tenaga profesional yang login
 * POST judul, kategori, isi                 : tenaga profesional menambah artikel (relasi "menyediakan")
 * POST id_edukasi, judul, kategori, isi     : tenaga profesional memperbarui artikel miliknya
 * Field "isi" berupa teks biasa; paragraf dipisah baris kosong.
 */
@WebServlet(name = "EdukasiController", urlPatterns = {"/api/edukasi"})
public class EdukasiController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesGet(HttpServletRequest req) throws PostpartumException {
        penggunaLogin(req);
        KontenEdukasiDAO dao = new KontenEdukasiDAO();
        if ("saya".equals(paramOpsional(req, "milik"))) {
            TenagaProfesional pro = butuhRole(req, TenagaProfesional.class);
            return JsonMapper.daftar(dao.ambilByProfesional(pro.getIdProfesional()), JsonMapper::edukasi);
        }
        String q = paramOpsional(req, "q");
        if (q.isEmpty()) {
            return JsonMapper.daftar(dao.ambilSemua(), JsonMapper::edukasi);
        }
        KontenEdukasi pencari = new KontenEdukasi();
        pencari.cariKonten(q);
        return JsonMapper.daftar(pencari.getHasilPencarian(), JsonMapper::edukasi);
    }

    @Override
    protected Object prosesPost(HttpServletRequest req) throws PostpartumException {
        TenagaProfesional pro = butuhRole(req, TenagaProfesional.class);
        String judul = param(req, "judul");
        String kategori = param(req, "kategori");
        String isiHtml = KontenEdukasi.teksKeHtml(param(req, "isi"));

        String id = paramOpsional(req, "id_edukasi");
        if (id.isEmpty()) {
            KontenEdukasi baru = pro.sediakanEdukasi(judul, kategori, isiHtml);
            baru.simpanData();
            baru.tampilkanDetail();
            return JsonMapper.edukasi(baru);
        }

        int idEdukasi = paramInt(req, "id_edukasi");
        KontenEdukasi lama = new KontenEdukasiDAO().cariById(idEdukasi);
        if (lama == null) {
            throw new DataTidakDitemukanException("Konten edukasi", idEdukasi);
        }
        if (lama.getProfesional().getIdProfesional() != pro.getIdProfesional()) {
            throw new AutentikasiException("Anda hanya bisa mengubah artikel milik Anda sendiri");
        }
        lama.setJudul(judul);
        lama.setKategori(kategori);
        lama.setIsiKonten(isiHtml);
        lama.perbaruiData();
        return JsonMapper.edukasi(lama);
    }
}
