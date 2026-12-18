package exception;

/**
 * Dilempar ketika data yang dicari (pengguna, konsultasi, jurnal, dll.) tidak ada di database.
 */
public class DataTidakDitemukanException extends PostpartumException {

    private static final long serialVersionUID = 1L;

    public DataTidakDitemukanException(String namaData, Object id) {
        super(namaData + " dengan id " + id + " tidak ditemukan", 404, null);
    }
}
