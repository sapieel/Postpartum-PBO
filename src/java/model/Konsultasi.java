package model;

import dao.KonsultasiDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Sesi konsultasi antara Ibu (berpartisipasi) dan TenagaProfesional (menanggapi).
 * Implementasi interface ManajemenData.
 */
public class Konsultasi implements ManajemenData {

    public static final String MENUNGGU = "Menunggu";
    public static final String DIKONFIRMASI = "Dikonfirmasi";
    public static final String SELESAI = "Selesai";
    public static final String DIBATALKAN = "Dibatalkan";

    /** Perpindahan status yang diperbolehkan (Map berisi Set). */
    private static final Map<String, Set<String>> TRANSISI = new HashMap<>();

    static {
        TRANSISI.put(MENUNGGU, new HashSet<>(Arrays.asList(DIKONFIRMASI, DIBATALKAN)));
        TRANSISI.put(DIKONFIRMASI, new HashSet<>(Arrays.asList(SELESAI, DIBATALKAN)));
        TRANSISI.put(SELESAI, Collections.<String>emptySet());
        TRANSISI.put(DIBATALKAN, Collections.<String>emptySet());
    }

    public static final List<String> MEDIA_VALID =
            Collections.unmodifiableList(Arrays.asList(
                    "Google Meet (Panggilan Video)", "WhatsApp Chat Interaktif", "Telepon Langsung"));

    private int id_konsultasi;
    private Ibu ibu;
    private TenagaProfesional profesional;
    private Date tanggal_konsultasi;
    private Time waktu;
    private String status_interaksi = MENUNGGU;
    private String media_komunikasi;
    private int biaya_konsultasi;

    public Konsultasi() {
        // dipakai Ibu.ajukanKonsultasi() dan DAO
    }

    @Override
    public boolean simpanData() throws PostpartumException {
        validasi();
        return new KonsultasiDAO().simpan(this);
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("Konsultasi #" + id_konsultasi + " " + tanggal_konsultasi + " " + waktu
                + " via " + media_komunikasi + " [" + status_interaksi + "] Rp" + biaya_konsultasi);
    }

    @Override
    public boolean perbaruiData() throws PostpartumException {
        return new KonsultasiDAO().perbarui(this);
    }

    /** Memastikan data lengkap sebelum disimpan. */
    public void validasi() throws ValidasiException {
        if (ibu == null || profesional == null) {
            throw new ValidasiException("Ibu dan tenaga profesional wajib dipilih");
        }
        if (tanggal_konsultasi == null || waktu == null) {
            throw new ValidasiException("Tanggal dan waktu konsultasi wajib diisi");
        }
        if (tanggal_konsultasi.toLocalDate().isBefore(LocalDate.now())) {
            throw new ValidasiException("Tanggal konsultasi tidak boleh sebelum hari ini");
        }
        if (biaya_konsultasi <= 0) {
            throw new ValidasiException("Biaya konsultasi tidak valid");
        }
    }

    /** Mengubah status sesuai aturan TRANSISI, mis. Menunggu -> Dikonfirmasi. */
    public void ubahStatus(String statusBaru) throws ValidasiException {
        Set<String> boleh = TRANSISI.get(status_interaksi);
        if (boleh == null || !boleh.contains(statusBaru)) {
            throw new ValidasiException("Status tidak bisa diubah dari " + status_interaksi + " ke " + statusBaru);
        }
        this.status_interaksi = statusBaru;
    }

    public int getIdKonsultasi() { return id_konsultasi; }
    public void setIdKonsultasi(int id) { this.id_konsultasi = id; }
    public Ibu getIbu() { return ibu; }
    public void setIbu(Ibu ibu) { this.ibu = ibu; }
    public TenagaProfesional getProfesional() { return profesional; }
    public void setProfesional(TenagaProfesional profesional) { this.profesional = profesional; }
    public Date getTanggalKonsultasi() { return tanggal_konsultasi; }
    public void setTanggalKonsultasi(Date tanggal) { this.tanggal_konsultasi = tanggal; }
    public Time getWaktu() { return waktu; }
    public void setWaktu(Time waktu) { this.waktu = waktu; }
    public String getStatusInteraksi() { return status_interaksi; }

    /** Dipakai DAO saat membaca dari database (tanpa cek transisi). */
    public void setStatusInteraksi(String status) throws ValidasiException {
        if (!TRANSISI.containsKey(status)) {
            throw new ValidasiException("Status konsultasi tidak dikenal: " + status);
        }
        this.status_interaksi = status;
    }

    public String getMediaKomunikasi() { return media_komunikasi; }

    public void setMediaKomunikasi(String media) throws ValidasiException {
        if (media == null || !MEDIA_VALID.contains(media.trim())) {
            throw new ValidasiException("Media komunikasi harus salah satu dari " + MEDIA_VALID);
        }
        this.media_komunikasi = media.trim();
    }

    public int getBiayaKonsultasi() { return biaya_konsultasi; }
    public void setBiayaKonsultasi(int biaya) { this.biaya_konsultasi = biaya; }
}
