package model;

import dao.LayananDukunganDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.util.List;

/**
 * Layanan dukungan yang disediakan TenagaProfesional, dikelola Admin, dan dilihat Ibu.
 * Implementasi interface ManajemenData.
 */
public class LayananDukungan implements ManajemenData {

    private int id_layanan;
    private TenagaProfesional profesional;
    private String nama_layanan;
    private String deskripsi;
    private String estimasi_biaya;
    private String kontak;

    public LayananDukungan() {
        // dipakai DAO
    }

    public LayananDukungan(TenagaProfesional profesional, String nama_layanan, String deskripsi,
            String estimasi_biaya, String kontak) throws ValidasiException {
        this.profesional = profesional;
        setNamaLayanan(nama_layanan);
        this.deskripsi = deskripsi;
        setEstimasiBiaya(estimasi_biaya);
        this.kontak = kontak;
    }

    @Override
    public boolean simpanData() throws PostpartumException {
        return new LayananDukunganDAO().simpan(this);
    }

    @Override
    public void tampilkanDetail() {
        System.out.println(nama_layanan + " oleh " + (profesional == null ? "-" : profesional.getNama())
                + " | " + estimasi_biaya + " | kontak: " + kontak + "\n" + deskripsi);
    }

    @Override
    public boolean perbaruiData() throws PostpartumException {
        return new LayananDukunganDAO().perbarui(this);
    }

    /** Menampilkan seluruh layanan dukungan yang tersedia. */
    public void tampilkanDaftar() throws PostpartumException {
        List<LayananDukungan> daftar = new LayananDukunganDAO().ambilSemua();
        System.out.println("Daftar layanan dukungan (" + daftar.size() + "):");
        for (LayananDukungan l : daftar) {
            l.tampilkanDetail();
        }
    }

    /** Mengubah "Rp 200.000 / sesi" menjadi 200000. */
    public int getBiayaAngka() {
        String angka = estimasi_biaya == null ? "" : estimasi_biaya.replaceAll("[^0-9]", "");
        return angka.isEmpty() ? 0 : Integer.parseInt(angka);
    }

    public int getIdLayanan() { return id_layanan; }
    public void setIdLayanan(int id) { this.id_layanan = id; }
    public TenagaProfesional getProfesional() { return profesional; }
    public void setProfesional(TenagaProfesional profesional) { this.profesional = profesional; }
    public String getNamaLayanan() { return nama_layanan; }

    public void setNamaLayanan(String nama) throws ValidasiException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new ValidasiException("Nama layanan wajib diisi");
        }
        this.nama_layanan = nama.trim();
    }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public String getEstimasiBiaya() { return estimasi_biaya; }

    public void setEstimasiBiaya(String biaya) throws ValidasiException {
        if (biaya == null || !biaya.matches(".*\\d.*")) {
            throw new ValidasiException("Estimasi biaya harus berisi angka, mis. Rp 200.000 / sesi");
        }
        this.estimasi_biaya = biaya.trim();
    }

    public String getKontak() { return kontak; }
    public void setKontak(String kontak) { this.kontak = kontak; }
}
