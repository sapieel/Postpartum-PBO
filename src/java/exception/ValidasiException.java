package exception;

/**
 * Dilempar ketika input pengguna tidak valid (kosong, format salah, nilai di luar pilihan).
 */
public class ValidasiException extends PostpartumException {

    private static final long serialVersionUID = 1L;

    public ValidasiException(String pesan) {
        super(pesan, 400, null);
    }
}
