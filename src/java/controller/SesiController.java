package controller;

import exception.PostpartumException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import util.JsonMapper;

/** GET /api/sesi : data pengguna yang sedang login (dipakai untuk cek sesi dari JavaScript). */
@WebServlet(name = "SesiController", urlPatterns = {"/api/sesi"})
public class SesiController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesGet(HttpServletRequest req) throws PostpartumException {
        return JsonMapper.pengguna(penggunaLogin(req));
    }
}
