
// ============================================================
// POSTPARTUM CARE — LOGIN & REGISTER
// ============================================================

let selectedLoginRole = 'ibu';
let selectedRegRole = 'ibu';

// ============================================================
// PILIH ROLE LOGIN
// ============================================================

function selectLoginRole(role) {
  selectedLoginRole = role;

  document.querySelectorAll('#tab-login .role-tab').forEach(tab => {
    tab.classList.toggle('active', tab.dataset.role === role);
  });

  const emailInput = document.getElementById('login-email');

  const defaultEmails = {
    ibu: 'ibu.rani@postpartum.id',
    pro: 'rina.kusuma@postpartum.id',
    admin: 'admin@postpartum.id'
  };

  const knownDefaults = Object.values(defaultEmails);
  const currentEmail = emailInput ? emailInput.value.trim() : '';

  if (emailInput && (!currentEmail || knownDefaults.includes(currentEmail))) {
    emailInput.value = defaultEmails[role] || defaultEmails.ibu;
  }
}

// ============================================================
// PILIH ROLE REGISTER
// ============================================================

function selectRegRole(role) {
  selectedRegRole = role;

  document.querySelectorAll('#tab-register .role-tab').forEach(tab => {
    tab.classList.toggle('active', tab.id === `reg-role-${role}`);
  });

  const birthDateGroup = document.getElementById('group-tgl-persalinan');
  const specializationGroup = document.getElementById('group-spesialisasi');
  const birthDateInput = document.getElementById('reg-birth-date');

  if (birthDateGroup) {
    birthDateGroup.style.display = role === 'ibu' ? '' : 'none';
  }

  if (specializationGroup) {
    specializationGroup.style.display = role === 'pro' ? '' : 'none';
  }

  if (birthDateInput) {
    birthDateInput.required = role === 'ibu';
    birthDateInput.disabled = role !== 'ibu';
  }
}

// ============================================================
// REGISTER
// ============================================================

function handleRegisterSubmit(event) {
  event.preventDefault();

  const name = document.getElementById('reg-name').value.trim();
  const email = document.getElementById('reg-email').value.trim();
  const password = document.getElementById('reg-password').value;
  const passwordConfirm = document.getElementById('reg-password-confirm').value;
  const agree = document.getElementById('reg-agree').checked;

  if (!name || !email) {
    showToast('Harap lengkapi nama lengkap dan alamat email.');
    return;
  }

  if (password.length < 8) {
    showToast('Kata sandi minimal 8 karakter.');
    return;
  }

  if (password !== passwordConfirm) {
    showToast('Konfirmasi kata sandi tidak cocok.');
    return;
  }

  if (!agree) {
    showToast('Anda harus menyetujui Syarat & Ketentuan untuk mendaftar.');
    return;
  }

  const isPro = selectedRegRole === 'pro';

  const specialization = document
    .getElementById('reg-specialization')?.value.trim();

  const deliveryDate = !isPro
    ? (document.getElementById('reg-birth-date')?.value || '')
    : '';

  if (isPro && !specialization) {
    showToast('Harap isi spesialisasi Anda.');
    return;
  }

  // RegisterController -> Ibu.registrasi() / PenggunaDAO.simpanProfesional()
  API.post('register', {
    role: selectedRegRole,
    nama: name,
    email,
    password,
    tanggal_melahirkan: deliveryDate,
    spesialisasi: isPro ? specialization : ''
  }).then(result => {
    setAuthUser(result.user);
    saveStoredProfile(result.user.email, {
      name: result.user.name, avatar: '', phaseDay: result.user.phaseDay, bio: '', phone: '', birthDate: ''
    });
    window.location.href = result.halaman;
  }).catch(err => showToast(err.message));
}

// ============================================================
// HELPER
// ============================================================

function slugifyProKey(value) {
  return String(value || '')
    .toLowerCase()
    .split('@')[0]
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '');
}

function calculatePhaseDay(dateString) {
  if (!dateString) return '';

  const start = new Date(`${dateString}T00:00:00`);

  if (Number.isNaN(start.getTime())) return '';

  const diff = Math.floor(
    (Date.now() - start.getTime()) / 86400000
  );

  return diff >= 0 ? diff : '';
}
