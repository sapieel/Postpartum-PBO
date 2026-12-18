// ============================================================
// POSTPARTUM CARE — TENAGA MEDIS PANEL
// Dashboard, permintaan konsultasi, jadwal, dan profil.
// ============================================================

const PRO_DATA_STORAGE_KEY = 'postpartumProData';
const PRO_DAY_NAMES = ['Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu', 'Minggu'];
const PRO_DEFAULT_SLOTS = ['09:00', '10:00', '11:00', '14:00', '16:30', '19:30'];
const PRO_MONTHS_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

let proUser = null;
let proKey = '';
let proStore = null;
let proDraftAvatar = '';
let activeProRequestId = null;

// --- Helpers ---
function escapeProHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, ch => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[ch]));
}

function slugifyProKey(value) {
  return String(value || '')
    .toLowerCase()
    .split('@')[0]
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '');
}

function formatProDate(value) {
  if (!value) return '-';
  const date = new Date(`${value}T00:00:00`);
  if (Number.isNaN(date.getTime())) return value;
  return `${date.getDate()} ${PRO_MONTHS_SHORT[date.getMonth()]} ${date.getFullYear()}`;
}

function formatProRupiah(value) {
  const amount = Number(value);
  if (!amount) return '-';
  return 'Rp ' + amount.toLocaleString('id-ID');
}

function proStatusClass(status) {
  return {
    Menunggu: 'waiting',
    Dikonfirmasi: 'confirmed',
    Selesai: 'completed',
    Dibatalkan: 'cancelled'
  }[status] || 'draft';
}

function sortByCreatedDesc(items) {
  return items.slice().sort((a, b) => {
    const aTime = new Date(a.createdAt || 0).getTime();
    const bTime = new Date(b.createdAt || 0).getTime();
    return bTime - aTime;
  });
}

function sortBySchedule(items) {
  return items.slice().sort((a, b) => `${a.date} ${a.time}`.localeCompare(`${b.date} ${b.time}`));
}

// --- Data Store ---
function defaultProProfile() {
  const isKnownPro = proKey === 'rina-kusuma';
  return {
    name: (proUser && proUser.name) || 'Tenaga Medis',
    email: (proUser && proUser.email) || '',
    specialization: (proUser && proUser.specialization) ||
      (isKnownPro ? 'Psikolog Klinis Perinatal & Trauma Salin' : 'Tenaga Profesional Perinatal'),
    license: isKnownPro ? 'SIP: 1029/PSI/2020' : 'Belum terdaftar',
    fee: isKnownPro ? 'Rp 200.000 / sesi' : 'Menyesuaikan',
    phone: (proUser && proUser.phone) || '',
    bio: (proUser && proUser.bio) || '',
    avatar: (proUser && proUser.avatar) || '',
    verified: isKnownPro
  };
}

function defaultProAvailability() {
  return PRO_DAY_NAMES.map((day, index) => ({
    day,
    active: index < 5,
    slots: index < 5 ? ['09:00', '14:00'] : []
  }));
}

function persistProStore(store) {
  try {
    localStorage.setItem(PRO_DATA_STORAGE_KEY, JSON.stringify(store));
  } catch (err) {
    console.error('Gagal menyimpan data tenaga medis:', err);
  }
}

function saveProStore() {
  persistProStore(proStore);
}

function getProStore() {
  let store = null;

  try {
    store = JSON.parse(localStorage.getItem(PRO_DATA_STORAGE_KEY));
  } catch {
    store = null;
  }

  if (!store || typeof store !== 'object') store = {};
  if (!store.profiles || typeof store.profiles !== 'object') store.profiles = {};
  if (!store.availability || typeof store.availability !== 'object') store.availability = {};

  if (!store.profiles[proKey]) {
    store.profiles[proKey] = defaultProProfile();
    store.availability[proKey] = defaultProAvailability();
    persistProStore(store);
  } else {
    const profileDefaults = defaultProProfile();
    Object.keys(profileDefaults).forEach(key => {
      if (store.profiles[proKey][key] === undefined) {
        store.profiles[proKey][key] = profileDefaults[key];
      }
    });
  }

  if (!Array.isArray(store.availability[proKey])) {
    store.availability[proKey] = defaultProAvailability();
  } else {
    const availabilityDefaults = defaultProAvailability();
    store.availability[proKey] = availabilityDefaults.map(day => {
      const storedDay = store.availability[proKey].find(item => item.day === day.day);
      return storedDay && Array.isArray(storedDay.slots)
        ? { day: day.day, active: Boolean(storedDay.active), slots: storedDay.slots }
        : day;
    });
  }

  return store;
}

