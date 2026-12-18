package controller;

import dao.MoodCheckinDAO;
import exception.PostpartumException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Ibu;
import model.MoodCheckin;
import util.JsonMapper;

/**
 * /api/mood
 * GET  ?tanggal=yyyy-MM-dd (opsional) : riwayat mood Ibu yang login
 * POST skala_mood=senang|netral|lelah|cemas|sedih : catat mood baru
 */
@WebServlet(name = "MoodController", urlPatterns = {"/api/mood"})
public class MoodController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesGet(HttpServletRequest req) throws PostpartumException {
        Ibu ibu = butuhRole(req, Ibu.class);
        return JsonMapper.daftar(new MoodCheckinDAO().ambilByIbu(ibu.getIdIbu(), paramTanggal(req, "tanggal")),
                JsonMapper::mood);
    }

    @Override
    protected Object prosesPost(HttpServletRequest req) throws PostpartumException {
        Ibu ibu = butuhRole(req, Ibu.class);
        MoodCheckin mood = ibu.catatMood(param(req, "skala_mood"));
        mood.simpanData();
        mood.tampilkanDetail();
        return JsonMapper.mood(mood);
    }
}
