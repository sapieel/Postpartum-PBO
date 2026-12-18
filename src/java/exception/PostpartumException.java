package exception;

/**
 * Exception induk (checked) untuk seluruh kesalahan aplikasi Postpartum Care.
 * Semua exception buatan sendiri mewarisi kelas ini, sehingga controller
 * cukup menangkap PostpartumException untuk menampilkan pesan ke pengguna.
 */
public class PostpartumException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Kode HTTP yang dikirim controller ke browser bila exception ini terjadi. */
    private final int kodeHttp;

    public PostpartumException(String pesan) {
        this(pesan, 400, null);
    }

    public PostpartumException(String pesan, int kodeHttp, Throwable penyebab) {
        super(pesan, penyebab);
        this.kodeHttp = kodeHttp;
    }

    public int getKodeHttp() {
        return kodeHttp;
    }
}
