package dao;

import exception.PostpartumException;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Ibu;
import model.MoodCheckin;

public class MoodCheckinDAO extends BaseDAO<MoodCheckin> {

    @Override
    protected MoodCheckin petakan(ResultSet rs) throws SQLException, PostpartumException {
        MoodCheckin m = new MoodCheckin();
        m.setIdRiwayatCheckin(rs.getInt("id_riwayat_checkin"));
        Ibu ibu = new Ibu();
        ibu.setIdIbu(rs.getInt("id_ibu"));
        m.setIbu(ibu);
        m.setTanggal(rs.getDate("tanggal"));
        m.setWaktu(rs.getTime("waktu"));
        m.setSkalaMood(rs.getString("skala_mood"));
        return m;
    }

    public boolean simpan(MoodCheckin m) throws PostpartumException {
        m.setIdRiwayatCheckin(insert("INSERT INTO mood_checkin (id_ibu, tanggal, waktu, skala_mood) VALUES (?,?,?,?)",
                m.getIbu().getIdIbu(), m.getTanggal(), m.getWaktu(), m.getSkalaMood()));
        return m.getIdRiwayatCheckin() > 0;
    }

    public boolean perbarui(MoodCheckin m) throws PostpartumException {
        return update("UPDATE mood_checkin SET skala_mood = ? WHERE id_riwayat_checkin = ? AND id_ibu = ?",
                m.getSkalaMood(), m.getIdRiwayatCheckin(), m.getIbu().getIdIbu()) > 0;
    }

    /** Riwayat mood milik ibu, terbaru dulu. tanggal = null berarti semua tanggal. */
    public List<MoodCheckin> ambilByIbu(int idIbu, Date tanggal) throws PostpartumException {
        if (tanggal == null) {
            return query("SELECT * FROM mood_checkin WHERE id_ibu = ? ORDER BY tanggal DESC, waktu DESC", idIbu);
        }
        return query("SELECT * FROM mood_checkin WHERE id_ibu = ? AND tanggal = ? ORDER BY waktu DESC", idIbu, tanggal);
    }

    /** Jumlah check-in per skala mood (untuk statistik admin). Urutan mengikuti MoodCheckin.SKOR_MOOD. */
    public Map<String, Integer> hitungPerSkala() throws PostpartumException {
        Map<String, Integer> hasil = new LinkedHashMap<>();
        for (String key : MoodCheckin.SKOR_MOOD.keySet()) {
            hasil.put(key, 0);
        }
        for (MoodCheckin m : query("SELECT * FROM mood_checkin")) {
            hasil.merge(m.getSkalaMood(), 1, Integer::sum);
        }
        return hasil;
    }
}
