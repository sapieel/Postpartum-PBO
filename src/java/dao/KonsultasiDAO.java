package dao;

import exception.DatabaseException;
import exception.PostpartumException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import model.Ibu;
import model.Konsultasi;
import model.TenagaProfesional;

public class KonsultasiDAO extends BaseDAO<Konsultasi> {

    private static final String SELECT = "SELECT k.*, i.nama AS nama_ibu, i.email AS email_ibu, "
            + "t.nama AS nama_pro, t.email AS email_pro, t.spesialisasi "
            + "FROM konsultasi k JOIN ibu i ON i.id_ibu = k.id_ibu "
            + "JOIN tenaga_profesional t ON t.id_profesional = k.id_profesional ";

    private static final String INSERT = "INSERT INTO konsultasi (id_ibu, id_profesional, tanggal_konsultasi, waktu, "
            + "status_interaksi, media_komunikasi, biaya_konsultasi) VALUES (?,?,?,?,?,?,?)";

    @Override
    protected Konsultasi petakan(ResultSet rs) throws SQLException, PostpartumException {
        Ibu ibu = new Ibu();
        ibu.setIdIbu(rs.getInt("id_ibu"));
        ibu.setNama(rs.getString("nama_ibu"));
        ibu.setEmail(rs.getString("email_ibu"));

        TenagaProfesional pro = new TenagaProfesional();
        pro.setIdProfesional(rs.getInt("id_profesional"));
        pro.setNama(rs.getString("nama_pro"));
        pro.setEmail(rs.getString("email_pro"));
        pro.setSpesialisasi(rs.getString("spesialisasi"));

        Konsultasi k = new Konsultasi();
        k.setIdKonsultasi(rs.getInt("id_konsultasi"));
        k.setIbu(ibu);
        k.setProfesional(pro);
        k.setTanggalKonsultasi(rs.getDate("tanggal_konsultasi"));
        k.setWaktu(rs.getTime("waktu"));
        k.setStatusInteraksi(rs.getString("status_interaksi"));
        k.setMediaKomunikasi(rs.getString("media_komunikasi"));
        k.setBiayaKonsultasi(rs.getInt("biaya_konsultasi"));
        return k;
    }

    public boolean simpan(Konsultasi k) throws PostpartumException {
        try (Connection con = config.Koneksi.getConnection()) {
            return simpan(con, k);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan konsultasi", e);
        }
    }

    /** Versi transaksi: dipanggil PembayaranDAO dengan koneksi yang sama. */
    boolean simpan(Connection con, Konsultasi k) throws SQLException {
        k.setIdKonsultasi(insert(con, INSERT, k.getIbu().getIdIbu(), k.getProfesional().getIdProfesional(),
                k.getTanggalKonsultasi(), k.getWaktu(), k.getStatusInteraksi(), k.getMediaKomunikasi(),
                k.getBiayaKonsultasi()));
        return k.getIdKonsultasi() > 0;
    }

    public boolean perbarui(Konsultasi k) throws PostpartumException {
        return update("UPDATE konsultasi SET tanggal_konsultasi = ?, waktu = ?, status_interaksi = ?, "
                + "media_komunikasi = ? WHERE id_konsultasi = ?", k.getTanggalKonsultasi(), k.getWaktu(),
                k.getStatusInteraksi(), k.getMediaKomunikasi(), k.getIdKonsultasi()) > 0;
    }

    public Konsultasi cariById(int id) throws PostpartumException {
        return querySatu(SELECT + "WHERE k.id_konsultasi = ?", id);
    }

    public List<Konsultasi> ambilByIbu(int idIbu) throws PostpartumException {
        return query(SELECT + "WHERE k.id_ibu = ? ORDER BY k.id_konsultasi DESC", idIbu);
    }

    public List<Konsultasi> ambilByProfesional(int idProfesional) throws PostpartumException {
        return query(SELECT + "WHERE k.id_profesional = ? ORDER BY k.id_konsultasi DESC", idProfesional);
    }

    public List<Konsultasi> ambilSemua() throws PostpartumException {
        return query(SELECT + "ORDER BY k.id_konsultasi DESC");
    }
}
