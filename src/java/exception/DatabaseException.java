package exception;

import java.sql.SQLException;

/**
 * Membungkus SQLException dari JDBC agar lapisan di atas DAO tidak bergantung pada java.sql.
 */
public class DatabaseException extends PostpartumException {

    private static final long serialVersionUID = 1L;

    public DatabaseException(String pesan, SQLException penyebab) {
        super(pesan + ": " + penyebab.getMessage(), 500, penyebab);
    }
}
