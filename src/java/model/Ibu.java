package model;

import dao.PenggunaDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ibu pascasalin. Mewarisi Pengguna (inheritance).
 * Relasi: melakukan MoodCheckin, menulis DailyJournal, berpartisipasi Konsultasi,
 * membayar Pembayaran (1 .. 0..*), membaca KontenEdukasi, memutar KontenRelaksasi,
 * melihat LayananDukungan.
 */
public class Ibu extends Pengguna {

    private int id_ibu;
    private Date tanggal_melahirkan;

    // Asosiasi 1 .. 0..* pada class diagram (Java Collection)
    private final List<MoodCheckin> daftarMood = new ArrayList<>();
    private final List<DailyJournal> daftarJurnal = new ArrayList<>();
    private final List<Konsultasi> daftarKonsultasi = new ArrayList<>();
    private final List<Pembayaran> daftarPembayaran = new ArrayList<>();

    public Ibu() {
        super(ROLE_IBU);
    }

    public Ibu(String nama, String email, String password, Date tanggal_melahirkan) throws ValidasiException {
        super(nama, email, password, ROLE_IBU);
        setTanggalMelahirkan(tanggal_melahirkan);
    }

    /** Mendaftarkan akun Ibu baru ke database. */
    public boolean registrasi() throws PostpartumException {
        return new PenggunaDAO().simpanIbu(this);
    }

    /** Membuat MoodCheckin baru milik Ibu ini (belum disimpan, panggil simpanData()). */
    public MoodCheckin catatMood(String skala) throws ValidasiException {
        MoodCheckin mood = new MoodCheckin(this, skala);
        daftarMood.add(0, mood);
        return mood;
    }

    /** Membuat DailyJournal baru milik Ibu ini (belum disimpan, panggil simpanData()). */
    public DailyJournal tulisJurnal(String isi) throws ValidasiException {
        DailyJournal jurnal = new DailyJournal(this, isi);
        daftarJurnal.add(0, jurnal);
        return jurnal;
    }

    /** Membuat pengajuan Konsultasi baru dengan status awal "Menunggu". */
    public Konsultasi ajukanKonsultasi() {
        Konsultasi konsultasi = new Konsultasi();
        konsultasi.setIbu(this);
        daftarKonsultasi.add(0, konsultasi);
        return konsultasi;
    }

    /** Membuat Pembayaran untuk sebuah konsultasi (relasi "membayar"). */
    public Pembayaran bayar(Konsultasi konsultasi, String metode, String detail) throws ValidasiException {
        Pembayaran bayar = new Pembayaran(konsultasi, metode, detail);
        daftarPembayaran.add(0, bayar);
        return bayar;
    }

    public Date getTanggalMelahirkan() {
        return tanggal_melahirkan;
    }

    public void setTanggalMelahirkan(Date tanggal) throws ValidasiException {
        if (tanggal != null && tanggal.toLocalDate().isAfter(LocalDate.now())) {
            throw new ValidasiException("Tanggal melahirkan tidak boleh di masa depan");
        }
        this.tanggal_melahirkan = tanggal;
    }

    /** Jumlah hari sejak melahirkan, ditampilkan sebagai "Hari Pemulihan". */
    public long getHariPemulihan() {
        if (tanggal_melahirkan == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(tanggal_melahirkan.toLocalDate(), LocalDate.now());
    }

    @Override
    public void tampilkanProfil() {
        System.out.println("Profil Ibu: " + nama + " (" + email + "), hari pemulihan ke-" + getHariPemulihan());
    }

    @Override
    public String getHalamanUtama() {
        return "beranda.html";
    }

    public int getIdIbu() { return id_ibu; }
    public void setIdIbu(int id_ibu) { this.id_ibu = id_ibu; }

    /** List hanya-baca agar isi asosiasi tidak diubah dari luar sembarangan. */
    public List<MoodCheckin> getDaftarMood() { return Collections.unmodifiableList(daftarMood); }
    public List<DailyJournal> getDaftarJurnal() { return Collections.unmodifiableList(daftarJurnal); }
    public List<Konsultasi> getDaftarKonsultasi() { return Collections.unmodifiableList(daftarKonsultasi); }
    public List<Pembayaran> getDaftarPembayaran() { return Collections.unmodifiableList(daftarPembayaran); }
}
