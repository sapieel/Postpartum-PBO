
// ============================================================
// POSTPARTUM CARE — ROUTE GUARD
// ============================================================

(function () {

    var PUBLIC_PAGES = [
        'index.html',
        'login.html',
        'register.html'
    ];

    var ADMIN_PAGES = ['admin.html'];
    var PRO_PAGES = ['tenaga-medis.html'];

    var IBU_HOME = 'beranda.html';

    var page = window.location.pathname.split('/').pop() || 'index.html';

    var isPublic = PUBLIC_PAGES.indexOf(page) !== -1;

    var isAdminPage = ADMIN_PAGES.indexOf(page) !== -1;
    var isProPage = PRO_PAGES.indexOf(page) !== -1;

    var user = null;

    // Membaca data login
    try {
        var savedUser = localStorage.getItem('postpartumAuthUser');

        if (savedUser) {
            user = JSON.parse(savedUser);
        }

    } catch (e) {
        console.error('Gagal membaca data login:', e);
        user = null;
    }

    // Memastikan data pengguna valid
    if (
        !user ||
        !user.email ||
        !user.role ||
        ['ibu', 'pro', 'admin'].indexOf(user.role) === -1
    ) {
        user = null;
    }

    console.log('=== POSTPARTUM ROUTE GUARD ===');
    console.log('Halaman:', page);
    console.log('Pengguna:', user);

    // Jika sudah login dan membuka halaman login/register
    if (user && (page === 'login.html' || page === 'register.html')) {

        var destination =
            user.role === 'admin'
                ? 'admin.html'
                : user.role === 'pro'
                    ? 'tenaga-medis.html'
                    : IBU_HOME;

        window.location.replace(destination);
        return;
    }

    // Jika belum login dan membuka halaman privat
    if (!user && !isPublic) {

        window.location.replace('login.html');
        return;
    }

    // Halaman khusus admin
    if (isAdminPage && user.role !== 'admin') {

        window.location.replace(
            user.role === 'pro' ? 'tenaga-medis.html' : IBU_HOME
        );

        return;
    }

    // Halaman khusus tenaga profesional
    if (isProPage && user.role !== 'pro') {

        window.location.replace(
            user.role === 'admin' ? 'admin.html' : IBU_HOME
        );

        return;
    }

    // Profil tenaga profesional
    if (page === 'profile.html' && user.role === 'pro') {

        window.location.replace('tenaga-medis.html?tab=profil');
        return;
    }

})();
