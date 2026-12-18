package dao;

import exception.PostpartumException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import model.Admin;
import model.KontenRelaksasi;

public class KontenRelaksasiDAO extends BaseDAO<KontenRelaksasi> {

    @Override
    protected KontenRelaksasi petakan(ResultSet rs) throws SQLException, PostpartumException {
        Admin admin = new Admin();
        admin.setIdAdmin(rs.getInt("id_admin"));
        KontenRelaksasi k = new KontenRelaksasi(admin, rs.getString("judul"), rs.getString("tipe_file"),
                rs.getString("file_url"));
        k.setIdRelaksasi(rs.getInt("id_relaksasi"));
        return k;
    }

    public boolean simpan(KontenRelaksasi k) throws PostpartumException {
        k.setIdRelaksasi(insert("INSERT INTO konten_relaksasi (id_admin, judul, tipe_file, file_url) VALUES (?,?,?,?)",
                k.getAdmin().getIdAdmin(), k.getJudul(), k.getTipeFile(), k.getFileUrl()));
        return k.getIdRelaksasi() > 0;
    }

    public boolean perbarui(KontenRelaksasi k) throws PostpartumException {
        return update("UPDATE konten_relaksasi SET judul = ?, tipe_file = ?, file_url = ? WHERE id_relaksasi = ?",
                k.getJudul(), k.getTipeFile(), k.getFileUrl(), k.getIdRelaksasi()) > 0;
    }

    public List<KontenRelaksasi> ambilSemua() throws PostpartumException {
        return query("SELECT * FROM konten_relaksasi ORDER BY id_relaksasi");
    }

    public KontenRelaksasi cariById(int id) throws PostpartumException {
        return querySatu("SELECT * FROM konten_relaksasi WHERE id_relaksasi = ?", id);
    }
}
