package util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import model.DailyJournal;
import model.Ibu;
import model.Konsultasi;
import model.KontenEdukasi;
import model.KontenRelaksasi;
import model.LayananDukungan;
import model.MoodCheckin;
import model.Pembayaran;
import model.Pengguna;
import model.TenagaProfesional;

/**
 * Mengubah objek model menjadi Map siap-JSON (bagian View pada MVC untuk response API).
 * Nama field mengikuti atribut class diagram.
 */
public final class JsonMapper {

    private JsonMapper() {
    }

    /** Mengubah setiap elemen koleksi dengan fungsi pemeta (generic + lambda). */
    public static <T> List<Map<String, Object>> daftar(Collection<T> data, Function<T, Map<String, Object>> pemeta) {
        List<Map<String, Object>> hasil = new ArrayList<>();
        for (T item : data) {
            hasil.add(pemeta.apply(item));
        }
        return hasil;
    }

    public static Map<String, Object> pengguna(Pengguna p) {
        Map<String, Object> m = Json.obj("nama", p.getNama(), "email", p.getEmail(), "role", p.getRole());
        // instanceof + downcasting untuk atribut khusus subclass
        if (p instanceof Ibu) {
            Ibu ibu = (Ibu) p;
            m.put("id_ibu", ibu.getIdIbu());
            m.put("tanggal_melahirkan", ibu.getTanggalMelahirkan());
            m.put("hari_pemulihan", ibu.getHariPemulihan());
        } else if (p instanceof TenagaProfesional) {
            TenagaProfesional t = (TenagaProfesional) p;
            m.put("id_profesional", t.getIdProfesional());
            m.put("spesialisasi", t.getSpesialisasi());
            m.put("pro_key", t.getProKey());
        } else if (p instanceof model.Admin) {
            m.put("id_admin", ((model.Admin) p).getIdAdmin());
        }
        m.put("halaman_utama", p.getHalamanUtama());
        return m;
    }

    public static Map<String, Object> mood(MoodCheckin m) {
        return Json.obj("id_riwayat_checkin", m.getIdRiwayatCheckin(), "tanggal", m.getTanggal(),
                "waktu", m.getWaktu(), "skala_mood", m.getSkalaMood(), "skor", m.getSkor());
    }

    public static Map<String, Object> jurnal(DailyJournal j) {
        return Json.obj("id_jurnal", j.getIdJurnal(), "tanggal", j.getTanggal(), "waktu", j.getWaktu(),
                "isi_catatan", j.getIsiCatatan(), "tag_perasaan", j.getTagPerasaan(), "tags", j.getTags());
    }

    public static Map<String, Object> konsultasi(Konsultasi k, Pembayaran bayar) {
        Map<String, Object> m = Json.obj(
                "id_konsultasi", k.getIdKonsultasi(),
                "tanggal_konsultasi", k.getTanggalKonsultasi(),
                "waktu", k.getWaktu(),
                "status_interaksi", k.getStatusInteraksi(),
                "media_komunikasi", k.getMediaKomunikasi(),
                "biaya_konsultasi", k.getBiayaKonsultasi(),
                "nama_ibu", k.getIbu().getNama(),
                "email_ibu", k.getIbu().getEmail(),
                "nama_profesional", k.getProfesional().getNama(),
                "pro_key", k.getProfesional().getProKey());
        m.put("pembayaran", bayar == null ? null : pembayaran(bayar));
        return m;
    }

    public static Map<String, Object> pembayaran(Pembayaran p) {
        return Json.obj("order_id", p.getOrderId(), "jumlah", p.getJumlah(), "metode_bayar", p.getMetodeBayar(),
                "detail_pembayaran", p.getDetailPembayaran(), "status_bayar", p.getStatusBayar(),
                "tanggal_bayar", p.getTanggalBayar());
    }

    public static Map<String, Object> edukasi(KontenEdukasi e) {
        return Json.obj("id_edukasi", e.getIdEdukasi(), "judul", e.getJudul(), "kategori", e.getKategori(),
                "label_kategori", e.getLabelKategori(), "isi_konten", e.getIsiKonten(),
                "ringkasan", e.getRingkasan(), "waktu_baca_menit", e.getWaktuBacaMenit(),
                "penulis", e.getProfesional().getNama(),
                "id_profesional", e.getProfesional().getIdProfesional());
    }

    public static Map<String, Object> relaksasi(KontenRelaksasi k) {
        return Json.obj("id_relaksasi", k.getIdRelaksasi(), "judul", k.getJudul(), "tipe_file", k.getTipeFile(),
                "file_url", k.getFileUrl());
    }

    public static Map<String, Object> layanan(LayananDukungan l) {
        return Json.obj("id_layanan", l.getIdLayanan(), "nama_layanan", l.getNamaLayanan(),
                "deskripsi", l.getDeskripsi(), "estimasi_biaya", l.getEstimasiBiaya(), "biaya", l.getBiayaAngka(),
                "kontak", l.getKontak(), "nama_profesional", l.getProfesional().getNama(),
                "spesialisasi", l.getProfesional().getSpesialisasi(), "pro_key", l.getProfesional().getProKey());
    }
}