function getProProfile() {
  return proStore.profiles[proKey];
}

function getProAvailability() {
  return proStore.availability[proKey];
}

function getMyConsultations() {
  return sortByCreatedDesc(getStoredConsultations().filter(item => item.proKey === proKey));
}

function seedProConsultations() {
  const list = getStoredConsultations();
  const mine = list.filter(item => item.proKey === proKey);
  if (mine.length) return;

  const profile = getProProfile();
  const now = Date.now();
  const feeAmount = Number(String(profile.fee).replace(/[^\d]/g, '')) || 200000;
  const seeds = [
    {
      ibuName: 'Ibu Rani',
      date: '2026-12-03',
      time: '14:00 WIB',
      media: 'Google Meet',
      notes: 'Merasa cemas menjelang malam dan sulit tidur sejak beberapa hari terakhir.',
      status: 'Menunggu',
      paymentMethod: 'Transfer Bank BCA'
    },
    {
      ibuName: 'Ibu Sinta',
      date: '2026-12-04',
      time: '10:00 WIB',
      media: 'WhatsApp Chat',
      notes: 'Ingin berkonsultasi tentang kelelahan dan pembagian waktu istirahat.',
      status: 'Dikonfirmasi',
      paymentMethod: 'QRIS'
    },
    {
      ibuName: 'Ibu Dewi',
      date: '2026-12-05',
      time: '16:30 WIB',
      media: 'Google Meet',
      notes: 'Membutuhkan pendampingan untuk rasa bersalah saat ingin beristirahat.',
      status: 'Menunggu',
      paymentMethod: 'GoPay'
    },
    {
      ibuName: 'Ibu Rani',
      date: '2026-11-28',
      time: '09:00 WIB',
      media: 'Google Meet',
      notes: 'Sesi tindak lanjut, kondisi membaik setelah latihan pernapasan.',
      status: 'Selesai',
      paymentMethod: 'Kartu Debit/Kredit'
    }
  ].map((item, index) => ({
    ...item,
    id: now - (index + 1) * 10000,
    proKey,
    proName: profile.name,
    fee: profile.fee,
    feeAmount,
    paymentAmount: feeAmount,
    paymentStatus: 'Dibayar',
    orderId: 'PC-SEED-' + String(index + 1).padStart(4, '0'),
    paidAt: new Date(now - (index + 1) * 3600000).toISOString(),
    createdAt: new Date(now - (index + 1) * 3600000).toISOString()
  }));

  saveConsultations([...seeds, ...list]);
}

// --- Rendering: Identitas & Statistik ---
function renderProIdentity() {
  const profile = getProProfile();
  const badge = document.getElementById('pro-verified-badge');
  const profileBadge = document.getElementById('pro-profile-verified');
  const spec = document.getElementById('pro-identity-spec');

  if (badge) {
    badge.className = `admin-status ${profile.verified ? 'ok' : 'draft'}`;
    badge.innerHTML = `<i class="fa-solid ${profile.verified ? 'fa-circle-check' : 'fa-hourglass-half'}" aria-hidden="true"></i> ${profile.verified ? 'Terverifikasi' : 'Menunggu Verifikasi'}`;
  }

  if (profileBadge) {
    profileBadge.className = `admin-status ${profile.verified ? 'ok' : 'draft'}`;
    profileBadge.innerHTML = `<i class="fa-solid ${profile.verified ? 'fa-circle-check' : 'fa-hourglass-half'}" aria-hidden="true"></i> ${profile.verified ? 'Terverifikasi' : 'Menunggu Verifikasi'}`;
  }

  if (spec) spec.innerText = profile.specialization || 'Tenaga Profesional Perinatal';
}

