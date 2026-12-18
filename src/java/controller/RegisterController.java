package controller;

import dao.PenggunaDAO;
import exception.PostpartumException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Ibu;
import model.Pengguna;
import model.TenagaProfesional;
import util.Json;

/** POST /register : pendaftaran akun Ibu atau Tenaga Profesional dari register.html. */
@WebServlet(name = "RegisterController", urlPatterns = {"/register"})
public class RegisterController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesPost(HttpServletRequest req) throws PostpartumException {
        String role = paramOpsional(req, "role");
        Pengguna baru;
        if ("pro".equals(role)) {
            TenagaProfesional pro = new TenagaProfesional(param(req, "nama"), param(req, "email"),
                    param(req, "password"), param(req, "spesialisasi"));
            new PenggunaDAO().simpanProfesional(pro);
            baru = pro;
        } else {
            Ibu ibu = new Ibu(param(req, "nama"), param(req, "email"), param(req, "password"),
                    paramTanggal(req, "tanggal_melahirkan"));
            ibu.registrasi();
            baru = ibu;
        }
        req.getSession(true).setAttribute(ATTR_PENGGUNA, baru);
        return Json.obj("user", LoginController.dataLocalStorage(baru), "halaman", baru.getHalamanUtama());
    }
}
