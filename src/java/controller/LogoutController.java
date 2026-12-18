package controller;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Pengguna;

/**
 * Menghapus session server dan data login di localStorage, lalu kembali ke halaman awal.
 * Juga dipakai AuthFilter saat sesi sudah habis (?expired=1).
 */
@WebServlet(name = "LogoutController", urlPatterns = {"/logout"})
public class LogoutController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object p = session.getAttribute(BaseController.ATTR_PENGGUNA);
            if (p instanceof Pengguna) {
                ((Pengguna) p).logout();
            }
            session.invalidate();
        }
        String tujuan = request.getParameter("expired") != null ? "login.html?expired=1" : "index.html";
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("<!DOCTYPE html><html><body><script>"
                + "try{localStorage.removeItem('postpartumAuthUser');}catch(e){}"
                + "window.location.replace('" + request.getContextPath() + "/" + tujuan + "');"
                + "</script></body></html>");
    }
}
