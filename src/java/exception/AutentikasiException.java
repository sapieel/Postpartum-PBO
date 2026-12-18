package exception;

/**
 * Dilempar ketika login gagal, sesi habis, atau role tidak berhak membuka fitur.
 */
public class AutentikasiException extends PostpartumException {

    private static final long serialVersionUID = 1L;

    public AutentikasiException(String pesan) {
        super(pesan, 401, null);
    }
}
