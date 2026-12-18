package controller;

import dao.LayananDukunganDAO;
import exception.DataTidakDitemukanException;
import exception.PostpartumException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Admin;
import model.LayananDukungan;
import model.TenagaProfesional;
import util.JsonMapper;

/**
 * /api/layanan
 * GET : daftar layanan dukungan (dilihat Ibu di bantuan.html)
 * POST tanpa id_layanan : profesional menyediakan layanan baru
 * POST dengan id_layanan: admin/profesional pemilik memperbarui layanan
 */
@WebServlet(name = "LayananController", urlPatterns = {"/api/layanan"})
public class LayananController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesGet(HttpServletRequest req) throws PostpartumException {
        penggunaLogin(req);
        return JsonMapper.daftar(new LayananDukunganDAO().ambilSemua(), JsonMapper::layanan);
    }

    @Override
    protected Object prosesPost(HttpServletRequest req) throws PostpartumException {
        String id = paramOpsional(req, "id_layanan");
        if (id.isEmpty()) {
            TenagaProfesional pro = butuhRole(req, TenagaProfesional.class);
            LayananDukungan l = pro.sediakanLayanan(param(req, "nama_layanan"), paramOpsional(req, "deskripsi"),
                    param(req, "estimasi_biaya"), paramOpsional(req, "kontak"));
            l.simpanData();
            return JsonMapper.layanan(l);
        }

        LayananDukungan l = new LayananDukunganDAO().cariById(paramInt(req, "id_layanan"));
        if (l == null) {
            throw new DataTidakDitemukanException("Layanan dukungan", id);
        }
        // Hanya admin atau profesional pemilik layanan yang boleh mengubah
        if (!(penggunaLogin(req) instanceof Admin)) {
            TenagaProfesional pro = butuhRole(req, TenagaProfesional.class);
            if (pro.getIdProfesional() != l.getProfesional().getIdProfesional()) {
                throw new exception.AutentikasiException("Layanan ini bukan milik Anda");
            }
        }
        l.setNamaLayanan(param(req, "nama_layanan"));
        l.setDeskripsi(paramOpsional(req, "deskripsi"));
        l.setEstimasiBiaya(param(req, "estimasi_biaya"));
        l.setKontak(paramOpsional(req, "kontak"));
        l.perbaruiData();
        return JsonMapper.layanan(l);
    }
}