function renderProStats() {
  const container = document.getElementById('pro-stat-grid');
  if (!container) return;

  const mine = getMyConsultations();
  const stats = [
    {
      icon: 'fa-inbox',
      tone: 'rose',
      value: mine.filter(item => item.status === 'Menunggu').length,
      label: 'Permintaan Baru'
    },
    {
      icon: 'fa-calendar-day',
      tone: 'sun',
      value: mine.filter(item => item.status === 'Dikonfirmasi').length,
      label: 'Jadwal Mendatang'
    },
    {
      icon: 'fa-circle-check',
      tone: 'mint',
      value: mine.filter(item => item.status === 'Selesai').length,
      label: 'Konsultasi Selesai'
    },
    {
      icon: 'fa-user-group',
      tone: 'blush',
      value: new Set(mine.map(item => item.ibuName)).size,
      label: 'Ibu Terlayani'
    }
  ];

  container.innerHTML = stats.map(stat => `
    <div class="admin-stat-card">
      <span class="admin-stat-icon ${stat.tone}"><i class="fa-solid ${stat.icon}" aria-hidden="true"></i></span>
      <div>
        <strong class="admin-stat-value">${stat.value}</strong>
        <span class="admin-stat-label">${stat.label}</span>
      </div>
    </div>`).join('');
}

// --- Rendering: Konsultasi ---
function renderProRecentRequests() {
  const container = document.getElementById('pro-recent-list');
  if (!container) return;

  const recent = getMyConsultations().slice(0, 3);
  if (!recent.length) {
    container.innerHTML = `<div class="admin-empty">Belum ada permintaan konsultasi.</div>`;
    return;
  }

  container.innerHTML = recent.map(item => `
    <div class="admin-manage-item">
      <div class="admin-manage-main">
        <h4>${escapeProHtml(item.ibuName)}</h4>
        <p>${formatProDate(item.date)} • ${escapeProHtml(item.time)} • ${escapeProHtml(item.media)}</p>
      </div>
      <div class="admin-manage-side">
        <span class="admin-status ${proStatusClass(item.status)}">${item.status}</span>
        <button type="button" class="admin-icon-btn" title="Lihat detail" onclick="openProRequestDetail(${item.id})">
          <i class="fa-solid fa-eye" aria-hidden="true"></i>
        </button>
      </div>
    </div>`).join('');
}

function renderProUpcoming() {
  const container = document.getElementById('pro-upcoming-list');
  if (!container) return;

  const upcoming = sortBySchedule(getMyConsultations().filter(item => item.status === 'Dikonfirmasi'));
  if (!upcoming.length) {
    container.innerHTML = `<div class="admin-empty">Belum ada jadwal yang dikonfirmasi.</div>`;
    return;
  }

  container.innerHTML = upcoming.map(item => `
    <div class="admin-manage-item">
      <div class="admin-manage-main">
        <h4>${escapeProHtml(item.ibuName)}</h4>
        <p>${formatProDate(item.date)} • ${escapeProHtml(item.time)} • ${escapeProHtml(item.media)}</p>
      </div>
      <div class="admin-manage-side">
        <span class="admin-status confirmed">Dikonfirmasi</span>
        <button type="button" class="admin-icon-btn" title="Lihat detail" onclick="openProRequestDetail(${item.id})">
          <i class="fa-solid fa-eye" aria-hidden="true"></i>
        </button>
      </div>
    </div>`).join('');
}

