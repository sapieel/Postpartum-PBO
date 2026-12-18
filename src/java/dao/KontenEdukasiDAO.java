package dao;

import exception.PostpartumException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import model.KontenEdukasi;
import model.TenagaProfesional;

public class KontenEdukasiDAO extends BaseDAO<KontenEdukasi> {

    private static final String SELECT = "SELECT e.*, t.nama AS nama_pro, t.email AS email_pro, t.spesialisasi "
            + "FROM konten_edukasi e JOIN tenaga_profesional t ON t.id_profesional = e.id_profesional ";

    @Override
    protected KontenEdukasi petakan(ResultSet rs) throws SQLException, PostpartumException {
        TenagaProfesional pro = new TenagaProfesional();
        pro.setIdProfesional(rs.getInt("id_profesional"));
        pro.setNama(rs.getString("nama_pro"));
        pro.setEmail(rs.getString("email_pro"));
        pro.setSpesialisasi(rs.getString("spesialisasi"));
        KontenEdukasi e = new KontenEdukasi(pro, rs.getString("judul"), rs.getString("kategori"),
                rs.getString("isi_konten"));
        e.setIdEdukasi(rs.getInt("id_edukasi"));
        return e;
    }

    public boolean simpan(KontenEdukasi e) throws PostpartumException {
        e.setIdEdukasi(insert("INSERT INTO konten_edukasi (id_profesional, judul, kategori, isi_konten) VALUES (?,?,?,?)",
                e.getProfesional().getIdProfesional(), e.getJudul(), e.getKategori(), e.getIsiKonten()));
        return e.getIdEdukasi() > 0;
    }

    public boolean perbarui(KontenEdukasi e) throws PostpartumException {
        return update("UPDATE konten_edukasi SET judul = ?, kategori = ?, isi_konten = ? WHERE id_edukasi = ?",
                e.getJudul(), e.getKategori(), e.getIsiKonten(), e.getIdEdukasi()) > 0;
    }

    public List<KontenEdukasi> ambilSemua() throws PostpartumException {
        return query(SELECT + "ORDER BY e.id_edukasi");
    }

    /** Artikel milik satu tenaga profesional (relasi "menyediakan"), terbaru dulu. */
    public List<KontenEdukasi> ambilByProfesional(int idProfesional) throws PostpartumException {
        return query(SELECT + "WHERE e.id_profesional = ? ORDER BY e.id_edukasi DESC", idProfesional);
    }

    public KontenEdukasi cariById(int id) throws PostpartumException {
        return querySatu(SELECT + "WHERE e.id_edukasi = ?", id);
    }
}
