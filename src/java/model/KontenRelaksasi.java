package model;

import dao.KontenRelaksasiDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Konten relaksasi (audio/video) yang dikelola Admin dan diputar Ibu.
 * Implementasi interface ManajemenData.
 */
public class KontenRelaksasi implements ManajemenData {

    public static final Set<String> TIPE_VALID =
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList("audio", "video")));

    private int id_relaksasi;
    private Admin admin;
    private String judul;
    private String tipe_file;
    private String file_url;

    public KontenRelaksasi() {
        // dipakai DAO
    }

    public KontenRelaksasi(Admin admin, String judul, String tipe_file, String file_url) throws ValidasiException {
        this.admin = admin;
        setJudul(judul);
        setTipeFile(tipe_file);
        this.file_url = file_url;
    }

    @Override
    public boolean simpanData() throws PostpartumException {
        return new KontenRelaksasiDAO().simpan(this);
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("Relaksasi #" + id_relaksasi + " " + judul + " (" + tipe_file + ") -> " + file_url);
    }

    @Override
    public boolean perbaruiData() throws PostpartumException {
        return new KontenRelaksasiDAO().perbarui(this);
    }

    /** Memastikan konten bisa diputar. Pemutaran sesungguhnya dilakukan elemen audio di browser. */
    public void putarAudio() throws ValidasiException {
        if (!"audio".equals(tipe_file)) {
            throw new ValidasiException("Konten '" + judul + "' bukan file audio");
        }
        if (file_url == null || file_url.trim().isEmpty()) {
            throw new ValidasiException("File audio '" + judul + "' belum tersedia");
        }
        System.out.println("Memutar audio: " + judul);
    }

    public int getIdRelaksasi() { return id_relaksasi; }
    public void setIdRelaksasi(int id) { this.id_relaksasi = id; }
    public Admin getAdmin() { return admin; }
    public void setAdmin(Admin admin) { this.admin = admin; }
    public String getJudul() { return judul; }

    public void setJudul(String judul) throws ValidasiException {
        if (judul == null || judul.trim().isEmpty()) {
            throw new ValidasiException("Judul relaksasi wajib diisi");
        }
        this.judul = judul.trim();
    }

    public String getTipeFile() { return tipe_file; }

    public void setTipeFile(String tipe) throws ValidasiException {
        String t = tipe == null ? "" : tipe.trim().toLowerCase();
        if (!TIPE_VALID.contains(t)) {
            throw new ValidasiException("Tipe file harus salah satu dari " + TIPE_VALID);
        }
        this.tipe_file = t;
    }

    public String getFileUrl() { return file_url; }
    public void setFileUrl(String file_url) { this.file_url = file_url; }
}
