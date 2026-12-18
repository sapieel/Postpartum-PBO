package model;

import dao.MoodCheckinDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catatan suasana hati harian Ibu. Implementasi interface ManajemenData.
 */
public class MoodCheckin implements ManajemenData {

    /** Pilihan skala mood (key dari mood.html) beserta skornya, urut dari paling positif. */
    public static final Map<String, Integer> SKOR_MOOD;

    static {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("senang", 5);
        m.put("netral", 4);
        m.put("lelah", 3);
        m.put("cemas", 2);
        m.put("sedih", 1);
        SKOR_MOOD = Collections.unmodifiableMap(m);
    }

    private int id_riwayat_checkin;
    private Ibu ibu;
    private Date tanggal;
    private Time waktu;
    private String skala_mood;

    public MoodCheckin() {
        this.tanggal = Date.valueOf(LocalDate.now());
        this.waktu = Time.valueOf(LocalTime.now().withNano(0));
    }

    public MoodCheckin(Ibu ibu, String skala_mood) throws ValidasiException {
        this();
        this.ibu = ibu;
        setSkalaMood(skala_mood);
    }

    @Override
    public boolean simpanData() throws PostpartumException {
        return new MoodCheckinDAO().simpan(this);
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("Mood " + tanggal + " " + waktu + " : " + skala_mood + " (skor " + getSkor() + ")");
    }

    @Override
    public boolean perbaruiData() throws PostpartumException {
        return new MoodCheckinDAO().perbarui(this);
    }

    /** Menampilkan riwayat mood milik ibu ini pada tanggal tertentu (null = semua tanggal). */
    public void tampilkanRiwayat(Date tanggal) throws PostpartumException {
        List<MoodCheckin> riwayat = new MoodCheckinDAO().ambilByIbu(ibu.getIdIbu(), tanggal);
        System.out.println("Riwayat mood " + ibu.getNama() + " (" + riwayat.size() + " data):");
        for (MoodCheckin m : riwayat) {
            m.tampilkanDetail();
        }
    }

    public int getSkor() {
        Integer skor = SKOR_MOOD.get(skala_mood);
        return skor == null ? 0 : skor;
    }

    public int getIdRiwayatCheckin() { return id_riwayat_checkin; }
    public void setIdRiwayatCheckin(int id) { this.id_riwayat_checkin = id; }
    public Ibu getIbu() { return ibu; }
    public void setIbu(Ibu ibu) { this.ibu = ibu; }
    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }
    public Time getWaktu() { return waktu; }
    public void setWaktu(Time waktu) { this.waktu = waktu; }
    public String getSkalaMood() { return skala_mood; }

    public void setSkalaMood(String skala) throws ValidasiException {
        String key = skala == null ? "" : skala.trim().toLowerCase();
        if (!SKOR_MOOD.containsKey(key)) {
            throw new ValidasiException("Skala mood harus salah satu dari " + SKOR_MOOD.keySet());
        }
        this.skala_mood = key;
    }
}
