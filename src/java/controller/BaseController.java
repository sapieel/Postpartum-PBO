package controller;

import exception.AutentikasiException;
import exception.PostpartumException;
import exception.ValidasiException;
import java.io.IOException;
import java.sql.Date;
import java.sql.Time;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Pengguna;
import util.Json;

/**
 * Controller induk (abstract) untuk semua endpoint API JSON.
 * Subclass cukup meng-override prosesGet / prosesPost. Semua exception
 * ditangkap di satu tempat dan dikirim ke browser sebagai {"ok":false,"pesan":"..."}.
 */
public abstract class BaseController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    protected static final Logger LOG = Logger.getLogger(BaseController.class.getName());
    public static final String ATTR_PENGGUNA = "pengguna";

    /** Antarmuka fungsional untuk aksi controller yang boleh melempar exception. */
    @FunctionalInterface
    protected interface Aksi {
        Object jalankan() throws PostpartumException, IOException;
    }

    protected Object prosesGet(HttpServletRequest req) throws PostpartumException, IOException {
        throw new ValidasiException("Method GET tidak didukung");
    }

    protected Object prosesPost(HttpServletRequest req) throws PostpartumException, IOException {
        throw new ValidasiException("Method POST tidak didukung");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        jalankan(req, resp, () -> prosesGet(req));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        jalankan(req, resp, () -> prosesPost(req));
    }

    private void jalankan(HttpServletRequest req, HttpServletResponse resp, Aksi aksi) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        try {
            Object data = aksi.jalankan();
            resp.getWriter().write(Json.tulis(Json.obj("ok", true, "data", data)));
        } catch (PostpartumException e) {
            if (e.getKodeHttp() >= 500) {
                LOG.log(Level.SEVERE, "Kesalahan server di " + req.getRequestURI(), e);
            }
            kirimGagal(resp, e.getKodeHttp(), e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Kesalahan tak terduga di " + req.getRequestURI(), e);
            kirimGagal(resp, 500, "Terjadi kesalahan pada server");
        }
    }

    private static void kirimGagal(HttpServletResponse resp, int kode, String pesan) throws IOException {
        resp.setStatus(kode);
        resp.getWriter().write(Json.tulis(Json.obj("ok", false, "pesan", pesan)));
    }

    // ===== Helper sesi & role =====

    protected Pengguna penggunaLogin(HttpServletRequest req) throws AutentikasiException {
        HttpSession sesi = req.getSession(false);
        Object p = sesi == null ? null : sesi.getAttribute(ATTR_PENGGUNA);
        if (!(p instanceof Pengguna)) {
            throw new AutentikasiException("Sesi berakhir, silakan login kembali");
        }
        return (Pengguna) p;
    }

    /** Memastikan pengguna login dengan role tertentu, lalu mengembalikannya dengan tipe yang tepat (generic). */
    protected <T extends Pengguna> T butuhRole(HttpServletRequest req, Class<T> tipe) throws AutentikasiException {
        Pengguna p = penggunaLogin(req);
        if (!tipe.isInstance(p)) {
            throw new AutentikasiException("Fitur ini khusus untuk " + tipe.getSimpleName());
        }
        return tipe.cast(p);
    }

    // ===== Helper parameter form =====

    protected static String param(HttpServletRequest req, String nama) throws ValidasiException {
        String nilai = req.getParameter(nama);
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new ValidasiException("Parameter '" + nama + "' wajib diisi");
        }
        return nilai.trim();
    }

    protected static String paramOpsional(HttpServletRequest req, String nama) {
        String nilai = req.getParameter(nama);
        return nilai == null ? "" : nilai.trim();
    }

    protected static int paramInt(HttpServletRequest req, String nama) throws ValidasiException {
        String nilai = param(req, nama);
        try {
            return Integer.parseInt(nilai);
        } catch (NumberFormatException e) {
            throw new ValidasiException("Parameter '" + nama + "' harus berupa angka");
        }
    }

    /** Format yyyy-MM-dd. Kosong menghasilkan null. */
    protected static Date paramTanggal(HttpServletRequest req, String nama) throws ValidasiException {
        String nilai = paramOpsional(req, nama);
        if (nilai.isEmpty()) {
            return null;
        }
        try {
            return Date.valueOf(nilai);
        } catch (IllegalArgumentException e) {
            throw new ValidasiException("Format tanggal '" + nama + "' harus yyyy-MM-dd");
        }
    }

    /** Menerima "14:00" atau "14:00 WIB". */
    protected static Time paramWaktu(HttpServletRequest req, String nama) throws ValidasiException {
        String nilai = param(req, nama).replaceAll("[^0-9:]", "");
        try {
            return Time.valueOf(nilai.length() == 5 ? nilai + ":00" : nilai);
        } catch (IllegalArgumentException e) {
            throw new ValidasiException("Format waktu '" + nama + "' harus HH:mm");
        }
    }
}
