package model;

import config.Keamanan;
import exception.ValidasiException;

/**
 * Kelas abstrak (class diagram: «abstract» Pengguna).
 * Induk dari Admin, TenagaProfesional, dan Ibu.
 */
public abstract class Pengguna {

    public static final String ROLE_IBU = "IBU";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PROFESIONAL = "PROFESIONAL";

    protected String nama;
    protected String email;
    /** Disimpan dalam bentuk hash SHA-256, bukan teks asli. */
    protected String password;
    protected String role;

    protected Pengguna(String role) {
        this.role = role;
    }

    protected Pengguna(String nama, String email, String password, String role) throws ValidasiException {
        this(role);
        setNama(nama);
        setEmail(email);
        setPasswordBaru(password);
    }

    /**
     * Mencocokkan email dan password dengan data akun ini.
     * Objek akun diambil dari database oleh PenggunaDAO.cariByEmail(email).
     */
    public boolean login(String email, String pass) {
        if (email == null || pass == null || this.email == null || this.password == null) {
            return false;
        }
        return this.email.equalsIgnoreCase(email.trim()) && this.password.equals(Keamanan.hash(pass));
    }

    public void tampilkanDetail() {
        System.out.println("[" + role + "] " + nama + " <" + email + ">");
    }

    public void logout() {
        System.out.println("Pengguna " + email + " logout");
    }

    /** Setiap subclass menampilkan profilnya sendiri (polymorphism). */
    public abstract void tampilkanProfil();

    /** Halaman tujuan setelah login, berbeda tiap role (polymorphism). */
    public abstract String getHalamanUtama();

    // ===== Getter & setter dengan validasi (encapsulation) =====
    public String getNama() { return nama; }

    public void setNama(String nama) throws ValidasiException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new ValidasiException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getEmail() { return email; }

    public void setEmail(String email) throws ValidasiException {
        if (email == null || !email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new ValidasiException("Format email tidak valid");
        }
        this.email = email.trim().toLowerCase();
    }

    /** Menerima password asli dari form, lalu menyimpannya sebagai hash. */
    public void setPasswordBaru(String passwordAsli) throws ValidasiException {
        if (passwordAsli == null || passwordAsli.length() < 6) {
            throw new ValidasiException("Password minimal 6 karakter");
        }
        this.password = Keamanan.hash(passwordAsli);
    }

    /** Dipakai DAO saat membaca hash dari database. */
    public void setPasswordHash(String hash) { this.password = hash; }

    public String getPassword() { return password; }

    public String getRole() { return role; }
}
