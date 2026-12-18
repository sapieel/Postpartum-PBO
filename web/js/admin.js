// ============================================================
// POSTPARTUM CARE — ADMIN PANEL
// Dashboard, education management, relaxation & reminders,
// and professional directory (localStorage-backed).
// ============================================================

const ADMIN_STORAGE_KEY = 'postpartumAdminData';

const ARTICLE_CATEGORY_LABELS = {
  Mental: 'Kesehatan Mental',
  Fisik: 'Pemulihan Fisik',
  Laktasi: 'Menyusui & Bayi',
  Nutrisi: 'Perawatan Diri & Nutrisi'
};

const ARTICLE_CATEGORIES = [
  { value: 'Mental', label: 'Kesehatan Mental' },
  { value: 'Fisik', label: 'Pemulihan Fisik' },
  { value: 'Laktasi', label: 'Menyusui & Bayi' },
  { value: 'Nutrisi', label: 'Perawatan Diri & Nutrisi' }
];

const ADMIN_MOOD_SEED = [
  { key: 'senang', label: 'Senang / Tenang', percent: 24 },
  { key: 'netral', label: 'Cukup Netral', percent: 18 },
  { key: 'lelah', label: 'Lelah / Kewalahan', percent: 31 },
  { key: 'cemas', label: 'Cemas / Khawatir', percent: 16 },
  { key: 'sedih', label: 'Sedih / Rapuh', percent: 11 }
];

let adminData = null;
let adminFormContext = null;

// --- Helpers ---
function escapeAdminHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, ch => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[ch]));
}

function nextAdminId(items) {
  const max = items.reduce((maxId, item) => Math.max(maxId, Number(item.id) || 0), 0);
  return max + 1;
}

function readAdminField(name) {
  const el = document.getElementById(`admin-field-${name}`);
  return el ? el.value.trim() : '';
}

function readAdminCheckbox(name) {
  const el = document.getElementById(`admin-field-${name}`);
  return el ? el.checked : false;
}

// --- Data Store ---
function seedAdminArticles() {
  const articles = (typeof state !== 'undefined' && Array.isArray(state.articles)) ? state.articles : [];
  return articles.map(article => ({
    id: article.id,
    title: article.title,
    category: article.category,
    catLabel: article.catLabel,
    author: article.author,
    readTime: article.readTime,
    snippet: article.snippet,
    content: article.content,
    status: 'Tervalidasi'
  }));
}

function defaultAdminData() {
  return {
    mothers: 128,
    articles: seedAdminArticles(),
    sessions: [
      {
        id: 1,
        title: 'Pernapasan Tenang & Pelepasan Beban Pundak',
        duration: 3,
        desc: 'Fokus melepaskan ketegangan di area leher dan bahu akibat posisi menggendong.'
      },
      {
        id: 2,
        title: 'Afirmasi Kebaikan Diri Ibu Baru',
        duration: 3,
        desc: 'Kalimat penerimaan diri dan afirmasi hangat untuk meredakan rasa bersalah.'
      },
      {
        id: 3,
        title: 'Relaksasi Menjelang Power Nap',
        duration: 3,
        desc: 'Menurunkan frekuensi gelombang otak agar tidur 30 menit terasa sangat menyegarkan.'
      }
    ],
    reminders: [
      { id: 1, title: 'Pengingat mood check-in', time: '19:00', active: true },
      { id: 2, title: 'Pengingat jurnal harian', time: '21:00', active: true }
    ],
    professionals: [
      {
        id: 1,
        name: 'Rina Kusuma, M.Psi., Psikolog',
        spec: 'Psikolog Klinis Perinatal & Trauma Salin',
        license: 'SIP: 1029/PSI/2020',
        fee: 'Rp 200.000 / sesi',
        verified: true
      },
      {
        id: 2,
        name: 'Bidan Nurul Aisyah, S.Tr.Keb',
        spec: 'Konselor Laktasi & Perawatan Luka Nifas',
        license: 'KTA IBI: 8841/DKI',
        fee: 'Rp 150.000 / sesi',
        verified: true
      },
      {
        id: 3,
        name: 'dr. Sarah Anindya, Sp.OG',
        spec: 'Spesialis Obstetri & Ginekologi',
        license: 'STR: 3121002341',
        fee: 'Rp 250.000 / sesi',
        verified: true
      }
    ],
    moodDistribution: ADMIN_MOOD_SEED.map(item => ({ ...item }))
  };
}