function renderProRequests() {
  const body = document.getElementById('pro-requests-body');
  if (!body) return;

  const filter = document.getElementById('pro-request-filter')?.value || 'Semua';
  const mine = getMyConsultations();
  const filtered = filter === 'Semua' ? mine : mine.filter(item => item.status === filter);

  if (!filtered.length) {
    body.innerHTML = `<tr><td colspan="5" class="admin-empty">Belum ada permintaan pada status ini.</td></tr>`;
    return;
  }

  body.innerHTML = filtered.map(item => {
    const actions = [
      `<button type="button" class="admin-icon-btn" title="Lihat detail" onclick="openProRequestDetail(${item.id})"><i class="fa-solid fa-eye" aria-hidden="true"></i></button>`
    ];

    if (item.status === 'Menunggu') {
      actions.push(`<button type="button" class="admin-icon-btn is-active" title="Konfirmasi jadwal" onclick="updateProRequestStatus(${item.id}, 'Dikonfirmasi')"><i class="fa-solid fa-check" aria-hidden="true"></i></button>`);
    }

    if (item.status === 'Dikonfirmasi') {
      actions.push(`<button type="button" class="admin-icon-btn is-active" title="Tandai selesai" onclick="updateProRequestStatus(${item.id}, 'Selesai')"><i class="fa-solid fa-check-double" aria-hidden="true"></i></button>`);
    }

    if (item.status !== 'Selesai' && item.status !== 'Dibatalkan') {
      actions.push(`<button type="button" class="admin-icon-btn danger" title="Batalkan permintaan" onclick="cancelProRequest(${item.id})"><i class="fa-solid fa-xmark" aria-hidden="true"></i></button>`);
    }

    return `
      <tr>
        <td>
          <span class="admin-cell-title">${escapeProHtml(item.ibuName)}</span>
          <span class="admin-cell-sub">${escapeProHtml(item.notes)}</span>
        </td>
        <td>
          ${formatProDate(item.date)}
          <span class="admin-cell-sub">${escapeProHtml(item.time)}</span>
        </td>
        <td>${escapeProHtml(item.media)}</td>
        <td>
          <span class="admin-status ${proStatusClass(item.status)}">${item.status}</span>
          <span class="payment-status-chip ${item.paymentStatus === 'Dibayar' ? 'paid' : 'unpaid'}">
            <i class="fa-solid ${item.paymentStatus === 'Dibayar' ? 'fa-circle-check' : 'fa-hourglass-half'}" aria-hidden="true"></i>
            ${item.paymentStatus === 'Dibayar' ? 'Lunas' : 'Belum Bayar'}
          </span>
        </td>
        <td><div class="admin-actions">${actions.join('')}</div></td>
      </tr>`;
  }).join('');
}

function renderProConfirmedSessions() {
  const container = document.getElementById('pro-confirmed-list');
  if (!container) return;

  const confirmed = sortBySchedule(getMyConsultations().filter(item => item.status === 'Dikonfirmasi'));
  if (!confirmed.length) {
    container.innerHTML = `<div class="admin-empty">Belum ada sesi terkonfirmasi.</div>`;
    return;
  }

  container.innerHTML = confirmed.map(item => `
    <div class="admin-manage-item">
      <div class="admin-manage-main">
        <h4>${escapeProHtml(item.ibuName)}</h4>
        <p>${formatProDate(item.date)} • ${escapeProHtml(item.time)} • ${escapeProHtml(item.media)}</p>
      </div>
      <div class="admin-manage-side">
        <button type="button" class="admin-icon-btn" title="Lihat detail" onclick="openProRequestDetail(${item.id})">
          <i class="fa-solid fa-eye" aria-hidden="true"></i>
        </button>
      </div>
    </div>`).join('');
}

function refreshProConsultationViews() {
  renderProStats();
  renderProRecentRequests();
  renderProUpcoming();
  renderProRequests();
  renderProConfirmedSessions();
}

