package model;

import dao.KontenEdukasiDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Artikel edukasi yang disediakan TenagaProfesional dan dibaca Ibu.
 * Implementasi interface ManajemenData.
 */
public class KontenEdukasi implements ManajemenData {

    /** Kode kategori (dipakai filter di edukasi.html) dan label tampilannya. */
    public static final Map<String, String> KATEGORI;

    static {
        Map<String, String> k = new LinkedHashMap<>();
        k.put("Mental", "Kesehatan Mental");
        k.put("Fisik", "Pemulihan Fisik");
        k.put("Laktasi", "Menyusui & Bayi");
        k.put("Nutrisi", "Perawatan Diri & Nutrisi");
        KATEGORI = Collections.unmodifiableMap(k);
    }

    private static final int KATA_PER_MENIT = 200;
    private static final int MIN_ISI = 50;

    private int id_edukasi;
    private TenagaProfesional profesional;
    private String judul;
    private String kategori;
    private String isi_konten;

    /** Hasil cariKonten(kata). */
    private final List<KontenEdukasi> hasilPencarian = new ArrayList<>();

    public KontenEdukasi() {
        // dipakai DAO
    }

    public KontenEdukasi(TenagaProfesional profesional, String judul, String kategori, String isi_konten)
            throws ValidasiException {
        this.profesional = profesional;
        setJudul(judul);
        setKategori(kategori);
        setIsiKonten(isi_konten);
    }

    @Override
    public boolean simpanData() throws PostpartumException {
        return new KontenEdukasiDAO().simpan(this);
    }

    @Override
    public void tampilkanDetail() {
        System.out.println(judul + " [" + getLabelKategori() + "] oleh "
                + (profesional == null ? "-" : profesional.getNama()) + "\n" + getRingkasan());
    }

    @Override
    public boolean perbaruiData() throws PostpartumException {
        return new KontenEdukasiDAO().perbarui(this);
    }

    public void tampilkanDaftar() throws PostpartumException {
        for (KontenEdukasi k : new KontenEdukasiDAO().ambilSemua()) {
            k.tampilkanDetail();
        }
    }

    /** Mencari artikel yang judul/isinya mengandung kata kunci (tanpa membedakan huruf besar). */
    public void cariKonten(String kata) throws PostpartumException {
        String q = kata == null ? "" : kata.trim().toLowerCase();
        hasilPencarian.clear();
        hasilPencarian.addAll(new KontenEdukasiDAO().ambilSemua().stream()
                .filter(k -> k.getJudul().toLowerCase().contains(q) || k.getIsiKonten().toLowerCase().contains(q))
                .collect(Collectors.toList()));
    }

    /** Isi tanpa tag HTML, dipotong 140 karakter. */
    public String getRingkasan() {
        String teks = isi_konten == null ? "" : isi_konten.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        return teks.length() <= 140 ? teks : teks.substring(0, 137) + "...";
    }

    public int getWaktuBacaMenit() {
        String teks = isi_konten == null ? "" : isi_konten.replaceAll("<[^>]+>", " ").trim();
        int kata = teks.isEmpty() ? 0 : teks.split("\\s+").length;
        return Math.max(1, (int) Math.ceil(kata / (double) KATA_PER_MENIT));
    }

    public String getLabelKategori() {
        return KATEGORI.getOrDefault(kategori, kategori);
    }

    public int getIdEdukasi() { return id_edukasi; }
    public void setIdEdukasi(int id) { this.id_edukasi = id; }
    public TenagaProfesional getProfesional() { return profesional; }
    public void setProfesional(TenagaProfesional profesional) { this.profesional = profesional; }
    public String getJudul() { return judul; }

    public void setJudul(String judul) throws ValidasiException {
        if (judul == null || judul.trim().isEmpty()) {
            throw new ValidasiException("Judul edukasi wajib diisi");
        }
        this.judul = judul.trim();
    }

    public String getKategori() { return kategori; }

    public void setKategori(String kategori) throws ValidasiException {
        if (!KATEGORI.containsKey(kategori)) {
            throw new ValidasiException("Kategori harus salah satu dari " + KATEGORI.keySet());
        }
        this.kategori = kategori;
    }

    public String getIsiKonten() { return isi_konten; }

    /**
     * Mengubah teks biasa dari form menjadi HTML aman: karakter HTML di-escape,
     * lalu setiap paragraf (dipisah baris kosong) dibungkus &lt;p&gt;.
     */
    public static String teksKeHtml(String teks) {
        if (teks == null) {
            return "";
        }
        StringBuilder html = new StringBuilder();
        for (String paragraf : teks.trim().split("\\r?\\n\\s*\\r?\\n")) {
            String aman = paragraf.trim()
                    .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    .replace("\"", "&quot;").replace("'", "&#39;")
                    .replaceAll("\\r?\\n", "<br>");
            if (!aman.isEmpty()) {
                html.append("<p>").append(aman).append("</p>");
            }
        }
        return html.toString();
    }

    public void setIsiKonten(String isi) throws ValidasiException {
        if (isi == null || isi.trim().isEmpty()) {
            throw new ValidasiException("Isi konten wajib diisi");
        }
        if (isi.replaceAll("<[^>]+>", "").trim().length() < MIN_ISI) {
            throw new ValidasiException("Isi konten minimal " + MIN_ISI + " karakter");
        }
        this.isi_konten = isi.trim();
    }

    public List<KontenEdukasi> getHasilPencarian() { return Collections.unmodifiableList(hasilPencarian); }
}
