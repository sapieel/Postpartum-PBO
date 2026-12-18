// ============================================================
// POSTPARTUM CARE — LANDING PAGE
// Menu navigasi mobile & shadow navbar saat scroll.
// ============================================================
(function () {
  const nav = document.querySelector('.landing-nav');
  const toggle = document.getElementById('landing-menu-toggle');
  const links = document.getElementById('landing-links');

  // Sesuaikan tombol bila pengunjung sudah login.
  let user = null;
  try {
    user = JSON.parse(localStorage.getItem('postpartumAuthUser'));
  } catch (e) {
    user = null;
  }

  if (user && user.role) {
    const dashboard = user.role === 'admin'
      ? 'admin.html'
      : user.role === 'pro'
        ? 'tenaga-medis.html'
        : 'beranda.html';

    const navActions = document.querySelector('.landing-actions');
    if (navActions) {
      const loginBtn = navActions.querySelector('.landing-btn-ghost');
      const startBtn = navActions.querySelector('.landing-btn-primary');
      if (loginBtn) loginBtn.remove();
      if (startBtn) {
        startBtn.textContent = 'Buka Dashboard';
        startBtn.href = dashboard;
      }
    }

    const heroActions = document.querySelector('.landing-hero-actions');
    if (heroActions) {
      const heroLogin = heroActions.querySelector('.landing-btn-secondary');
      const heroStart = heroActions.querySelector('.landing-btn-primary');
      if (heroLogin) heroLogin.remove();
      if (heroStart) {
        heroStart.textContent = 'Buka Dashboard';
        heroStart.href = dashboard;
      }
    }

    const ctaActions = document.querySelector('.landing-cta-actions');
    if (ctaActions) {
      const ctaLogin = ctaActions.querySelector('.landing-btn-outline-light');
      const ctaStart = ctaActions.querySelector('.landing-btn-white');
      if (ctaLogin) ctaLogin.remove();
      if (ctaStart) {
        ctaStart.textContent = 'Buka Dashboard';
        ctaStart.href = dashboard;
      }
    }
  }

  if (nav) {
    const updateNavShadow = () => {
      nav.classList.toggle('is-scrolled', window.scrollY > 8);
    };

    updateNavShadow();
    window.addEventListener('scroll', updateNavShadow, { passive: true });
  }

  if (!nav || !toggle || !links) return;

  const setMenuState = (open) => {
    links.classList.toggle('is-open', open);
    toggle.setAttribute('aria-expanded', String(open));
    toggle.setAttribute('aria-label', open ? 'Tutup menu navigasi' : 'Buka menu navigasi');
  };

  const closeMenu = () => setMenuState(false);

  toggle.addEventListener('click', (event) => {
    event.stopPropagation();
    setMenuState(!links.classList.contains('is-open'));
  });

  links.querySelectorAll('a').forEach((link) => {
    link.addEventListener('click', closeMenu);
  });

  document.addEventListener('click', (event) => {
    if (!links.classList.contains('is-open')) return;
    if (!nav.contains(event.target)) closeMenu();
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') closeMenu();
  });

  window.addEventListener('resize', () => {
    if (window.innerWidth > 1080) closeMenu();
  });
})();
