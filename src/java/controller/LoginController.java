package controller;

import dao.PenggunaDAO;
import exception.AutentikasiException;
import exception.PostpartumException;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Ibu;
import model.Pengguna;
import model.TenagaProfesional;
import util.Json;

/**
 * Controller login (form login.html -> POST /login).
 * Pengguna disimpan di session server, lalu ringkasannya ditaruh di localStorage
 * agar tampilan HTML yang sudah ada tetap bisa membaca nama/role.
 */
@WebServlet(name = "LoginController", urlPatterns = {"/login"})
public class LoginController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {
            Pengguna pengguna = new PenggunaDAO().cariByEmail(email);
            // login() milik objek Pengguna (polymorphic: bisa Ibu, Admin, atau TenagaProfesional)
            if (pengguna == null || !pengguna.login(email, password)) {
                throw new AutentikasiException("Email atau password salah");
            }
            HttpSession lama = request.getSession(false);
            if (lama != null) {
                lama.invalidate();
            }
            request.getSession(true).setAttribute(BaseController.ATTR_PENGGUNA, pengguna);
            pengguna.tampilkanProfil();
            kirimHalamanSimpanSesi(request, response, pengguna);
        } catch (AutentikasiException e) {
            response.sendRedirect(request.getContextPath() + "/login.html?error=1");
        } catch (PostpartumException e) {
            log("Login gagal karena kesalahan server", e);
            response.sendRedirect(request.getContextPath() + "/login.html?error=2");
        }
    }

    /** Menulis data pengguna ke localStorage lalu pindah ke halaman utama sesuai role. */
    static void kirimHalamanSimpanSesi(HttpServletRequest request, HttpServletResponse response, Pengguna pengguna)
            throws IOException {
        String tujuan = request.getContextPath() + "/" + pengguna.getHalamanUtama();
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("<!DOCTYPE html><html><body><script>"
                + "try{localStorage.setItem('postpartumAuthUser',JSON.stringify(" + Json.tulis(dataLocalStorage(pengguna))
                + "));}catch(e){}window.location.replace(" + Json.tulis(tujuan) + ");"
                + "</script></body></html>");
    }

    /** Bentuk data yang dibaca guard.js dan common.js. */
    static java.util.Map<String, Object> dataLocalStorage(Pengguna p) {
        String role;
        String label;
        switch (p.getRole()) {
            case Pengguna.ROLE_ADMIN:
                role = "admin";
                label = "Admin";
                break;
            case Pengguna.ROLE_PROFESIONAL:
                role = "pro";
                label = "Tenaga Medis";
                break;
            default:
                role = "ibu";
                label = "Ibu Pascasalin";
        }
        return Json.obj("email", p.getEmail(), "name", p.getNama(), "role", role, "roleLabel", label,
                "proKey", p instanceof TenagaProfesional ? ((TenagaProfesional) p).getProKey() : "",
                "specialization", p instanceof TenagaProfesional ? ((TenagaProfesional) p).getSpesialisasi() : "",
                "avatar", "", "bio", "", "phone", "",
                "birthDate", p instanceof Ibu && ((Ibu) p).getTanggalMelahirkan() != null
                        ? ((Ibu) p).getTanggalMelahirkan().toString() : "",
                "phaseDay", p instanceof Ibu ? String.valueOf(((Ibu) p).getHariPemulihan()) : "");
    }
}