// --- Aksi Permintaan ---
function openProRequestDetail(id) {
  const item = getStoredConsultations().find(entry => entry.id === id && entry.proKey === proKey);
  if (!item) return;

  activeProRequestId = id;
  document.getElementById('pro-request-title').innerText = item.ibuName;
  document.getElementById('pro-request-body').innerHTML = `
    <div class="pro-request-detail-grid">
      <div class="pro-detail-item">
        <span>Jadwal</span>
        <strong>${formatProDate(item.date)}</strong>
      </div>
      <div class="pro-detail-item">
        <span>Jam</span>
        <strong>${escapeProHtml(item.time)}</strong>
      </div>
      <div class="pro-detail-item">
        <span>Media</span>
        <strong>${escapeProHtml(item.media)}</strong>
      </div>
      <div class="pro-detail-item">
        <span>Status</span>
        <strong>${item.status}</strong>
      </div>
      <div class="pro-detail-item">
        <span>Pembayaran</span>
        <strong>${escapeProHtml(item.paymentMethod || 'Belum tercatat')}${item.paymentAmount ? ` • ${formatProRupiah(item.paymentAmount)}` : ''}</strong>
      </div>
      <div class="pro-detail-item">
        <span>Status Bayar</span>
        <strong>
          <span class="admin-status ${item.paymentStatus === 'Dibayar' ? 'ok' : 'draft'}">
            <i class="fa-solid ${item.paymentStatus === 'Dibayar' ? 'fa-circle-check' : 'fa-hourglass-half'}" aria-hidden="true"></i>
            ${item.paymentStatus === 'Dibayar' ? 'Lunas' : 'Belum Dibayar'}
          </span>
        </strong>
      </div>
    </div>
    <div class="pro-detail-notes">
      <strong>Catatan dari ibu</strong>
      <p>${escapeProHtml(item.notes)}</p>
    </div>`;

  const actions = document.getElementById('pro-request-actions');
  const buttons = [];

  if (item.status === 'Menunggu') {
    buttons.push(`<button type="button" class="btn btn-primary" onclick="updateProRequestStatus(${id}, 'Dikonfirmasi')"><i class="fa-solid fa-check" aria-hidden="true"></i> Konfirmasi Jadwal</button>`);
  }

  if (item.status === 'Dikonfirmasi') {
    buttons.push(`<button type="button" class="btn btn-primary" onclick="updateProRequestStatus(${id}, 'Selesai')"><i class="fa-solid fa-check-double" aria-hidden="true"></i> Tandai Selesai</button>`);
  }

  if (item.status !== 'Selesai' && item.status !== 'Dibatalkan') {
    buttons.push(`<button type="button" class="btn btn-outline" onclick="cancelProRequest(${id})">Batalkan</button>`);
  }

  buttons.push(`<button type="button" class="btn btn-outline" onclick="closeProRequestDetail()">Tutup</button>`);
  actions.innerHTML = buttons.join('');

  document.getElementById('pro-request-modal').classList.add('open');
}

function closeProRequestDetail() {
  const modal = document.getElementById('pro-request-modal');
  if (modal) modal.classList.remove('open');
  activeProRequestId = null;
}

function handleProRequestModalBackdrop(event) {
  if (event.target.id === 'pro-request-modal') closeProRequestDetail();
}

async function updateProRequestStatus(id, status) {
  const consultations = getStoredConsultations();
  const item = consultations.find(entry => entry.id === id && entry.proKey === proKey);
  if (!item) return;

  // KonsultasiController -> Konsultasi.ubahStatus() -> TenagaProfesional.tanggapiKonsultasi()
  try {
    await API.post('api/konsultasi', { aksi: 'tanggapi', id_konsultasi: id, status });
  } catch (err) {
    showToast('Gagal memperbarui status: ' + err.message);
    return;
  }

  item.status = status;
  saveConsultations(consultations);
  closeProRequestDetail();
  refreshProConsultationViews();
  showToast(`Status permintaan menjadi ${status}.`);
}

function cancelProRequest(id) {
  const item = getStoredConsultations().find(entry => entry.id === id && entry.proKey === proKey);
  if (!item) return;

  showConfirm({
    title: 'Batalkan Permintaan?',
    message: `Permintaan dari ${item.ibuName} akan ditandai sebagai dibatalkan.`,
    confirmLabel: 'Ya, Batalkan',
    danger: true,
    icon: 'fa-xmark',
    onConfirm: () => updateProRequestStatus(id, 'Dibatalkan')
  });
}

// --- Jadwal & Ketersediaan ---
function renderProAvailability() {
  const container = document.getElementById('pro-availability-grid');
  if (!container) return;

  const availability = getProAvailability();
  container.innerHTML = availability.map(day => `
    <div class="pro-day-row ${day.active ? '' : 'is-off'}">
      <div class="pro-day-head">
        <label class="admin-switch" title="${day.active ? 'Nonaktifkan hari' : 'Aktifkan hari'}">
          <input type="checkbox" ${day.active ? 'checked' : ''} onchange="toggleProDay('${day.day}', this.checked)">
          <span class="admin-switch-slider"></span>
        </label>
        <span class="pro-day-name">${day.day}</span>
      </div>
      <div class="pro-slots">
        ${PRO_DEFAULT_SLOTS.map(slot => {
          const active = day.slots.includes(slot);
          return `<button type="button" class="pro-slot-chip ${active ? 'active' : ''}" onclick="toggleProSlot('${day.day}', '${slot}')">${slot}</button>`;
        }).join('')}
      </div>
    </div>`).join('');
}

