package dao;

import config.Koneksi;
import exception.DatabaseException;
import exception.PostpartumException;
import exception.ValidasiException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;
import model.Admin;
import model.Ibu;
import model.Pengguna;
import model.TenagaProfesional;

/**
 * DAO akun. Tiap subclass Pengguna punya tabelnya sendiri (ibu, admin, tenaga_profesional),
 * lalu digabung dengan UNION ALL saat login agar hasilnya polymorphic.
 */
public class PenggunaDAO extends BaseDAO<Pengguna> {

    private static final String SEMUA_AKUN =
            "SELECT 'IBU' AS role, id_ibu AS id, nama, email, password, tanggal_melahirkan, NULL AS spesialisasi FROM ibu "
            + "UNION ALL SELECT 'ADMIN', id_admin, nama, email, password, NULL, NULL FROM admin "
            + "UNION ALL SELECT 'PROFESIONAL', id_profesional, nama, email, password, NULL, spesialisasi "
            + "FROM tenaga_profesional";

    @Override
    protected Pengguna petakan(ResultSet rs) throws SQLException, PostpartumException {
        String role = rs.getString("role");
        Pengguna p;
        switch (role) {
            case Pengguna.ROLE_IBU:
                Ibu ibu = new Ibu();
                ibu.setIdIbu(rs.getInt("id"));
                ibu.setTanggalMelahirkan(rs.getDate("tanggal_melahirkan"));
                p = ibu;
                break;
            case Pengguna.ROLE_ADMIN:
                Admin admin = new Admin();
                admin.setIdAdmin(rs.getInt("id"));
                p = admin;
                break;
            default:
                TenagaProfesional pro = new TenagaProfesional();
                pro.setIdProfesional(rs.getInt("id"));
                pro.setSpesialisasi(rs.getString("spesialisasi"));
                p = pro;
        }
        p.setNama(rs.getString("nama"));
        p.setEmail(rs.getString("email"));
        p.setPasswordHash(rs.getString("password"));
        return p;
    }

    public Pengguna cariByEmail(String email) throws PostpartumException {
        return querySatu("SELECT * FROM (" + SEMUA_AKUN + ") akun WHERE email = ?",
                email == null ? "" : email.trim().toLowerCase());
    }

    public List<Pengguna> ambilSemua() throws PostpartumException {
        return query("SELECT * FROM (" + SEMUA_AKUN + ") akun ORDER BY role, nama");
    }

    public List<TenagaProfesional> ambilSemuaProfesional() throws PostpartumException {
        return query("SELECT * FROM (" + SEMUA_AKUN + ") akun WHERE role = 'PROFESIONAL' ORDER BY nama")
                .stream().map(p -> (TenagaProfesional) p).collect(Collectors.toList());
    }

    public TenagaProfesional cariProfesionalById(int id) throws PostpartumException {
        return (TenagaProfesional) querySatu(
                "SELECT * FROM (" + SEMUA_AKUN + ") akun WHERE role = 'PROFESIONAL' AND id = ?", id);
    }

    /** Mencari profesional berdasarkan proKey dari halaman bantuan.html (mis. "rina-kusuma"). */
    public TenagaProfesional cariProfesionalByKey(String proKey) throws PostpartumException {
        return ambilSemuaProfesional().stream()
                .filter(p -> p.getProKey().equals(proKey))
                .findFirst().orElse(null);
    }

    public Ibu cariIbuById(int id) throws PostpartumException {
        return (Ibu) querySatu("SELECT * FROM (" + SEMUA_AKUN + ") akun WHERE role = 'IBU' AND id = ?", id);
    }

    public boolean simpanIbu(Ibu ibu) throws PostpartumException {
        pastikanEmailBelumDipakai(ibu.getEmail());
        ibu.setIdIbu(insert("INSERT INTO ibu (nama, email, password, tanggal_melahirkan) VALUES (?,?,?,?)",
                ibu.getNama(), ibu.getEmail(), ibu.getPassword(), ibu.getTanggalMelahirkan()));
        return ibu.getIdIbu() > 0;
    }

    public boolean simpanProfesional(TenagaProfesional pro) throws PostpartumException {
        pastikanEmailBelumDipakai(pro.getEmail());
        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Profesional baru otomatis mendapat satu layanan dukungan default (dapat diubah admin).
                int id = insert(con, "INSERT INTO tenaga_profesional (nama, email, password, spesialisasi) VALUES (?,?,?,?)",
                        pro.getNama(), pro.getEmail(), pro.getPassword(), pro.getSpesialisasi());
                pro.setIdProfesional(id);
                update(con, "INSERT INTO layanan_dukungan (id_profesional, nama_layanan, deskripsi, estimasi_biaya, kontak) "
                        + "VALUES (?,?,?,?,?)", id, "Konsultasi " + pro.getSpesialisasi(),
                        "Sesi konsultasi daring bersama " + pro.getNama(), "Rp 150.000 / sesi", pro.getEmail());
                con.commit();
                return id > 0;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal registrasi tenaga profesional", e);
        }
    }

    private void pastikanEmailBelumDipakai(String email) throws PostpartumException {
        if (cariByEmail(email) != null) {
            throw new ValidasiException("Email " + email + " sudah terdaftar");
        }
    }
}
