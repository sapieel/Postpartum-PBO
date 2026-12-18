package model;

import dao.KontenEdukasiDAO;
import dao.KontenRelaksasiDAO;
import dao.LayananDukunganDAO;
import dao.PenggunaDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin sistem. Mewarisi Pengguna.
 * Relasi: mengelola LayananDukungan dan KontenRelaksasi (1 .. 0..*).
 */
public class Admin extends Pengguna {

    private int id_admin;

    // Asosiasi "mengelola" pada class diagram
    private final List<LayananDukungan> daftarLayanan = new ArrayList<>();
    private final List<KontenRelaksasi> daftarRelaksasi = new ArrayList<>();

    /** Hasil kelolaAkunPengguna(): akun dikelompokkan per role. */
    private final Map<String, List<Pengguna>> akunPerRole = new LinkedHashMap<>();
    /** Catatan hasil verifikasiKonten(): konten yang belum lolos. */
    private final List<String> catatanVerifikasi = new ArrayList<>();

    public Admin() {
        super(ROLE_ADMIN);
    }

    public Admin(String nama, String email, String password) throws ValidasiException {
        super(nama, email, password, ROLE_ADMIN);
    }

    /** Memuat seluruh akun lalu mengelompokkannya per role (IBU, PROFESIONAL, ADMIN). */
    public void kelolaAkunPengguna() throws PostpartumException {
        akunPerRole.clear();
        for (Pengguna p : new PenggunaDAO().ambilSemua()) {
            akunPerRole.computeIfAbsent(p.getRole(), k -> new ArrayList<>()).add(p);
        }
    }

    /** Memuat fitur yang dikelola admin: layanan dukungan dan konten relaksasi. */
    public void kelolaFiturPengguna() throws PostpartumException {
        daftarLayanan.clear();
        daftarLayanan.addAll(new LayananDukunganDAO().ambilSemua());
        daftarRelaksasi.clear();
        daftarRelaksasi.addAll(new KontenRelaksasiDAO().ambilSemua());
    }

    /**
     * Memeriksa kelengkapan seluruh konten relaksasi dan edukasi.
     * Mengembalikan true bila semua konten valid; detail masalah ada di getCatatanVerifikasi().
     */
    public boolean verifikasiKonten() throws PostpartumException {
        catatanVerifikasi.clear();
        if (daftarRelaksasi.isEmpty()) {
            kelolaFiturPengguna();
        }
        for (KontenRelaksasi k : daftarRelaksasi) {
            if (!KontenRelaksasi.TIPE_VALID.contains(k.getTipeFile())) {
                catatanVerifikasi.add("Relaksasi '" + k.getJudul() + "': tipe file tidak didukung");
            }
            if (k.getFileUrl() == null || k.getFileUrl().trim().isEmpty()) {
                catatanVerifikasi.add("Relaksasi '" + k.getJudul() + "': file belum diunggah");
            }
        }
        for (KontenEdukasi e : new KontenEdukasiDAO().ambilSemua()) {
            if (e.getIsiKonten() == null || e.getIsiKonten().trim().length() < 50) {
                catatanVerifikasi.add("Edukasi '" + e.getJudul() + "': isi terlalu pendek");
            }
        }
        return catatanVerifikasi.isEmpty();
    }

    /** Menambah konten relaksasi baru yang dikelola admin ini. */
    public KontenRelaksasi tambahRelaksasi(String judul, String tipe_file, String file_url) throws ValidasiException {
        KontenRelaksasi k = new KontenRelaksasi(this, judul, tipe_file, file_url);
        daftarRelaksasi.add(k);
        return k;
    }

    @Override
    public void tampilkanProfil() {
        System.out.println("Profil Admin: " + nama + " (" + email + ")");
    }

    @Override
    public String getHalamanUtama() {
        return "admin.html";
    }

    public int getIdAdmin() { return id_admin; }
    public void setIdAdmin(int id_admin) { this.id_admin = id_admin; }
    public List<LayananDukungan> getDaftarLayanan() { return Collections.unmodifiableList(daftarLayanan); }
    public List<KontenRelaksasi> getDaftarRelaksasi() { return Collections.unmodifiableList(daftarRelaksasi); }
    public Map<String, List<Pengguna>> getAkunPerRole() { return Collections.unmodifiableMap(akunPerRole); }
    public List<String> getCatatanVerifikasi() { return Collections.unmodifiableList(catatanVerifikasi); }
}