function toggleProDay(day, checked) {
  const dayData = getProAvailability().find(item => item.day === day);
  if (!dayData) return;

  dayData.active = Boolean(checked);
  saveProStore();
  renderProAvailability();
  showToast(`Hari ${day} ${dayData.active ? 'diaktifkan' : 'dinonaktifkan'}.`);
}

function toggleProSlot(day, slot) {
  const dayData = getProAvailability().find(item => item.day === day);
  if (!dayData) return;

  if (dayData.slots.includes(slot)) {
    dayData.slots = dayData.slots.filter(item => item !== slot);
  } else {
    dayData.slots = [...dayData.slots, slot].sort();
  }

  saveProStore();
  renderProAvailability();
}

// --- Profil ---
function updateProAvatarPreview() {
  const preview = document.getElementById('pro-profile-avatar');
  if (!preview) return;

  const name = document.getElementById('pro-name-input')?.value.trim() || '';
  preview.innerHTML = '';
  preview.classList.toggle('has-photo', Boolean(proDraftAvatar));

  if (proDraftAvatar) {
    const img = document.createElement('img');
    img.src = proDraftAvatar;
    img.alt = 'Preview foto profil tenaga medis';
    preview.appendChild(img);
  } else {
    preview.innerText = name ? name.charAt(0).toUpperCase() : 'T';
  }

  const removeBtn = document.getElementById('pro-photo-remove');
  if (removeBtn) removeBtn.hidden = !proDraftAvatar;
}

function updateProBioCounter() {
  const bio = document.getElementById('pro-bio-input');
  const counter = document.getElementById('pro-bio-counter');
  if (bio && counter) counter.innerText = `${bio.value.length}/200`;
}

function initProProfileForm() {
  const profile = getProProfile();
  proDraftAvatar = profile.avatar || '';

  document.getElementById('pro-name-input').value = profile.name || '';
  document.getElementById('pro-email-input').value = profile.email || (proUser && proUser.email) || '';
  document.getElementById('pro-specialization-input').value = profile.specialization || '';
  document.getElementById('pro-license-input').value = profile.license || '';
  document.getElementById('pro-fee-input').value = profile.fee || '';
  document.getElementById('pro-phone-input').value = profile.phone || '';
  document.getElementById('pro-bio-input').value = profile.bio || '';
  document.getElementById('pro-profile-photo-input').value = '';

  updateProAvatarPreview();
  updateProBioCounter();
}

function handleProPhotoChange(event) {
  const file = event.target.files && event.target.files[0];
  if (!file) return;

  if (!file.type.startsWith('image/')) {
    showToast('Pilih file gambar (JPG/PNG).');
    event.target.value = '';
    return;
  }

  if (file.size > 5 * 1024 * 1024) {
    showToast('Ukuran foto maksimal 5 MB.');
    event.target.value = '';
    return;
  }

  const reader = new FileReader();
  reader.onload = () => {
    const img = new Image();
    img.onload = () => {
      const size = 256;
      const canvas = document.createElement('canvas');
      canvas.width = size;
      canvas.height = size;
      const ctx = canvas.getContext('2d');
      const scale = Math.max(size / img.width, size / img.height);
      const width = img.width * scale;
      const height = img.height * scale;

      ctx.drawImage(img, (size - width) / 2, (size - height) / 2, width, height);
      proDraftAvatar = canvas.toDataURL('image/jpeg', 0.85);
      updateProAvatarPreview();
      showToast('Foto profil siap disimpan.');
    };
    img.onerror = () => showToast('Gagal membaca gambar. Coba file lain.');
    img.src = reader.result;
  };
  reader.onerror = () => showToast('Gagal membaca file foto.');
  reader.readAsDataURL(file);
}

