package dao;

import exception.PostpartumException;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import model.DailyJournal;
import model.Ibu;

public class DailyJournalDAO extends BaseDAO<DailyJournal> {

    @Override
    protected DailyJournal petakan(ResultSet rs) throws SQLException, PostpartumException {
        DailyJournal j = new DailyJournal();
        j.setIdJurnal(rs.getInt("id_jurnal"));
        Ibu ibu = new Ibu();
        ibu.setIdIbu(rs.getInt("id_ibu"));
        j.setIbu(ibu);
        j.setTanggal(rs.getDate("tanggal"));
        j.setWaktu(rs.getTime("waktu"));
        j.setIsiCatatan(rs.getString("isi_catatan"));
        j.setTagPerasaan(rs.getString("tag_perasaan"));
        return j;
    }

    public boolean simpan(DailyJournal j) throws PostpartumException {
        j.setIdJurnal(insert("INSERT INTO daily_journal (id_ibu, tanggal, waktu, isi_catatan, tag_perasaan) "
                + "VALUES (?,?,?,?,?)", j.getIbu().getIdIbu(), j.getTanggal(), j.getWaktu(),
                j.getIsiCatatan(), j.getTagPerasaan()));
        return j.getIdJurnal() > 0;
    }

    public boolean perbarui(DailyJournal j) throws PostpartumException {
        return update("UPDATE daily_journal SET isi_catatan = ?, tag_perasaan = ? WHERE id_jurnal = ? AND id_ibu = ?",
                j.getIsiCatatan(), j.getTagPerasaan(), j.getIdJurnal(), j.getIbu().getIdIbu()) > 0;
    }

    /** id_ibu ikut dicek agar Ibu tidak bisa menghapus jurnal milik orang lain. */
    public boolean hapus(int idJurnal, int idIbu) throws PostpartumException {
        return update("DELETE FROM daily_journal WHERE id_jurnal = ? AND id_ibu = ?", idJurnal, idIbu) > 0;
    }

    public DailyJournal cariById(int idJurnal, int idIbu) throws PostpartumException {
        return querySatu("SELECT * FROM daily_journal WHERE id_jurnal = ? AND id_ibu = ?", idJurnal, idIbu);
    }

    public List<DailyJournal> ambilByIbu(int idIbu, Date tanggal) throws PostpartumException {
        if (tanggal == null) {
            return query("SELECT * FROM daily_journal WHERE id_ibu = ? ORDER BY tanggal DESC, waktu DESC", idIbu);
        }
        return query("SELECT * FROM daily_journal WHERE id_ibu = ? AND tanggal = ? ORDER BY waktu DESC", idIbu, tanggal);
    }
}
