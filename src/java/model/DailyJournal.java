package model;

import dao.DailyJournalDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Jurnal harian Ibu. Implementasi interface ManajemenData.
 * Tag disimpan sebagai Set agar tidak ada tag ganda, lalu digabung ke kolom tag_perasaan.
 */
public class DailyJournal implements ManajemenData {

    private static final int MAKS_ISI = 5000;

    private int id_jurnal;
    private Ibu ibu;
    private Date tanggal;
    private Time waktu;
    private String isi_catatan;
    private String tag_perasaan = "";

    private final Set<String> tags = new LinkedHashSet<>();

    public DailyJournal() {
        this.tanggal = Date.valueOf(LocalDate.now());
        this.waktu = Time.valueOf(LocalTime.now().withNano(0));
    }

    public DailyJournal(Ibu ibu, String isi_catatan) throws ValidasiException {
        this();
        this.ibu = ibu;
        setIsiCatatan(isi_catatan);
    }

    @Override
    public boolean simpanData() throws PostpartumException {
        return new DailyJournalDAO().simpan(this);
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("Jurnal " + tanggal + " " + waktu + " [" + tag_perasaan + "]\n" + isi_catatan);
    }

    @Override
    public boolean perbaruiData() throws PostpartumException {
        return new DailyJournalDAO().perbarui(this);
    }

    public boolean hapusData() throws PostpartumException {
        return new DailyJournalDAO().hapus(id_jurnal, ibu.getIdIbu());
    }

    /** Menambah satu tag perasaan, mis. "cemas" menjadi "#cemas". Tag ganda diabaikan. */
    public void tambahTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return;
        }
        String bersih = tag.trim().replaceAll("\\s+", "");
        tags.add(bersih.startsWith("#") ? bersih : "#" + bersih);
        tag_perasaan = String.join(", ", tags);
    }

    /** Menampilkan daftar jurnal milik ibu ini pada tanggal tertentu (null = semua). */
    public void tampilkanDaftar(Date tanggal) throws PostpartumException {
        List<DailyJournal> daftar = new DailyJournalDAO().ambilByIbu(ibu.getIdIbu(), tanggal);
        System.out.println("Daftar jurnal " + ibu.getNama() + " (" + daftar.size() + " data):");
        for (DailyJournal j : daftar) {
            j.tampilkanDetail();
        }
    }

    public int getIdJurnal() { return id_jurnal; }
    public void setIdJurnal(int id_jurnal) { this.id_jurnal = id_jurnal; }
    public Ibu getIbu() { return ibu; }
    public void setIbu(Ibu ibu) { this.ibu = ibu; }
    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }
    public Time getWaktu() { return waktu; }
    public void setWaktu(Time waktu) { this.waktu = waktu; }
    public String getIsiCatatan() { return isi_catatan; }

    public void setIsiCatatan(String isi) throws ValidasiException {
        if (isi == null || isi.trim().isEmpty()) {
            throw new ValidasiException("Isi jurnal tidak boleh kosong");
        }
        if (isi.length() > MAKS_ISI) {
            throw new ValidasiException("Isi jurnal maksimal " + MAKS_ISI + " karakter");
        }
        this.isi_catatan = isi.trim();
    }

    public String getTagPerasaan() { return tag_perasaan; }

    /** Dipakai DAO: memecah teks "#cemas, #lelah" kembali menjadi Set tag. */
    public void setTagPerasaan(String teks) {
        tags.clear();
        tag_perasaan = "";
        if (teks != null && !teks.trim().isEmpty()) {
            for (String t : Arrays.asList(teks.split(","))) {
                tambahTag(t);
            }
        }
    }

    public Set<String> getTags() { return Collections.unmodifiableSet(tags); }
}