function removeProPhoto() {
  if (!proDraftAvatar) return;

  showConfirm({
    title: 'Hapus Foto Profil?',
    message: 'Foto profil akan dihapus saat perubahan disimpan.',
    confirmLabel: 'Ya, Hapus',
    danger: true,
    icon: 'fa-camera',
    onConfirm: () => {
      proDraftAvatar = '';
      const photoInput = document.getElementById('pro-profile-photo-input');
      if (photoInput) photoInput.value = '';

      updateProAvatarPreview();
      showToast('Foto profil akan dihapus saat disimpan.');
    }
  });
}

function saveProProfile(event) {
  event.preventDefault();

  const name = document.getElementById('pro-name-input').value.trim();
  const specialization = document.getElementById('pro-specialization-input').value.trim();
  const license = document.getElementById('pro-license-input').value.trim();
  const fee = document.getElementById('pro-fee-input').value.trim();
  const phone = document.getElementById('pro-phone-input').value.trim();
  const bio = document.getElementById('pro-bio-input').value.trim();

  if (!name) {
    showToast('Nama lengkap tidak boleh kosong.');
    return;
  }

  if (phone && !/^[0-9+\-\s()]{8,20}$/.test(phone)) {
    showToast('Format nomor telepon tidak valid.');
    return;
  }

  const profile = getProProfile();
  profile.name = name;
  profile.specialization = specialization;
  profile.license = license;
  profile.fee = fee;
  profile.phone = phone;
  profile.bio = bio;
  profile.avatar = proDraftAvatar || '';
  saveProStore();

  setAuthUser({
    ...proUser,
    name,
    avatar: proDraftAvatar || '',
    specialization,
    bio,
    phone,
    proKey
  });
  saveStoredProfile(proUser.email, {
    name,
    avatar: proDraftAvatar || '',
    specialization,
    bio,
    phone
  });

  proUser = getAuthUser();
  renderProIdentity();
  syncAuthUI();
  showToast('Profil tenaga medis berhasil diperbarui.');
}

// --- Tab Navigation ---
function switchProTab(tab) {
  document.querySelectorAll('#pro-tabs .admin-tab').forEach(button => {
    const isActive = button.dataset.tab === tab;
    button.classList.toggle('active', isActive);
    button.setAttribute('aria-selected', isActive ? 'true' : 'false');
  });

  document.querySelectorAll('.admin-tab-view').forEach(view => {
    view.classList.toggle('active', view.dataset.panel === tab);
  });

  const url = new URL(window.location.href);
  url.searchParams.set('tab', tab);
  window.history.replaceState({}, '', url);
}

// --- Init ---
function initTenagaMedis() {
  proUser = getAuthUser();
  if (!proUser || proUser.role !== 'pro') {
    window.location.replace('beranda.html');
    return;
  }

  proKey = proUser.proKey || slugifyProKey(proUser.email);
  proStore = getProStore();
  // Data konsultasi diambil dari database (bukan data contoh) bila server tersedia
  if (!konsultasiServerTersedia) seedProConsultations();

  renderProIdentity();
  renderProStats();
  renderProRecentRequests();
  renderProUpcoming();
  renderProRequests();
  renderProAvailability();
  renderProConfirmedSessions();
  initProProfileForm();

  const initialTab = new URLSearchParams(window.location.search).get('tab');
  if (['dashboard', 'permintaan', 'jadwal', 'edukasi', 'profil'].includes(initialTab)) {
    switchProTab(initialTab);
  }

  document.addEventListener('keydown', event => {
    if (event.key === 'Escape') closeProRequestDetail();
  });
}

let konsultasiServerTersedia = false;
syncKonsultasiDariServer()
  .then(() => { konsultasiServerTersedia = true; })
  .catch(err => console.error('Konsultasi server tidak dapat dimuat:', err))
  .finally(initTenagaMedis);

// ============================================================
// KONTEN EDUKASI — TenagaProfesional menyediakan KontenEdukasi
// EdukasiController: GET ?milik=saya, POST (tambah / perbarui)
// ============================================================
let proArticles = [];
let editingArticleId = null;

