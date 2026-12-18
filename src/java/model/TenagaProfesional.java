package model;

import exception.AutentikasiException;
import exception.PostpartumException;
import exception.ValidasiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tenaga profesional (psikolog, bidan, dokter). Mewarisi Pengguna.
 * Relasi: menyediakan LayananDukungan dan KontenEdukasi, menanggapi Konsultasi (1 .. 0..*).
 */
public class TenagaProfesional extends Pengguna {

    private int id_profesional;
    private String spesialisasi;

    // Asosiasi pada class diagram
    private final List<LayananDukungan> daftarLayanan = new ArrayList<>();
    private final List<KontenEdukasi> daftarEdukasi = new ArrayList<>();
    private final List<Konsultasi> daftarKonsultasi = new ArrayList<>();

    public TenagaProfesional() {
        super(ROLE_PROFESIONAL);
    }

    public TenagaProfesional(String nama, String email, String password, String spesialisasi)
            throws ValidasiException {
        super(nama, email, password, ROLE_PROFESIONAL);
        setSpesialisasi(spesialisasi);
    }

    /**
     * Menanggapi konsultasi. Status baru diisi lebih dulu lewat konsultasi.ubahStatus(...).
     * Profesional hanya boleh menanggapi konsultasi yang ditujukan kepadanya.
     */
    public boolean tanggapiKonsultasi(Konsultasi k) throws PostpartumException {
        if (k.getProfesional() == null || k.getProfesional().getIdProfesional() != id_profesional) {
            throw new AutentikasiException("Konsultasi ini bukan milik " + nama);
        }
        boolean berhasil = k.perbaruiData();
        if (berhasil && !daftarKonsultasi.contains(k)) {
            daftarKonsultasi.add(k);
        }
        return berhasil;
    }

    /** Membuat layanan dukungan baru milik profesional ini (relasi "menyediakan"). */
    public LayananDukungan sediakanLayanan(String nama_layanan, String deskripsi, String estimasi_biaya,
            String kontak) throws ValidasiException {
        LayananDukungan l = new LayananDukungan(this, nama_layanan, deskripsi, estimasi_biaya, kontak);
        daftarLayanan.add(l);
        return l;
    }

    /** Membuat konten edukasi baru milik profesional ini (relasi "menyediakan"). */
    public KontenEdukasi sediakanEdukasi(String judul, String kategori, String isi_konten) throws ValidasiException {
        KontenEdukasi e = new KontenEdukasi(this, judul, kategori, isi_konten);
        daftarEdukasi.add(e);
        return e;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) throws ValidasiException {
        if (spesialisasi == null || spesialisasi.trim().isEmpty()) {
            throw new ValidasiException("Spesialisasi wajib diisi");
        }
        this.spesialisasi = spesialisasi.trim();
    }

    /** Kunci unik untuk frontend, dari bagian depan email: rina.kusuma@... -> rina-kusuma. */
    public String getProKey() {
        if (email == null) {
            return "";
        }
        return email.split("@")[0].toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
    }

    @Override
    public void tampilkanProfil() {
        System.out.println("Profil Tenaga Profesional: " + nama + " - " + spesialisasi);
    }

    @Override
    public String getHalamanUtama() {
        return "tenaga-medis.html";
    }

    public int getIdProfesional() { return id_profesional; }
    public void setIdProfesional(int id_profesional) { this.id_profesional = id_profesional; }
    public List<LayananDukungan> getDaftarLayanan() { return Collections.unmodifiableList(daftarLayanan); }
    public List<KontenEdukasi> getDaftarEdukasi() { return Collections.unmodifiableList(daftarEdukasi); }
    public List<Konsultasi> getDaftarKonsultasi() { return Collections.unmodifiableList(daftarKonsultasi); }
}
