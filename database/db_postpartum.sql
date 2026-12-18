-- =====================================================================
-- Database Postpartum Care - Tubes PBO Kelompok 8
-- Disesuaikan 1:1 dengan class diagram (nama tabel/kolom = atribut kelas).
-- Import lewat phpMyAdmin: tab Import (tanpa memilih database dulu).
-- Akun dummy (password): ibu.rani@postpartum.id (ibu123), admin@postpartum.id (admin123),
--   rina.kusuma@postpartum.id / nurul.aisyah@postpartum.id / sarah.anindya@postpartum.id (pro123)
-- =====================================================================

DROP DATABASE IF EXISTS db_postpartum;
CREATE DATABASE db_postpartum CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_postpartum;

-- ===== Subclass Pengguna (atribut Pengguna: nama, email, password; role = nama tabel) =====
CREATE TABLE ibu (
  id_ibu             INT AUTO_INCREMENT PRIMARY KEY,
  nama               VARCHAR(100) NOT NULL,
  email              VARCHAR(100) NOT NULL UNIQUE,
  password           CHAR(64) NOT NULL,          -- hash SHA-256
  tanggal_melahirkan DATE
);

CREATE TABLE admin (
  id_admin INT AUTO_INCREMENT PRIMARY KEY,
  nama     VARCHAR(100) NOT NULL,
  email    VARCHAR(100) NOT NULL UNIQUE,
  password CHAR(64) NOT NULL
);

CREATE TABLE tenaga_profesional (
  id_profesional INT AUTO_INCREMENT PRIMARY KEY,
  nama           VARCHAR(100) NOT NULL,
  email          VARCHAR(100) NOT NULL UNIQUE,
  password       CHAR(64) NOT NULL,
  spesialisasi   VARCHAR(150) NOT NULL
);

-- ===== TenagaProfesional menyediakan LayananDukungan & KontenEdukasi =====
CREATE TABLE layanan_dukungan (
  id_layanan     INT AUTO_INCREMENT PRIMARY KEY,
  id_profesional INT NOT NULL,
  nama_layanan   VARCHAR(150) NOT NULL,
  deskripsi      TEXT,
  estimasi_biaya VARCHAR(50) NOT NULL,
  kontak         VARCHAR(100),
  FOREIGN KEY (id_profesional) REFERENCES tenaga_profesional(id_profesional) ON DELETE CASCADE
);

CREATE TABLE konten_edukasi (
  id_edukasi     INT AUTO_INCREMENT PRIMARY KEY,
  id_profesional INT NOT NULL,
  judul          VARCHAR(200) NOT NULL,
  kategori       VARCHAR(30) NOT NULL,
  isi_konten     TEXT NOT NULL,
  FOREIGN KEY (id_profesional) REFERENCES tenaga_profesional(id_profesional) ON DELETE CASCADE
);

-- ===== Admin mengelola KontenRelaksasi =====
CREATE TABLE konten_relaksasi (
  id_relaksasi INT AUTO_INCREMENT PRIMARY KEY,
  id_admin     INT NOT NULL,
  judul        VARCHAR(150) NOT NULL,
  tipe_file    VARCHAR(10) NOT NULL,
  file_url     VARCHAR(255),
  FOREIGN KEY (id_admin) REFERENCES admin(id_admin)
);

-- ===== Ibu berpartisipasi Konsultasi, TenagaProfesional menanggapi =====
CREATE TABLE konsultasi (
  id_konsultasi      INT AUTO_INCREMENT PRIMARY KEY,
  id_ibu             INT NOT NULL,
  id_profesional     INT NOT NULL,
  tanggal_konsultasi DATE NOT NULL,
  waktu              TIME NOT NULL,
  status_interaksi   VARCHAR(20) NOT NULL DEFAULT 'Menunggu',
  media_komunikasi   VARCHAR(50) NOT NULL,
  biaya_konsultasi   INT NOT NULL,
  FOREIGN KEY (id_ibu) REFERENCES ibu(id_ibu) ON DELETE CASCADE,
  FOREIGN KEY (id_profesional) REFERENCES tenaga_profesional(id_profesional) ON DELETE CASCADE
);