/** HTML artikel dari server -> teks biasa untuk diedit di textarea. */
function articleHtmlToText(html) {
  const withBreaks = String(html || '')
    .replace(/<br\s*\/?>/gi, '\n')
    .replace(/<li[^>]*>/gi, '- ')
    .replace(/<\/li>\s*/gi, '\n')
    .replace(/<\/(p|h[1-6]|ul|ol)>\s*/gi, '\n\n');
  const doc = new DOMParser().parseFromString(withBreaks, 'text/html');
  return (doc.body.textContent || '').trim();
}

function loadProArticles() {
  return API.get('api/edukasi', { milik: 'saya' })
    .then(list => {
      proArticles = list;
      renderProArticles();
    })
    .catch(err => showToast('Artikel belum bisa dimuat: ' + err.message));
}

function renderProArticles() {
  const body = document.getElementById('pro-articles-body');
  if (!body) return;

  const query = (document.getElementById('pro-article-search')?.value || '').toLowerCase().trim();
  const filtered = proArticles.filter(a =>
    `${a.judul} ${a.label_kategori} ${a.ringkasan}`.toLowerCase().includes(query));

  if (filtered.length === 0) {
    body.innerHTML = `<tr><td colspan="4" class="admin-empty">${proArticles.length
      ? 'Tidak ada artikel yang sesuai.'
      : 'Belum ada artikel. Klik "Tambah Artikel" untuk mulai menulis.'}</td></tr>`;
    return;
  }

  body.innerHTML = filtered.map(a => `
    <tr>
      <td>
        <span class="admin-cell-title">${escapeProHtml(a.judul)}</span>
        <span class="admin-cell-sub">${escapeProHtml(articleHtmlToText(a.ringkasan))}</span>
      </td>
      <td><span class="admin-tag">${escapeProHtml(a.label_kategori)}</span></td>
      <td>${escapeProHtml(a.waktu_baca_menit)} mnt baca</td>
      <td>
        <div class="admin-actions">
          <button type="button" class="admin-icon-btn" title="Edit artikel" onclick="openProArticleForm(${a.id_edukasi})">
            <i class="fa-solid fa-pen" aria-hidden="true"></i>
          </button>
          <a class="admin-icon-btn" title="Lihat di halaman Edukasi" href="edukasi.html">
            <i class="fa-solid fa-eye" aria-hidden="true"></i>
          </a>
        </div>
      </td>
    </tr>`).join('');
}

function openProArticleForm(id) {
  const article = proArticles.find(a => a.id_edukasi === id) || null;
  editingArticleId = article ? article.id_edukasi : null;

  document.getElementById('pro-article-title').innerText = article ? 'Edit Artikel' : 'Tambah Artikel';
  document.getElementById('pro-article-submit').innerText = article ? 'Simpan Perubahan' : 'Terbitkan Artikel';
  document.getElementById('pro-article-judul').value = article ? article.judul : '';
  document.getElementById('pro-article-kategori').value = article ? article.kategori : 'Mental';
  document.getElementById('pro-article-isi').value = article ? articleHtmlToText(article.isi_konten) : '';
  document.getElementById('pro-article-modal').classList.add('open');
  setTimeout(() => document.getElementById('pro-article-judul').focus(), 40);
}

function closeProArticleForm() {
  document.getElementById('pro-article-modal').classList.remove('open');
  editingArticleId = null;
}

function handleProArticleBackdrop(event) {
  if (event.target.id === 'pro-article-modal') closeProArticleForm();
}

async function submitProArticleForm(event) {
  event.preventDefault();
  const button = document.getElementById('pro-article-submit');
  const data = {
    judul: document.getElementById('pro-article-judul').value.trim(),
    kategori: document.getElementById('pro-article-kategori').value,
    isi: document.getElementById('pro-article-isi').value.trim()
  };
  const isEdit = editingArticleId !== null;
  if (isEdit) data.id_edukasi = editingArticleId;

  button.disabled = true;
  try {
    await API.post('api/edukasi', data);
    closeProArticleForm();
    await loadProArticles();
    showToast(isEdit ? 'Artikel berhasil diperbarui.' : 'Artikel berhasil diterbitkan.');
  } catch (err) {
    showToast('Gagal menyimpan artikel: ' + err.message);
  } finally {
    button.disabled = false;
  }
}

document.addEventListener('keydown', event => {
  if (event.key === 'Escape') closeProArticleForm();
});

loadProArticles();
