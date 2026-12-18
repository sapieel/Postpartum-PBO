package controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Admin;
import model.Ibu;
import model.Pengguna;
import model.TenagaProfesional;

/**
 * Melindungi halaman privat di sisi server (tidak hanya guard.js di browser).
 * Halaman yang dibuka tanpa sesi diarahkan ke /logout?expired=1 agar localStorage ikut dibersihkan.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"*.html"})
public class AuthFilter implements Filter {

    private static final Set<String> HALAMAN_PUBLIK =
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList("", "index.html", "login.html", "register.html")));

    /** Halaman khusus role tertentu. */
    private static final Map<String, Class<? extends Pengguna>> HALAMAN_ROLE = new HashMap<>();

    static {
        HALAMAN_ROLE.put("admin.html", Admin.class);
        HALAMAN_ROLE.put("tenaga-medis.html", TenagaProfesional.class);
        HALAMAN_ROLE.put("beranda.html", Ibu.class);
        HALAMAN_ROLE.put("mood.html", Ibu.class);
        HALAMAN_ROLE.put("journal.html", Ibu.class);
        HALAMAN_ROLE.put("bantuan.html", Ibu.class);
    }

    @Override
    public void init(FilterConfig filterConfig) {
        // tidak ada konfigurasi
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String uri = req.getRequestURI();
        String halaman = uri.substring(uri.lastIndexOf('/') + 1);

        if (HALAMAN_PUBLIK.contains(halaman)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession sesi = req.getSession(false);
        Object p = sesi == null ? null : sesi.getAttribute(BaseController.ATTR_PENGGUNA);
        if (!(p instanceof Pengguna)) {
            resp.sendRedirect(req.getContextPath() + "/logout?expired=1");
            return;
        }
        Class<? extends Pengguna> wajib = HALAMAN_ROLE.get(halaman);
        if (wajib != null && !wajib.isInstance(p)) {
            resp.sendRedirect(req.getContextPath() + "/" + ((Pengguna) p).getHalamanUtama());
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // tidak ada resource
    }
}