-- ===== Pembayaran 1 .. 1 Konsultasi =====
CREATE TABLE pembayaran (
  order_id          VARCHAR(30) PRIMARY KEY,
  id_konsultasi     INT NOT NULL UNIQUE,
  jumlah            INT NOT NULL,
  metode_bayar      VARCHAR(20) NOT NULL,
  detail_pembayaran VARCHAR(255),
  status_bayar      VARCHAR(20) NOT NULL,
  tanggal_bayar     DATE,
  FOREIGN KEY (id_konsultasi) REFERENCES konsultasi(id_konsultasi) ON DELETE CASCADE
);

-- ===== Ibu menulis DailyJournal & melakukan MoodCheckin =====
CREATE TABLE daily_journal (
  id_jurnal    INT AUTO_INCREMENT PRIMARY KEY,
  id_ibu       INT NOT NULL,
  tanggal      DATE NOT NULL,
  waktu        TIME NOT NULL,
  isi_catatan  TEXT NOT NULL,
  tag_perasaan VARCHAR(255),
  FOREIGN KEY (id_ibu) REFERENCES ibu(id_ibu) ON DELETE CASCADE
);

CREATE TABLE mood_checkin (
  id_riwayat_checkin INT AUTO_INCREMENT PRIMARY KEY,
  id_ibu             INT NOT NULL,
  tanggal            DATE NOT NULL,
  waktu              TIME NOT NULL,
  skala_mood         VARCHAR(10) NOT NULL,
  FOREIGN KEY (id_ibu) REFERENCES ibu(id_ibu) ON DELETE CASCADE
);

-- ===================== DATA DUMMY =====================
INSERT INTO ibu (nama, email, password, tanggal_melahirkan) VALUES
('Ibu Rani', 'ibu.rani@postpartum.id', '0afcc4ceb402b8df41f8430d3e47aa2eb463e8b2fa137d8959cb3e62b4d0b122', '2026-11-29');

