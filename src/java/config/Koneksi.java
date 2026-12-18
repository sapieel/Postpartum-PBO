package config;

import exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas JDBC untuk membuka koneksi ke database db_postpartum (MySQL XAMPP).
 */
public final class Koneksi {

    private static final String URL = "jdbc:mysql://localhost:3306/db_postpartum"
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "";

    private Koneksi() {
    }

    /**
     * Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources).
     *
     * @throws DatabaseException bila driver tidak ada atau MySQL belum dijalankan
     */
    public static Connection getConnection() throws DatabaseException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("Driver MySQL tidak ditemukan",
                    new SQLException("Tambahkan mysql-connector-j ke Libraries", e));
        } catch (SQLException e) {
            throw new DatabaseException("Gagal terhubung ke database (pastikan MySQL XAMPP aktif)", e);
        }
    }
}
