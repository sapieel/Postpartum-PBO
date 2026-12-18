// ============================================================
// POSTPARTUM CARE — PENGHUBUNG KE CONTROLLER JAVA (MVC)
// View (HTML/JS) -> Controller (Servlet /api/...) -> Model (Java + JDBC)
// Semua request memakai session server; data dikirim sebagai form-urlencoded.
// ============================================================

const API = {
  async request(path, options = {}) {
    let res;
    try {
      res = await fetch(path, { credentials: 'same-origin', ...options });
    } catch (err) {
      throw new Error('Server tidak dapat dihubungi. Pastikan Tomcat berjalan.');
    }

    if (res.status === 401) {
      window.location.href = 'logout?expired=1';
      throw new Error('Sesi berakhir, silakan login kembali.');
    }

    let body;
    try {
      body = await res.json();
    } catch (err) {
      throw new Error('Respons server tidak valid.');
    }
    if (!body.ok) throw new Error(body.pesan || 'Terjadi kesalahan.');
    return body.data;
  },

  get(path, params = {}) {
    const query = new URLSearchParams(params).toString();
    return this.request(query ? `${path}?${query}` : path);
  },

  post(path, data = {}) {
    return this.request(path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
      body: new URLSearchParams(data).toString()
    });
  }
};

// --- Pemetaan data server (nama atribut class diagram) ke bentuk yang dipakai tampilan ---
const API_MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
const API_MOOD_COLORS = { senang: '#FBD9E5', netral: '#FBF4EB', lelah: '#F3CC97', cemas: '#F7C5D7', sedih: '#E4D3F2' };
const API_PAYMENT_LABELS = { bank: 'Transfer Bank', qris: 'QRIS', ewallet: 'E-Wallet', card: 'Kartu Debit/Kredit' };

function apiDate(tanggal, waktu) {
  return new Date(`${tanggal}T${waktu || '00:00:00'}`);
}

function apiTimeLabel(waktu) {
  return `${String(waktu || '').substring(0, 5)} WIB`;
}

function apiDayLabel(tanggal) {
  const d = apiDate(tanggal);
  const today = todayStamp();
  const prefix = tanggal === today ? 'Hari ini, ' : '';
  return `${prefix}${String(d.getDate()).padStart(2, '0')} ${API_MONTHS[d.getMonth()]}`;
}

function moodFromServer(m) {
  return {
    id: m.id_riwayat_checkin,
    date: apiDayLabel(m.tanggal),
    time: apiTimeLabel(m.waktu),
    moodKey: m.skala_mood,
    tags: 'Check-in harian',
    note: '-',
    color: API_MOOD_COLORS[m.skala_mood] || '#C43670',
    dayStamp: m.tanggal
  };
}

/** Baris pertama isi_catatan = judul, sisanya = isi jurnal. */
function journalFromServer(j) {
  const isi = j.isi_catatan || '';
  const pisah = isi.indexOf('\n');
  const title = pisah === -1 ? isi : isi.substring(0, pisah);
  const full = pisah === -1 ? '' : isi.substring(pisah + 1).trim();
  const d = apiDate(j.tanggal, j.waktu);
  return {
    id: j.id_jurnal,
    createdAt: d.getTime(),
    date: `${d.getDate()} ${API_MONTHS[d.getMonth()]} ${d.getFullYear()}`,
    title,
    tags: j.tags || [],
    snippet: full.length > 100 ? full.substring(0, 97) + '...' : full,
    full
  };
}

function konsultasiFromServer(k) {
  const bayar = k.pembayaran || {};
  const detail = String(bayar.detail_pembayaran || '');
  const [methodLabel, methodDetail] = detail.includes(' | ') ? detail.split(' | ') : [API_PAYMENT_LABELS[bayar.metode_bayar] || '', detail];
  const fee = `Rp ${Number(k.biaya_konsultasi).toLocaleString('id-ID')} / sesi`;
  return {
    id: k.id_konsultasi,
    proKey: k.pro_key,
    proName: k.nama_profesional,
    ibuName: k.nama_ibu,
    ibuEmail: k.email_ibu,
    date: k.tanggal_konsultasi,
    time: apiTimeLabel(k.waktu),
    media: k.media_komunikasi,
    notes: 'Tidak ada catatan tambahan.',
    status: k.status_interaksi,
    fee,
    feeAmount: k.biaya_konsultasi,
    paymentMethod: methodLabel,
    paymentDetail: methodDetail,
    paymentAmount: bayar.jumlah || k.biaya_konsultasi,
    paymentStatus: bayar.status_bayar || 'Belum Dibayar',
    orderId: bayar.order_id || '',
    paidAt: bayar.tanggal_bayar || '',
    createdAt: k.id_konsultasi // id makin besar = pengajuan makin baru
  };
}

function edukasiFromServer(e) {
  return {
    id: e.id_edukasi,
    title: e.judul,
    category: e.kategori,
    catLabel: e.label_kategori,
    author: e.penulis,
    readTime: `${e.waktu_baca_menit} mnt baca`,
    snippet: e.ringkasan,
    content: e.isi_konten
  };
}

/** Mengambil konsultasi dari server lalu menyimpannya ke localStorage yang dibaca halaman lama. */
async function syncKonsultasiDariServer() {
  const list = await API.get('api/konsultasi');
  const mapped = list.map(konsultasiFromServer);
  saveConsultations(mapped);
  return mapped;
}
