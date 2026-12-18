# Postpartum Care - Tubes PBO Kelompok 8

Aplikasi web Java (Servlet + JDBC + MySQL) untuk pendampingan kesehatan mental ibu pascasalin.
Struktur kelas mengikuti class diagram `Diagram_ERD_Postpartum_App-Final`.

## Cara menjalankan
1. Start Apache dan MySQL di XAMPP.
2. phpMyAdmin > Import > pilih `database/db_postpartum.sql` > Go. (Script ini membuat ulang database `db_postpartum`.)
3. Buka folder ini di NetBeans (File > Open Project). Server: Apache Tomcat 9 (javax.servlet).
4. Pastikan `mysql-connector-j` ada di Libraries (klik kanan Libraries > Add JAR/Folder bila hilang).
5. Klik kanan project > Run. Buka `http://localhost:8080/PostpartumCare/`.
6. Cek koneksi tanpa Tomcat: klik kanan `src/java/TestKoneksi.java` > Run File.

## Akun dummy
| Role | Email | Password |
|---|---|---|
| Ibu | ibu.rani@postpartum.id | ibu123 |
| Admin | admin@postpartum.id | admin123 |
| Tenaga Profesional | rina.kusuma@postpartum.id, nurul.aisyah@postpartum.id, sarah.anindya@postpartum.id | pro123 |

## Struktur (MVC)
```
src/java/
  model/       MODEL  - kelas sesuai class diagram (Pengguna, Ibu, Admin, TenagaProfesional,
                         LayananDukungan, KontenEdukasi, KontenRelaksasi, Konsultasi, Pembayaran,
                         DailyJournal, MoodCheckin) + interface ManajemenData
  dao/         MODEL  - akses database JDBC (BaseDAO<T> generik + satu DAO per tabel)
  controller/  CONTROLLER - Servlet: /login, /logout, /register, /api/mood, /api/jurnal,
                         /api/konsultasi, /api/edukasi, /api/relaksasi, /api/layanan, /api/admin, /api/sesi
                         + AuthFilter (proteksi halaman di server)
  exception/   exception buatan sendiri
  util/        Json (penulis JSON) dan JsonMapper (model -> JSON untuk view)
  config/      Koneksi (JDBC) dan Keamanan (hash SHA-256)
web/           VIEW   - HTML/CSS/JS; js/api.js memanggil controller lewat fetch()
database/      db_postpartum.sql
```

Alur contoh (tenaga profesional menambah artikel): `tenaga-medis.html` tab **Konten Edukasi** > tombol
**Tambah Artikel** > POST `/api/edukasi` > `EdukasiController` > `TenagaProfesional.sediakanEdukasi()` >
`KontenEdukasi.simpanData()` > `KontenEdukasiDAO` > tabel `konten_edukasi`. Artikel langsung muncul di `edukasi.html`.
Profesional hanya bisa mengedit artikel miliknya sendiri (dicek di controller). Tidak ada hapus karena
`ManajemenData` di class diagram tidak punya method hapus.

Alur contoh (catat mood): `mood.html` > `api.js` POST `/api/mood` > `MoodController` >
`Ibu.catatMood()` > `MoodCheckin.simpanData()` > `MoodCheckinDAO` (JDBC) > tabel `mood_checkin`.

## Pemetaan rubrik
| Rubrik | Lokasi di kode |
|---|---|
| 1. Kesesuaian class diagram | Nama kelas, atribut (`id_ibu`, `tanggal_melahirkan`, `status_interaksi`, ...), method, dan relasi di `model/` sama dengan diagram. Relasi 1..0..* diwujudkan sebagai `List` di kelas induk (mis. `Ibu.daftarMood`) dan atribut objek di kelas anak (mis. `MoodCheckin.ibu`). Tabel database memakai nama kolom yang sama. |
| 2. Inheritance | `Ibu`, `Admin`, `TenagaProfesional` extends `Pengguna`; semua exception extends `PostpartumException`; semua DAO extends `BaseDAO<T>`; semua controller API extends `BaseController`. |
| 3. Abstract | `Pengguna` (abstract method `tampilkanProfil()`, `getHalamanUtama()`), `BaseDAO<T>` (abstract `petakan()`), `BaseController` (template method `prosesGet/prosesPost`). |
| 4. Interface | `ManajemenData` (`simpanData`, `tampilkanDetail`, `perbaruiData`) diimplementasikan `LayananDukungan`, `KontenRelaksasi`, `KontenEdukasi`, `Konsultasi`, `DailyJournal`, `MoodCheckin`. Juga `AuthFilter implements Filter`. |
| 5. Java Collection | `List`/`ArrayList` (asosiasi & hasil query), `Set`/`LinkedHashSet` (tag jurnal tanpa duplikat), `Map<String, Set<String>>` (aturan transisi status `Konsultasi`), `LinkedHashMap` (skala mood, kategori edukasi, statistik mood), `Map<Integer, Pembayaran>` (`PembayaranDAO.ambilPerKonsultasi`), `Collections.unmodifiableList`, stream `filter`. |
| 6. Exception | `exception/`: `PostpartumException` (induk, checked) > `ValidasiException`, `AutentikasiException`, `DataTidakDitemukanException`, `DatabaseException` (membungkus `SQLException`). Dilempar oleh setter/model/DAO, ditangkap terpusat di `BaseController` dan dikirim sebagai JSON `{ok:false, pesan}`. Transaksi `PembayaranDAO.simpan` memakai commit/rollback. |
| 7. MVC | Model = `model/` + `dao/`, View = `web/` (HTML/JS + `util/JsonMapper`), Controller = `controller/`. |
| 8. JDBC | `config/Koneksi`, `dao/BaseDAO` (PreparedStatement, ResultSet, generated keys, try-with-resources), transaksi di `PenggunaDAO.simpanProfesional` dan `PembayaranDAO.simpan`. |

## Catatan penyesuaian dengan class diagram
- Pengguna tidak punya atribut id di diagram, jadi tiap subclass memakai tabel sendiri (`ibu`, `admin`, `tenaga_profesional`) dengan id masing-masing; login mencari di ketiganya (`UNION ALL`).
- `DailyJournal` tidak punya atribut judul: baris pertama `isi_catatan` dipakai sebagai judul di tampilan.
- `MoodCheckin` hanya menyimpan `skala_mood`; faktor pemicu dan catatan di form mood tidak disimpan ke database karena tidak ada di diagram.
- `Konsultasi` tidak punya atribut catatan/keluhan, jadi isi "Keluhan" di form bantuan tidak disimpan.
- Biaya konsultasi diambil dari `LayananDukungan.estimasi_biaya` milik profesional (bukan dari browser).
- Method tambahan di luar diagram (helper): `getHalamanUtama()`, `getHariPemulihan()`, `Ibu.bayar()`, `Konsultasi.ubahStatus()/validasi()`, `TenagaProfesional.sediakanLayanan()/sediakanEdukasi()`, `Admin.tambahRelaksasi()`.
- Bagian yang masih memakai localStorage (belum ke database): foto/bio profil, jadwal ketersediaan profesional, form edit artikel/sesi di dashboard admin, voice note jurnal (IndexedDB).
