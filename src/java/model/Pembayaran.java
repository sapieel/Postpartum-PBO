package model;

import dao.PembayaranDAO;
import exception.PostpartumException;
import exception.ValidasiException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Pembayaran untuk satu Konsultasi (relasi 1 .. 1 "untuk"). Dibuat oleh Ibu (relasi "membayar").
 */
public class Pembayaran {

    public static final String BELUM_DIBAYAR = "Belum Dibayar";
    public static final String DIBAYAR = "Dibayar";

    public static final List<String> METODE_VALID =
            Collections.unmodifiableList(Arrays.asList("bank", "qris", "ewallet", "card"));

    private String order_id;
    private Konsultasi konsultasi;
    private int jumlah;
    private String metode_bayar;
    private String detail_pembayaran;
    private String status_bayar = BELUM_DIBAYAR;
    private Date tanggal_bayar;

    public Pembayaran() {
        // dipakai DAO
    }

    public Pembayaran(Konsultasi konsultasi, String metode_bayar, String detail_pembayaran) throws ValidasiException {
        this.konsultasi = konsultasi;
        this.order_id = buatOrderId();
        setMetodeBayar(metode_bayar);
        this.detail_pembayaran = detail_pembayaran;
        this.jumlah = konsultasi == null ? 0 : konsultasi.getBiayaKonsultasi();
    }

    /** Memvalidasi tagihan lalu menandai pembayaran lunas. */
    public boolean prosesPembayaran() throws ValidasiException {
        if (konsultasi == null) {
            throw new ValidasiException("Pembayaran harus terhubung ke konsultasi");
        }
        if (jumlah <= 0 || jumlah != konsultasi.getBiayaKonsultasi()) {
            throw new ValidasiException("Jumlah pembayaran tidak sesuai biaya konsultasi");
        }
        if (DIBAYAR.equals(status_bayar)) {
            throw new ValidasiException("Pembayaran " + order_id + " sudah lunas");
        }
        status_bayar = DIBAYAR;
        tanggal_bayar = Date.valueOf(LocalDate.now());
        return true;
    }

    /** Menyimpan pembayaran. Bila konsultasi belum tersimpan, keduanya disimpan dalam satu transaksi. */
    public boolean simpanData() throws PostpartumException {
        return new PembayaranDAO().simpan(this);
    }

    public void tampilkanDetail() {
        System.out.println("Pembayaran " + order_id + " Rp" + jumlah + " via " + metode_bayar
                + " (" + detail_pembayaran + ") - " + status_bayar);
    }

    private static String buatOrderId() {
        String tgl = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return "PC-" + tgl + "-" + ThreadLocalRandom.current().nextInt(1000, 10000);
    }

    public String getOrderId() { return order_id; }
    public void setOrderId(String order_id) { this.order_id = order_id; }

    /** Memakai order id dari halaman pembayaran bila formatnya benar (PC-yyyyMMdd-nnnn). */
    public void pakaiOrderIdDariForm(String id) {
        if (id != null && id.matches("PC-\\d{8}-\\d{4}")) {
            this.order_id = id;
        }
    }
    public Konsultasi getKonsultasi() { return konsultasi; }
    public void setKonsultasi(Konsultasi konsultasi) { this.konsultasi = konsultasi; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public String getMetodeBayar() { return metode_bayar; }

    public void setMetodeBayar(String metode) throws ValidasiException {
        if (metode == null || !METODE_VALID.contains(metode)) {
            throw new ValidasiException("Metode bayar harus salah satu dari " + METODE_VALID);
        }
        this.metode_bayar = metode;
    }

    public String getDetailPembayaran() { return detail_pembayaran; }
    public void setDetailPembayaran(String detail) { this.detail_pembayaran = detail; }
    public String getStatusBayar() { return status_bayar; }
    public void setStatusBayar(String status) { this.status_bayar = status; }
    public Date getTanggalBayar() { return tanggal_bayar; }
    public void setTanggalBayar(Date tanggal) { this.tanggal_bayar = tanggal; }
}
