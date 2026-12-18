package dao;

import exception.PostpartumException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import model.LayananDukungan;
import model.TenagaProfesional;

public class LayananDukunganDAO extends BaseDAO<LayananDukungan> {

    private static final String SELECT = "SELECT l.*, t.nama AS nama_pro, t.email AS email_pro, t.spesialisasi "
            + "FROM layanan_dukungan l JOIN tenaga_profesional t ON t.id_profesional = l.id_profesional ";

    @Override
    protected LayananDukungan petakan(ResultSet rs) throws SQLException, PostpartumException {
        TenagaProfesional pro = new TenagaProfesional();
        pro.setIdProfesional(rs.getInt("id_profesional"));
        pro.setNama(rs.getString("nama_pro"));
        pro.setEmail(rs.getString("email_pro"));
        pro.setSpesialisasi(rs.getString("spesialisasi"));
        LayananDukungan l = new LayananDukungan(pro, rs.getString("nama_layanan"), rs.getString("deskripsi"),
                rs.getString("estimasi_biaya"), rs.getString("kontak"));
        l.setIdLayanan(rs.getInt("id_layanan"));
        return l;
    }

    public boolean simpan(LayananDukungan l) throws PostpartumException {
        l.setIdLayanan(insert("INSERT INTO layanan_dukungan (id_profesional, nama_layanan, deskripsi, estimasi_biaya, kontak) "
                + "VALUES (?,?,?,?,?)", l.getProfesional().getIdProfesional(), l.getNamaLayanan(), l.getDeskripsi(),
                l.getEstimasiBiaya(), l.getKontak()));
        return l.getIdLayanan() > 0;
    }

    public boolean perbarui(LayananDukungan l) throws PostpartumException {
        return update("UPDATE layanan_dukungan SET nama_layanan = ?, deskripsi = ?, estimasi_biaya = ?, kontak = ? "
                + "WHERE id_layanan = ?", l.getNamaLayanan(), l.getDeskripsi(), l.getEstimasiBiaya(), l.getKontak(),
                l.getIdLayanan()) > 0;
    }

    public List<LayananDukungan> ambilSemua() throws PostpartumException {
        return query(SELECT + "ORDER BY t.nama, l.id_layanan");
    }

    public List<LayananDukungan> ambilByProfesional(int idProfesional) throws PostpartumException {
        return query(SELECT + "WHERE l.id_profesional = ? ORDER BY l.id_layanan", idProfesional);
    }

    public LayananDukungan cariById(int id) throws PostpartumException {
        return querySatu(SELECT + "WHERE l.id_layanan = ?", id);
    }
}
