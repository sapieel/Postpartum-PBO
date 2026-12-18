package controller;

import dao.DailyJournalDAO;
import exception.DataTidakDitemukanException;
import exception.PostpartumException;
import exception.ValidasiException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.DailyJournal;
import model.Ibu;
import util.Json;
import util.JsonMapper;

/**
 * /api/jurnal
 * GET  ?tanggal=yyyy-MM-dd (opsional) : daftar jurnal Ibu yang login
 * POST aksi=simpan&isi_catatan=...&tags=#cemas,#lelah
 * POST aksi=perbarui&id_jurnal=..&isi_catatan=..&tags=..
 * POST aksi=hapus&id_jurnal=..
 */
@WebServlet(name = "JurnalController", urlPatterns = {"/api/jurnal"})
public class JurnalController extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected Object prosesGet(HttpServletRequest req) throws PostpartumException {
        Ibu ibu = butuhRole(req, Ibu.class);
        return JsonMapper.daftar(new DailyJournalDAO().ambilByIbu(ibu.getIdIbu(), paramTanggal(req, "tanggal")),
                JsonMapper::jurnal);
    }

    @Override
    protected Object prosesPost(HttpServletRequest req) throws PostpartumException {
        Ibu ibu = butuhRole(req, Ibu.class);
        String aksi = paramOpsional(req, "aksi");
        switch (aksi.isEmpty() ? "simpan" : aksi) {
            case "simpan": {
                DailyJournal j = ibu.tulisJurnal(param(req, "isi_catatan"));
                isiTag(j, paramOpsional(req, "tags"));
                j.simpanData();
                return JsonMapper.jurnal(j);
            }
            case "perbarui": {
                DailyJournal j = cari(ibu, paramInt(req, "id_jurnal"));
                j.setIsiCatatan(param(req, "isi_catatan"));
                j.setTagPerasaan("");
                isiTag(j, paramOpsional(req, "tags"));
                j.perbaruiData();
                return JsonMapper.jurnal(j);
            }
            case "hapus": {
                DailyJournal j = cari(ibu, paramInt(req, "id_jurnal"));
                j.setIbu(ibu);
                return Json.obj("terhapus", j.hapusData());
            }
            default:
                throw new ValidasiException("Aksi '" + aksi + "' tidak dikenal");
        }
    }

    private static void isiTag(DailyJournal j, String tags) {
        for (String t : tags.split(",")) {
            j.tambahTag(t);
        }
    }

    private static DailyJournal cari(Ibu ibu, int id) throws PostpartumException {
        DailyJournal j = new DailyJournalDAO().cariById(id, ibu.getIdIbu());
        if (j == null) {
            throw new DataTidakDitemukanException("Jurnal", id);
        }
        j.setIbu(ibu);
        return j;
    }
}