function saveAdminData(data) {
  try {
    localStorage.setItem(ADMIN_STORAGE_KEY, JSON.stringify(data));
  } catch (err) {
    console.error('Gagal menyimpan data admin:', err);
  }
}

function getAdminData() {
  let stored = null;

  try {
    const raw = localStorage.getItem(ADMIN_STORAGE_KEY);
    if (raw) stored = JSON.parse(raw);
  } catch {
    stored = null;
  }

  const fallback = defaultAdminData();

  if (!stored || typeof stored !== 'object') {
    saveAdminData(fallback);
    return fallback;
  }

  stored.mothers = Number.isFinite(Number(stored.mothers)) ? Number(stored.mothers) : fallback.mothers;
  if (!Array.isArray(stored.articles)) stored.articles = fallback.articles;
  if (!Array.isArray(stored.sessions)) stored.sessions = fallback.sessions;
  if (!Array.isArray(stored.reminders)) stored.reminders = fallback.reminders;
  if (!Array.isArray(stored.professionals)) stored.professionals = fallback.professionals;
  if (!Array.isArray(stored.moodDistribution)) stored.moodDistribution = fallback.moodDistribution;

  return stored;
}

// --- Rendering: Dashboard ---
function renderAdminStats() {
  const container = document.getElementById('admin-stat-grid');
  if (!container) return;

  const validatedCount = adminData.articles.filter(article => article.status === 'Tervalidasi').length;
  const stats = [
    { icon: 'fa-person-breastfeeding', tone: 'rose', value: adminData.mothers, label: 'Total Ibu Terdaftar' },
    { icon: 'fa-file-lines', tone: 'sun', value: validatedCount, label: 'Artikel Tervalidasi' },
    { icon: 'fa-headphones', tone: 'blush', value: adminData.sessions.length, label: 'Sesi Relaksasi' },
    { icon: 'fa-handshake', tone: 'mint', value: adminData.professionals.length, label: 'Mitra Profesional' }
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

function renderAdminMood() {
  const container = document.getElementById('admin-mood-list');
  if (!container) return;

  container.innerHTML = adminData.moodDistribution.map(item => {
    const percent = Math.max(0, Math.min(100, Number(item.percent) || 0));
    return `
      <div class="admin-mood-row">
        <span class="admin-mood-label">${moodFace(item.key, 'mood-face--xs')}${escapeAdminHtml(item.label)}</span>
        <div class="admin-mood-track">
          <div class="admin-mood-fill tone-${escapeAdminHtml(item.key)}" style="width: ${percent}%">${percent}%</div>
        </div>
      </div>`;
  }).join('');
}

// --- Rendering: Manajemen Edukasi ---
function renderAdminArticles() {
  const body = document.getElementById('admin-articles-body');
  if (!body) return;

  const query = (document.getElementById('admin-article-search')?.value || '').toLowerCase().trim();
  const filtered = adminData.articles.filter(article => {
    if (!query) return true;
    return `${article.title} ${article.author} ${article.catLabel} ${article.snippet}`
      .toLowerCase()
      .includes(query);
  });

  if (filtered.length === 0) {
    body.innerHTML = `<tr><td colspan="5" class="admin-empty">Belum ada artikel yang cocok.</td></tr>`;
    return;
  }

  body.innerHTML = filtered.map(article => {
    const validated = article.status === 'Tervalidasi';
    return `
      <tr>
        <td>
          <span class="admin-cell-title">${escapeAdminHtml(article.title)}</span>
          <span class="admin-cell-sub">${escapeAdminHtml(article.snippet)}</span>
        </td>
        <td><span class="admin-tag">${escapeAdminHtml(article.catLabel || article.category)}</span></td>
        <td>${escapeAdminHtml(article.author)}</td>
        <td>
          <span class="admin-status ${validated ? 'ok' : 'draft'}">
            <i class="fa-solid ${validated ? 'fa-circle-check' : 'fa-pen'}" aria-hidden="true"></i>
            ${validated ? 'Tervalidasi' : 'Draf'}
          </span>
        </td>
        <td>
          <div class="admin-actions">
            <button type="button" class="admin-icon-btn ${validated ? 'is-active' : ''}" title="${validated ? 'Batalkan validasi' : 'Validasi artikel'}" onclick="toggleArticleValidation(${article.id})">
              <i class="fa-solid fa-check" aria-hidden="true"></i>
            </button>
            <button type="button" class="admin-icon-btn" title="Edit artikel" onclick="openArticleForm(${article.id})">
              <i class="fa-solid fa-pen" aria-hidden="true"></i>
            </button>
            <button type="button" class="admin-icon-btn danger" title="Hapus artikel" onclick="deleteAdminRecord('article', ${article.id})">
              <i class="fa-solid fa-trash" aria-hidden="true"></i>
            </button>
          </div>
        </td>
      </tr>`;
  }).join('');
}

// --- Rendering: Relaksasi & Pengingat ---
function renderAdminSessions() {
  const container = document.getElementById('admin-sessions-list');
  if (!container) return;

  if (adminData.sessions.length === 0) {
    container.innerHTML = `<div class="admin-empty">Belum ada sesi relaksasi.</div>`;
    return;
  }

  container.innerHTML = adminData.sessions.map(session => `
    <div class="admin-manage-item">
      <div class="admin-manage-main">
        <h4>${escapeAdminHtml(session.title)}</h4>
        <p>${escapeAdminHtml(session.desc)}</p>
      </div>
      <div class="admin-manage-side">
        <span class="admin-manage-meta"><i class="fa-solid fa-stopwatch" aria-hidden="true"></i> ${Number(session.duration) || 3} menit</span>
        <button type="button" class="admin-icon-btn" title="Edit sesi" onclick="openSessionForm(${session.id})">
          <i class="fa-solid fa-pen" aria-hidden="true"></i>
        </button>
        <button type="button" class="admin-icon-btn danger" title="Hapus sesi" onclick="deleteAdminRecord('session', ${session.id})">
          <i class="fa-solid fa-trash" aria-hidden="true"></i>
        </button>
      </div>
    </div>`).join('');
}

function renderAdminReminders() {
  const container = document.getElementById('admin-reminders-list');
  if (!container) return;

  if (adminData.reminders.length === 0) {
    container.innerHTML = `<div class="admin-empty">Belum ada pengingat.</div>`;
    return;
  }

  container.innerHTML = adminData.reminders.map(reminder => `
    <div class="admin-manage-item">
      <div class="admin-manage-main">
        <h4>${escapeAdminHtml(reminder.title)}</h4>
        <p>${reminder.active ? 'Aktif — pengingat ditampilkan ke pengguna.' : 'Nonaktif — pengingat tidak ditampilkan.'}</p>
      </div>
      <div class="admin-manage-side">
        <span class="admin-manage-meta"><i class="fa-regular fa-clock" aria-hidden="true"></i> ${escapeAdminHtml(reminder.time)} WIB</span>
        <label class="admin-switch" title="${reminder.active ? 'Nonaktifkan pengingat' : 'Aktifkan pengingat'}">
          <input type="checkbox" ${reminder.active ? 'checked' : ''} onchange="toggleReminder(${reminder.id}, this.checked)">
          <span class="admin-switch-slider"></span>
        </label>
        <button type="button" class="admin-icon-btn" title="Edit pengingat" onclick="openReminderForm(${reminder.id})">
          <i class="fa-solid fa-pen" aria-hidden="true"></i>
        </button>
        <button type="button" class="admin-icon-btn danger" title="Hapus pengingat" onclick="deleteAdminRecord('reminder', ${reminder.id})">
          <i class="fa-solid fa-trash" aria-hidden="true"></i>
        </button>
      </div>
    </div>`).join('');
}

// --- Rendering: Direktori Profesional ---
function renderAdminProfessionals() {
  const body = document.getElementById('admin-professionals-body');
  if (!body) return;

  if (adminData.professionals.length === 0) {
    body.innerHTML = `<tr><td colspan="5" class="admin-empty">Belum ada mitra profesional.</td></tr>`;
    return;
  }

  body.innerHTML = adminData.professionals.map(professional => `
    <tr>
      <td>
        <span class="admin-cell-title">${escapeAdminHtml(professional.name)}</span>
        <span class="admin-cell-sub">${escapeAdminHtml(professional.spec)}</span>
      </td>
      <td>${escapeAdminHtml(professional.license || 'Belum terdaftar')}</td>
      <td>${escapeAdminHtml(professional.fee || 'Menyesuaikan')}</td>
      <td>
        <span class="admin-status ${professional.verified ? 'ok' : 'draft'}">
          <i class="fa-solid ${professional.verified ? 'fa-circle-check' : 'fa-hourglass-half'}" aria-hidden="true"></i>
          ${professional.verified ? 'Terverifikasi' : 'Menunggu'}
        </span>
      </td>
      <td>
        <div class="admin-actions">
          <button type="button" class="admin-icon-btn ${professional.verified ? 'is-active' : ''}" title="${professional.verified ? 'Batalkan verifikasi' : 'Verifikasi mitra'}" onclick="toggleProfessionalVerification(${professional.id})">
            <i class="fa-solid fa-check" aria-hidden="true"></i>
          </button>
          <button type="button" class="admin-icon-btn" title="Edit mitra" onclick="openProfessionalForm(${professional.id})">
            <i class="fa-solid fa-pen" aria-hidden="true"></i>
          </button>
          <button type="button" class="admin-icon-btn danger" title="Hapus mitra" onclick="deleteAdminRecord('professional', ${professional.id})">
            <i class="fa-solid fa-trash" aria-hidden="true"></i>
          </button>
        </div>
      </td>
    </tr>`).join('');
}

function renderAdminAll() {
  renderAdminStats();
  renderAdminMood();
  renderAdminArticles();
  renderAdminSessions();
  renderAdminReminders();
  renderAdminProfessionals();
}

// --- Tab Navigation ---
function switchAdminTab(tab) {
  document.querySelectorAll('.admin-tab').forEach(button => {
    const isActive = button.dataset.tab === tab;
    button.classList.toggle('active', isActive);
    button.setAttribute('aria-selected', isActive ? 'true' : 'false');
  });

  document.querySelectorAll('.admin-tab-view').forEach(view => {
    view.classList.toggle('active', view.dataset.panel === tab);
  });
}

// --- Modal Form ---
function adminFieldMarkup(field) {
  const id = `admin-field-${field.name}`;
  const required = field.required ? ' required' : '';

  if (field.type === 'select') {
    const options = (field.options || []).map(option => {
      const selected = String(option.value) === String(field.value) ? ' selected' : '';
      return `<option value="${escapeAdminHtml(option.value)}"${selected}>${escapeAdminHtml(option.label)}</option>`;
    }).join('');
    return `
      <div class="form-group">
        <label class="form-label" for="${id}">${escapeAdminHtml(field.label)}</label>
        <select id="${id}" class="form-input"${required}>${options}</select>
      </div>`;
  }

  if (field.type === 'textarea') {
    return `
      <div class="form-group">
        <label class="form-label" for="${id}">${escapeAdminHtml(field.label)}</label>
        <textarea id="${id}" class="form-textarea" rows="3" placeholder="${escapeAdminHtml(field.placeholder || '')}"${required}>${escapeAdminHtml(field.value || '')}</textarea>
      </div>`;
  }

  if (field.type === 'checkbox') {
    return `
      <div class="form-group admin-checkbox-field">
        <label class="checkbox-label">
          <input type="checkbox" id="${id}"${field.value ? ' checked' : ''}>
          <span>${escapeAdminHtml(field.label)}</span>
        </label>
      </div>`;
  }

  const type = field.type || 'text';
  const min = field.min !== undefined ? ` min="${field.min}"` : '';
  const max = field.max !== undefined ? ` max="${field.max}"` : '';

  return `
    <div class="form-group">
      <label class="form-label" for="${id}">${escapeAdminHtml(field.label)}</label>
      <input type="${type}" id="${id}" class="form-input" value="${escapeAdminHtml(field.value ?? '')}" placeholder="${escapeAdminHtml(field.placeholder || '')}"${min}${max}${required}>
    </div>`;
}

function openAdminModal(config) {
  adminFormContext = {
    type: config.type,
    id: config.id === undefined ? null : config.id
  };

  document.getElementById('admin-modal-category').innerText = config.category || 'Form';
  document.getElementById('admin-modal-title').innerText = config.title || 'Tambah Data';
  document.getElementById('admin-modal-submit').innerText = config.submitLabel || 'Simpan';
  document.getElementById('admin-form-fields').innerHTML = config.fields.map(adminFieldMarkup).join('');
  document.getElementById('admin-modal').classList.add('open');

  setTimeout(() => {
    const firstField = document.querySelector('#admin-form-fields input, #admin-form-fields select, #admin-form-fields textarea');
    if (firstField) firstField.focus();
  }, 40);
}

function closeAdminModal() {
  const modal = document.getElementById('admin-modal');
  if (modal) modal.classList.remove('open');
  adminFormContext = null;
}

function handleAdminModalBackdrop(event) {
  if (event.target.id === 'admin-modal') closeAdminModal();
}

// --- Open Forms ---
function openArticleForm(id) {
  const article = (id !== undefined && id !== null)
    ? adminData.articles.find(item => item.id === id)
    : null;

  openAdminModal({
    type: 'article',
    id: article ? article.id : null,
    category: 'Manajemen Edukasi',
    title: article ? 'Edit Artikel' : 'Tambah Artikel',
    submitLabel: article ? 'Simpan Perubahan' : 'Tambah Artikel',
    fields: [
      { name: 'title', label: 'Judul Artikel', required: true, value: article?.title || '' },
      { name: 'category', label: 'Kategori', type: 'select', value: article?.category || 'Mental', options: ARTICLE_CATEGORIES },
      { name: 'author', label: 'Penulis / Peninjau', required: true, value: article?.author || '' },
      { name: 'readTime', label: 'Estimasi Baca', value: article?.readTime || '3 mnt baca', placeholder: 'Contoh: 4 mnt baca' },
      { name: 'snippet', label: 'Ringkasan Artikel', type: 'textarea', required: true, value: article?.snippet || '', placeholder: 'Ringkasan singkat artikel...' },
      { name: 'status', label: 'Tandai sebagai artikel tervalidasi', type: 'checkbox', value: article ? article.status === 'Tervalidasi' : true }
    ]
  });
}

function openSessionForm(id) {
  const session = (id !== undefined && id !== null)
    ? adminData.sessions.find(item => item.id === id)
    : null;

  openAdminModal({
    type: 'session',
    id: session ? session.id : null,
    category: 'Relaksasi & Pengingat',
    title: session ? 'Edit Sesi Relaksasi' : 'Tambah Sesi Relaksasi',
    submitLabel: session ? 'Simpan Perubahan' : 'Tambah Sesi',
    fields: [
      { name: 'title', label: 'Judul Sesi', required: true, value: session?.title || '', placeholder: 'Contoh: Pernapasan Tenang' },
      { name: 'duration', label: 'Durasi (menit)', type: 'number', min: 1, max: 60, value: session?.duration || 3 },
      { name: 'desc', label: 'Deskripsi Sesi', type: 'textarea', value: session?.desc || '', placeholder: 'Tujuan dan manfaat sesi...' }
    ]
  });
}

function openReminderForm(id) {
  const reminder = (id !== undefined && id !== null)
    ? adminData.reminders.find(item => item.id === id)
    : null;

  openAdminModal({
    type: 'reminder',
    id: reminder ? reminder.id : null,
    category: 'Relaksasi & Pengingat',
    title: reminder ? 'Edit Pengingat' : 'Tambah Pengingat',
    submitLabel: reminder ? 'Simpan Perubahan' : 'Tambah Pengingat',
    fields: [
      { name: 'title', label: 'Nama Pengingat', required: true, value: reminder?.title || '', placeholder: 'Contoh: Pengingat mood check-in' },
      { name: 'time', label: 'Jadwal Pengingat', type: 'time', required: true, value: reminder?.time || '19:00' },
      { name: 'active', label: 'Aktifkan pengingat ini', type: 'checkbox', value: reminder ? reminder.active : true }
    ]
  });
}

function openProfessionalForm(id) {
  const professional = (id !== undefined && id !== null)
    ? adminData.professionals.find(item => item.id === id)
    : null;

  openAdminModal({
    type: 'professional',
    id: professional ? professional.id : null,
    category: 'Direktori Profesional',
    title: professional ? 'Edit Mitra Profesional' : 'Tambah Mitra Profesional',
    submitLabel: professional ? 'Simpan Perubahan' : 'Tambah Mitra',
    fields: [
      { name: 'name', label: 'Nama Lengkap & Gelar', required: true, value: professional?.name || '', placeholder: 'Contoh: Rina Kusuma, M.Psi., Psikolog' },
      { name: 'spec', label: 'Spesialisasi', required: true, value: professional?.spec || '', placeholder: 'Contoh: Psikolog Klinis Perinatal' },
      { name: 'license', label: 'Nomor Lisensi / SIP', value: professional?.license || '', placeholder: 'Contoh: SIP: 1029/PSI/2020' },
      { name: 'fee', label: 'Tarif per Sesi', value: professional?.fee || '', placeholder: 'Contoh: Rp 200.000 / sesi' },
      { name: 'verified', label: 'Tandai sebagai mitra terverifikasi', type: 'checkbox', value: professional ? professional.verified : true }
    ]
  });
}

// --- Submit & CRUD ---
function finishAdminSave(message) {
  saveAdminData(adminData);
  closeAdminModal();
  renderAdminAll();
  showToast(message);
}

function submitAdminForm(event) {
  event.preventDefault();
  if (!adminFormContext) return;

  const { type, id } = adminFormContext;

  if (type === 'article') {
    const title = readAdminField('title');
    const author = readAdminField('author');
    const snippet = readAdminField('snippet');
    const category = readAdminField('category') || 'Mental';
    const readTime = readAdminField('readTime') || '3 mnt baca';
    const status = readAdminCheckbox('status') ? 'Tervalidasi' : 'Draf';

    if (!title || !author || !snippet) {
      showToast('Judul, penulis, dan ringkasan artikel wajib diisi.');
      return;
    }

    const payload = {
      title,
      author,
      snippet,
      category,
      catLabel: ARTICLE_CATEGORY_LABELS[category] || category,
      readTime,
      status
    };

    if (id !== null) {
      const article = adminData.articles.find(item => item.id === id);
      if (article) Object.assign(article, payload);
    } else {
      adminData.articles.push({
        id: nextAdminId(adminData.articles),
        ...payload,
        content: `<p>${escapeAdminHtml(snippet)}</p>`
      });
    }

    finishAdminSave(id !== null ? 'Artikel berhasil diperbarui.' : 'Artikel baru berhasil ditambahkan.');
    return;
  }

  if (type === 'session') {
    const title = readAdminField('title');
    const desc = readAdminField('desc');
    const duration = Number(readAdminField('duration')) || 3;

    if (!title) {
      showToast('Judul sesi relaksasi wajib diisi.');
      return;
    }

    const payload = {
      title,
      desc: desc || 'Sesi relaksasi terpandu untuk menenangkan pikiran.',
      duration
    };

    if (id !== null) {
      const session = adminData.sessions.find(item => item.id === id);
      if (session) Object.assign(session, payload);
    } else {
      adminData.sessions.push({ id: nextAdminId(adminData.sessions), ...payload });
    }

    finishAdminSave(id !== null ? 'Sesi relaksasi berhasil diperbarui.' : 'Sesi relaksasi berhasil ditambahkan.');
    return;
  }

  if (type === 'reminder') {
    const title = readAdminField('title');
    const time = readAdminField('time');
    const active = readAdminCheckbox('active');

    if (!title || !time) {
      showToast('Nama dan jadwal pengingat wajib diisi.');
      return;
    }

    const payload = { title, time, active };

    if (id !== null) {
      const reminder = adminData.reminders.find(item => item.id === id);
      if (reminder) Object.assign(reminder, payload);
    } else {
      adminData.reminders.push({ id: nextAdminId(adminData.reminders), ...payload });
    }

    finishAdminSave(id !== null ? 'Pengingat berhasil diperbarui.' : 'Pengingat berhasil ditambahkan.');
    return;
  }

  if (type === 'professional') {
    const name = readAdminField('name');
    const spec = readAdminField('spec');
    const license = readAdminField('license');
    const fee = readAdminField('fee');
    const verified = readAdminCheckbox('verified');

    if (!name || !spec) {
      showToast('Nama dan spesialisasi mitra wajib diisi.');
      return;
    }

    const payload = {
      name,
      spec,
      license: license || 'Belum terdaftar',
      fee: fee || 'Menyesuaikan',
      verified
    };

    if (id !== null) {
      const professional = adminData.professionals.find(item => item.id === id);
      if (professional) Object.assign(professional, payload);
    } else {
      adminData.professionals.push({ id: nextAdminId(adminData.professionals), ...payload });
    }

    finishAdminSave(id !== null ? 'Data mitra profesional berhasil diperbarui.' : 'Mitra profesional berhasil ditambahkan.');
  }
}

function deleteAdminRecord(type, id) {
  const config = {
    article: { collection: 'articles', label: 'artikel', nameKey: 'title' },
    session: { collection: 'sessions', label: 'sesi relaksasi', nameKey: 'title' },
    reminder: { collection: 'reminders', label: 'pengingat', nameKey: 'title' },
    professional: { collection: 'professionals', label: 'mitra profesional', nameKey: 'name' }
  }[type];

  if (!config) return;

  const collection = adminData[config.collection];
  const item = collection.find(entry => entry.id === id);
  if (!item) return;

  const name = item[config.nameKey] || 'data ini';
  const label = config.label;

  showConfirm({
    title: `Hapus ${label}?`,
    message: `"${name}" akan dihapus dari admin panel. Tindakan ini tidak dapat dibatalkan.`,
    confirmLabel: 'Ya, Hapus',
    danger: true,
    icon: 'fa-trash',
    onConfirm: () => {
      adminData[config.collection] = collection.filter(entry => entry.id !== id);
      saveAdminData(adminData);
      renderAdminAll();
      showToast(`${label.charAt(0).toUpperCase() + label.slice(1)} berhasil dihapus.`);
    }
  });
}

function toggleArticleValidation(id) {
  const article = adminData.articles.find(item => item.id === id);
  if (!article) return;

  article.status = article.status === 'Tervalidasi' ? 'Draf' : 'Tervalidasi';
  saveAdminData(adminData);
  renderAdminAll();
  showToast(article.status === 'Tervalidasi'
    ? 'Artikel ditandai tervalidasi.'
    : 'Artikel dikembalikan ke draf.');
}

function toggleReminder(id, checked) {
  const reminder = adminData.reminders.find(item => item.id === id);
  if (!reminder) return;

  reminder.active = Boolean(checked);
  saveAdminData(adminData);
  renderAdminReminders();
  showToast(reminder.active ? 'Pengingat diaktifkan.' : 'Pengingat dinonaktifkan.');
}

function toggleProfessionalVerification(id) {
  const professional = adminData.professionals.find(item => item.id === id);
  if (!professional) return;

  professional.verified = !professional.verified;
  saveAdminData(adminData);
  renderAdminProfessionals();
  showToast(professional.verified ? 'Mitra profesional terverifikasi.' : 'Verifikasi mitra dibatalkan.');
}

// --- Init ---
function initAdmin() {
  const user = getAuthUser();
  if (!user || user.role !== 'admin') {
    window.location.replace('beranda.html');
    return;
  }

  adminData = getAdminData();
  renderAdminAll();

  const initialTab = new URLSearchParams(window.location.search).get('tab');
  if (['dashboard', 'edukasi', 'relaksasi', 'direktori'].includes(initialTab)) {
    switchAdminTab(initialTab);
  }

  document.addEventListener('keydown', event => {
    if (event.key === 'Escape') closeAdminModal();
  });
}

initAdmin();

// Ringkasan dari database (AdminController -> Admin.kelolaAkunPengguna(), kelolaFiturPengguna(), verifikasiKonten())
API.get('api/admin')
  .then(ringkasan => {
    const totalMood = Object.values(ringkasan.statistik_mood).reduce((a, b) => a + b, 0);
    adminData.mothers = (ringkasan.akun.IBU || []).length;
    adminData.moodDistribution = Object.entries(ringkasan.statistik_mood).map(([key, jumlah]) => ({
      key,
      label: (MOOD_OPTIONS[key] || { label: key }).label,
      percent: totalMood ? Math.round(jumlah * 100 / totalMood) : 0
    }));
    adminData.professionals = ringkasan.layanan.map((l, i) => ({
      id: i + 1,
      name: l.nama_profesional,
      spec: l.spesialisasi,
      license: l.kontak,
      fee: l.estimasi_biaya,
      verified: true
    }));
    renderAdminAll();
    if (!ringkasan.konten_valid) {
      console.warn('Catatan verifikasi konten:', ringkasan.catatan_verifikasi);
    }
  })
  .catch(err => showToast('Ringkasan server belum bisa dimuat: ' + err.message));