INSERT INTO admin (nama, email, password) VALUES
('Administrator Sistem', 'admin@postpartum.id', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');

INSERT INTO tenaga_profesional (nama, email, password, spesialisasi) VALUES
('Rina Kusuma, M.Psi., Psikolog', 'rina.kusuma@postpartum.id', 'cb1513ece93b4a593042a5c181ab2e123260f197a51a92b758c1697839067669', 'Psikolog Klinis Perinatal & Trauma Salin'),
('Bidan Nurul Aisyah, S.Tr.Keb', 'nurul.aisyah@postpartum.id', 'cb1513ece93b4a593042a5c181ab2e123260f197a51a92b758c1697839067669', 'Konselor Laktasi & Pendampingan Nifas'),
('dr. Sarah Anindya, Sp.OG', 'sarah.anindya@postpartum.id', 'cb1513ece93b4a593042a5c181ab2e123260f197a51a92b758c1697839067669', 'Spesialis Obstetri & Ginekologi');

INSERT INTO layanan_dukungan (id_profesional, nama_layanan, deskripsi, estimasi_biaya, kontak) VALUES
(1, 'Konseling Psikologis Pascasalin', 'Pendampingan baby blues, kecemasan, dan rasa bersalah ibu baru.', 'Rp 200.000 / sesi', 'rina.kusuma@postpartum.id'),
(2, 'Konseling Laktasi & Nifas', 'Bantuan pelekatan menyusui, perawatan nifas, dan pola istirahat.', 'Rp 150.000 / sesi', 'nurul.aisyah@postpartum.id'),
(3, 'Konsultasi Obstetri Pascapersalinan', 'Pemeriksaan keluhan fisik pascapersalinan dan luka jahitan.', 'Rp 250.000 / sesi', 'sarah.anindya@postpartum.id');

INSERT INTO konten_edukasi (id_profesional, judul, kategori, isi_konten) VALUES
(3, 'Mengenali Baby Blues vs Depresi Pascapersalinan (PPD)', 'Mental',
 '<p>Setelah melahirkan, hampir 80% ibu mengalami apa yang disebut <strong>Baby Blues</strong>. Kondisi ini dipicu oleh penurunan drastis hormon estrogen dan progesteron setelah persalinan, ditambah dengan kelelahan fisik luar biasa dan penyesuaian peran baru.</p>
<h4>Ciri Khas Baby Blues:</h4>
<p>• Muncul pada hari ke-3 hingga ke-5 setelah persalinan.<br>
• Ditandai dengan suasana hati yang mudah berubah, menangis tiba-tiba tanpa sebab jelas, rasa cemas, dan lelah.<br>
• <em>Penting:</em> Gejala ini biasanya mereda secara alami dalam 10 hingga 14 hari seiring tubuh beradaptasi dan ibu mendapat istirahat yang cukup.</p>
<h4>Kapan Disebut Postpartum Depression (PPD)?</h4>
<p>Jika perasaan sedih mendalam, kehilangan minat, rasa bersalah berlebih, atau ketakutan bahwa diri sendiri tidak mampu mengurus bayi bertahan <strong>lebih dari 2 minggu</strong>, kondisi ini mengarah pada Depresi Pascapersalinan. Ini adalah kondisi medis nyata yang dapat diobati, bukan kelemahan iman atau kegagalan menjadi seorang ibu.</p>
<p><em>Rekomendasi:</em> Jangan ragu mengkomunikasikan apa yang Ibu rasakan kepada pasangan, keluarga, atau membuat janji temu dengan psikolog perinatal melalui direktori bantuan kami.</p>'),
(2, 'Panduan Merawat Luka Jahitan Caesar & Normal di Rumah', 'Fisik',
 '<p>Proses penyembuhan luka pascapersalinan, baik robekan perineum (persalinan normal) maupun sayatan operasi caesar, membutuhkan waktu rata-rata 4 hingga 6 minggu untuk pemulihan jaringan secara optimal.</p>
<h4>Perawatan Luka Caesar:</h4>
<p>• Jaga luka sayatan tetap bersih dan kering. Hindari menggosok area jahitan saat mandi.<br>
• Gunakan pakaian longgar berbahan katun lembut yang tidak menekan garis luka.<br>
• Topang perut dengan bantal kecil saat batuk atau tertawa untuk mengurangi tarikan pada otot dinding perut.</p>
<h4>Perawatan Luka Normal (Perineum):</h4>
<p>• Bersihkan dengan air bersih hangat dari arah depan ke belakang setiap selesai buang air.<br>
• Keringkan perlahan dengan cara ditepuk-tepuk memakai kain kassa atau handuk bersih lembut.<br>
• Ganti pembalut nifas secara teratur setiap 3-4 jam untuk mencegah kelembapan berlebih.</p>
<h4>Tanda Bahaya yang Harus Segera Diperiksakan:</h4>
<p>Segera hubungi bidan atau dokter jika terdapat demam >38°C, kemerahan yang meluas, nanah atau cairan berbau tajam keluar dari luka, atau nyeri perut hebat yang tidak mereda dengan obat pereda nyeri.</p>'),
(1, 'Mengatasi Rasa Bersalah Ketika Merasa Kewalahan & Butuh Jeda', 'Mental',
 '<p>Salah satu beban paling berat yang sering dipikul diam-diam oleh ibu baru adalah <em>mom guilt</em> atau rasa bersalah. Rasa bersalah muncul saat merasa lelah menggendong, ingin mandi lebih dari 5 menit, atau merasa belum bisa mencintai bayi secara instan.</p>
<h4>Mengapa Rasa Bersalah Muncul?</h4>
<p>Ekspektasi sosial di media sering kali melukiskan masa nifas sebagai momen yang selalu bahagia dan estetik. Padahal, realitanya penuh dengan darah nifas, kurang tidur, puting lecet, dan kekacauan jadwal.</p>
<h4>Langkah Praktis Melepaskan Beban:</h4>
<p>1. <strong>Ubah Pola Pikir:</strong> Mengambil jeda 15 menit bukan berarti menelantarkan bayi, melainkan mengisi ulang energimu agar tidak kelelahan mental.<br>
2. <strong>Bagi Tugas Secara Spesifik:</strong> Alih-alih berkata "bantu aku dong", katakan pada pasangan: "Tolong gendong bayi selama 30 menit ke depan, aku butuh tidur sejenak". Pasangan sering kali ingin membantu tetapi bingung apa yang harus dilakukan.<br>
3. <strong>Praktikkan Self-Compassion:</strong> Katakan pada dirimu: "Aku sedang belajar menjadi ibu baru, sama seperti bayiku yang sedang belajar hidup di dunia ini."</p>'),
(2, 'Posisi Menyusui yang Ergonomis & Nyaman untuk Punggung', 'Laktasi',
 '<p>Nyeri punggung bawah dan leher kaku adalah keluhan paling sering dialami ibu menyusui karena posisi membungkuk saat menyodorkan payudara ke mulut bayi.</p>
<h4>Kunci Utama Pelekatan & Ergonomi:</h4>
<p>• <strong>Bawa Bayi ke Payudara, Bukan Payudara ke Bayi:</strong> Gunakan bantal menyusui atau tumpukan bantal di bawah lengan agar tinggi bayi sejajar dengan puting susu tanpa Ibu perlu membungkuk.<br>
• <strong>Sandaran Punggung yang Kokoh:</strong> Selalu duduk di kursi atau tempat tidur dengan punggung tertopang tegak dan kaki menapak lantai atau bangku kecil.<br>
• <strong>Posisi Side-Lying (Berbaring Miring):</strong> Posisi ini sangat dianjurkan untuk menyusui di malam hari atau bagi ibu yang baru menjalani operasi caesar, karena tidak memberikan beban pada luka perut.</p>'),
(2, 'Pola Makan Pemulih Energi & Pelancar ASI Alami', 'Nutrisi',
 '<p>Masa nifas dan menyusui membutuhkan tambahan kalori sekitar 450–500 kkal per hari serta nutrisi padat untuk meregenerasi sel darah merah yang hilang saat melahirkan.</p>
<h4>Asupan Wajib Harian:</h4>
<p>• <strong>Zat Besi & Protein:</strong> Telur, daging tanpa lemak, ikan gabus/lele, tahu, tempe, dan bayam.<br>
• <strong>Hidrasi Cukup:</strong> Minum minimal 2,5 hingga 3 liter air putih hangat per hari. Selalu sediakan botol air di samping tempat menyusui.<br>
• <strong>Serat Mencegah Sembelit:</strong> Buah pepaya, pisang, gandum utuh (oatmeal), dan sayuran hijau sangat penting agar BAB tidak perlu mengejan dan menekan jahitan.</p>'),
(1, 'Kapan Waktu yang Tepat Menghubungi Tenaga Profesional?', 'Mental',
 '<p>Banyak ibu menunda mencari bantuan profesional karena takut dianggap lemah atau merasa masalahnya sepele. Mengetahui batasan kemampuan diri adalah tanda kecerdasan emosional.</p>
<h4>Indikator Segera Konsultasi:</h4>
<p>• Merasa mati rasa (numbness) dan sama sekali tidak bisa merasakan keterikatan emosi dengan bayi.<br>
• Serangan panik (jantung berdebar, napas tercekat) saat mendengar tangisan bayi.<br>
• Kesulitan tidur sama sekali bahkan ketika bayi sedang tidur lelap.<br>
• Muncul pikiran berulang yang menakutkan tentang melukai diri sendiri atau bayi.</p>
<p><em>Ingat:</em> Penanganan dini membuat proses pemulihan jauh lebih cepat dan mencegah gangguan berkembang menjadi kronis.</p>');

INSERT INTO konten_relaksasi (id_admin, judul, tipe_file, file_url) VALUES
(1, 'Pernapasan Tenang & Pelepasan Beban Pundak', 'audio', 'audio/pernapasan-tenang.mp3'),
(1, 'Afirmasi Kebaikan Diri Ibu Baru', 'audio', 'audio/afirmasi-ibu-baru.mp3'),
(1, 'Relaksasi Sebelum Tidur Singkat (Power Nap)', 'audio', 'audio/power-nap.mp3');

INSERT INTO mood_checkin (id_ibu, tanggal, waktu, skala_mood) VALUES
(1, '2026-12-10', '09:15:00', 'senang'),
(1, '2026-12-11', '14:20:00', 'lelah'),
(1, '2026-12-12', '11:00:00', 'netral');

-- Baris pertama isi_catatan dipakai sebagai judul jurnal di halaman journal.html
INSERT INTO daily_journal (id_ibu, tanggal, waktu, isi_catatan, tag_perasaan) VALUES
(1, '2026-12-10', '21:00:00', 'Hari pertama sendirian menjaga bayi\nRasanya campur aduk saat bayi menangis tanpa henti, tapi sore ini aku berhasil menenangkannya dengan gendongan samping.', '#cemas, #lelah');

INSERT INTO konsultasi (id_ibu, id_profesional, tanggal_konsultasi, waktu, status_interaksi, media_komunikasi, biaya_konsultasi) VALUES
(1, 1, '2026-12-20', '10:00:00', 'Menunggu', 'Google Meet (Panggilan Video)', 200000);

INSERT INTO pembayaran (order_id, id_konsultasi, jumlah, metode_bayar, detail_pembayaran, status_bayar, tanggal_bayar) VALUES
('PC-20261216-1001', 1, 200000, 'bank', 'Transfer Bank BCA | 8808 0000 2026 1216', 'Dibayar', '2026-12-16');
