
import config.Koneksi;
import java.sql.Connection;

public class TestKoneksi {
    public static void main(String[] args) {
        try (Connection conn = Koneksi.getConnection()) {
            System.out.println("KONEKSI DATABASE BERHASIL!");
            System.out.println("Database: "
                + conn.getCatalog());
        } catch (Exception e) {
            System.out.println("KONEKSI DATABASE GAGAL!");
            e.printStackTrace();
        }
    }
}
