package dao;

import config.Koneksi;
import exception.DatabaseException;
import exception.PostpartumException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Kelas abstrak generik untuk semua DAO (JDBC).
 * Menyediakan helper query/update dengan PreparedStatement sehingga setiap DAO
 * cukup menulis SQL dan cara memetakan satu baris ResultSet menjadi objek (method petakan).
 *
 * @param <T> tipe model yang dikelola DAO
 */
public abstract class BaseDAO<T> {

    /** Mengubah satu baris ResultSet menjadi objek model. */
    protected abstract T petakan(ResultSet rs) throws SQLException, PostpartumException;

    protected List<T> query(String sql, Object... params) throws PostpartumException {
        List<T> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca data", e);
        }
        return hasil;
    }

    /** Mengembalikan baris pertama atau null bila tidak ada. */
    protected T querySatu(String sql, Object... params) throws PostpartumException {
        List<T> hasil = query(sql, params);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** INSERT/UPDATE/DELETE dengan koneksi sendiri. Mengembalikan jumlah baris yang berubah. */
    protected int update(String sql, Object... params) throws PostpartumException {
        try (Connection con = Koneksi.getConnection()) {
            return update(con, sql, params);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan data", e);
        }
    }

    /** INSERT/UPDATE/DELETE memakai koneksi yang sudah ada (untuk transaksi). */
    protected int update(Connection con, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, params);
            return ps.executeUpdate();
        }
    }

    /** INSERT lalu mengembalikan id AUTO_INCREMENT yang baru dibuat. */
    protected int insert(Connection con, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    protected int insert(String sql, Object... params) throws PostpartumException {
        try (Connection con = Koneksi.getConnection()) {
            return insert(con, sql, params);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan data", e);
        }
    }

    private static void isiParameter(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
