/**
 * layout.js — builds the sidebar + topbar shell for authenticated pages.
 * Call renderAppShell(activeKey) after Auth.guard() succeeds, passing the
 * nav-item key that should be highlighted as active on the current page.
 */

const NAV_CONFIG = {
  ADMIN: [
    { section: 'Overview', items: [
      { key: 'dashboard', label: 'Dashboard', icon: 'bi-grid-1x2', href: '/pages/admin/dashboard.html' },
    ]},
    { section: 'People', items: [
      { key: 'students', label: 'Students', icon: 'bi-mortarboard', href: '/pages/admin/students.html' },
      { key: 'alumni', label: 'Alumni', icon: 'bi-people', href: '/pages/admin/alumni.html' },
    ]},
    { section: 'Engagement', items: [
      { key: 'events', label: 'Events', icon: 'bi-calendar-event', href: '/pages/admin/events.html' },
      { key: 'jobs', label: 'Jobs', icon: 'bi-briefcase', href: '/pages/admin/jobs.html' },
      { key: 'announcements', label: 'Announcements', icon: 'bi-megaphone', href: '/pages/admin/announcements.html' },
      { key: 'donations', label: 'Donations', icon: 'bi-heart', href: '/pages/admin/donations.html' },
    ]},
    { section: 'Insights', items: [
      { key: 'reports', label: 'Reports', icon: 'bi-file-earmark-pdf', href: '/pages/admin/reports.html' },
    ]},
  ],
  STUDENT: [
    { section: 'Overview', items: [
      { key: 'dashboard', label: 'Dashboard', icon: 'bi-grid-1x2', href: '/pages/student/dashboard.html' },
      { key: 'profile', label: 'My Profile', icon: 'bi-person-circle', href: '/pages/student/profile.html' },
    ]},
    { section: 'Opportunities', items: [
      { key: 'events', label: 'Events', icon: 'bi-calendar-event', href: '/pages/student/events.html' },
      { key: 'jobs', label: 'Jobs', icon: 'bi-briefcase', href: '/pages/student/jobs.html' },
      { key: 'mentorship', label: 'Mentorship', icon: 'bi-compass', href: '/pages/student/mentorship.html' },
    ]},
    { section: 'Network', items: [
      { key: 'network', label: 'Alumni Network', icon: 'bi-people', href: '/pages/student/network.html' },
      { key: 'announcements', label: 'Announcements', icon: 'bi-megaphone', href: '/pages/student/announcements.html' },
    ]},
  ],
  ALUMNI: [
    { section: 'Overview', items: [
      { key: 'dashboard', label: 'Dashboard', icon: 'bi-grid-1x2', href: '/pages/alumni/dashboard.html' },
      { key: 'profile', label: 'My Profile', icon: 'bi-person-circle', href: '/pages/alumni/profile.html' },
    ]},
    { section: 'Give Back', items: [
      { key: 'jobs', label: 'Post Jobs', icon: 'bi-briefcase', href: '/pages/alumni/jobs.html' },
      { key: 'mentorship', label: 'Mentorship', icon: 'bi-compass', href: '/pages/alumni/mentorship.html' },
      { key: 'donations', label: 'Donations', icon: 'bi-heart', href: '/pages/alumni/donations.html' },
    ]},
    { section: 'Network', items: [
      { key: 'events', label: 'Events', icon: 'bi-calendar-event', href: '/pages/alumni/events.html' },
      { key: 'network', label: 'Network', icon: 'bi-people', href: '/pages/alumni/network.html' },
      { key: 'announcements', label: 'Announcements', icon: 'bi-megaphone', href: '/pages/alumni/announcements.html' },
    ]},
  ],
};

function renderAppShell(activeKey, pageTitle) {
  const user = Auth.getUser();
  if (!user) return;

  const navSections = NAV_CONFIG[user.role] || [];

  const sidebarHtml = `
    <div class="sidebar-backdrop" id="sidebarBackdrop"></div>
    <aside class="sidebar" id="appSidebar">
      <div class="sidebar-brand">
        <span class="seal-ring">AM</span>
        <div class="sidebar-brand-text">Alumni Connect<small>${escapeHtml(user.role)} PORTAL</small></div>
      </div>
      <nav class="sidebar-nav">
        ${navSections.map(section => `
          <div class="nav-section-label">${section.section}</div>
          ${section.items.map(item => `
            <a class="nav-link ${item.key === activeKey ? 'active' : ''}" href="${item.href}">
              <i class="bi ${item.icon}"></i> ${item.label}
            </a>
          `).join('')}
        `).join('')}
      </nav>
      <div class="sidebar-footer">
        <a class="nav-link" href="#" id="logoutLink"><i class="bi bi-box-arrow-right"></i> Log out</a>
      </div>
    </aside>`;

  const topbarHtml = `
    <header class="topbar">
      <div class="d-flex align-items-center gap-3">
        <button class="btn btn-sm sidebar-toggle-btn" id="sidebarToggleBtn" aria-label="Toggle navigation">
          <i class="bi bi-list fs-4"></i>
        </button>
        <div class="topbar-title">${escapeHtml(pageTitle || '')}</div>
      </div>
      <div class="topbar-actions">
        <button class="topbar-icon-btn" id="themeToggleBtn" aria-label="Toggle dark mode" title="Toggle dark mode">
          <i class="bi bi-moon-stars"></i>
        </button>
        <a class="topbar-icon-btn text-decoration-none" href="#" id="notifBellLink" aria-label="Notifications" title="Notifications">
          <i class="bi bi-bell"></i>
          <span class="notif-dot d-none" id="notifCountBadge">0</span>
        </a>
        <div class="d-flex align-items-center gap-2">
          <div class="seal-ring" style="width:36px;height:36px;font-size:0.8rem;background:var(--color-ink);color:#fff;">
            ${escapeHtml((user.firstName || '?')[0])}${escapeHtml((user.lastName || '')[0] || '')}
          </div>
          <div class="d-none d-sm-block">
            <div class="fw-semibold" style="font-size:0.85rem;line-height:1.2;">${escapeHtml(user.firstName)} ${escapeHtml(user.lastName)}</div>
          </div>
        </div>
      </div>
    </header>`;

  document.getElementById('shellSidebarSlot').innerHTML = sidebarHtml;
  document.getElementById('shellTopbarSlot').innerHTML = topbarHtml;

  document.getElementById('logoutLink').addEventListener('click', (e) => {
    e.preventDefault();
    Auth.logout();
  });

  const sidebarEl = document.getElementById('appSidebar');
  const backdropEl = document.getElementById('sidebarBackdrop');
  const toggleBtn = document.getElementById('sidebarToggleBtn');
  if (toggleBtn) {
    toggleBtn.addEventListener('click', () => {
      sidebarEl.classList.toggle('open');
      backdropEl.classList.toggle('show');
    });
  }
  if (backdropEl) {
    backdropEl.addEventListener('click', () => {
      sidebarEl.classList.remove('open');
      backdropEl.classList.remove('show');
    });
  }

  initThemeToggle();
  loadUnreadNotificationCount();
}

function initThemeToggle() {
  const btn = document.getElementById('themeToggleBtn');
  const stored = localStorage.getItem('ams_theme') || 'auto';
  applyTheme(stored);

  btn.addEventListener('click', () => {
    const current = document.documentElement.classList.contains('theme-dark') ? 'dark' : 'light';
    const next = current === 'dark' ? 'light' : 'dark';
    localStorage.setItem('ams_theme', next);
    applyTheme(next);
  });
}

function applyTheme(mode) {
  document.documentElement.classList.remove('theme-dark', 'theme-auto');
  if (mode === 'dark') document.documentElement.classList.add('theme-dark');
  else if (mode === 'auto') document.documentElement.classList.add('theme-auto');
}

async function loadUnreadNotificationCount() {
  try {
    const res = await Api.get('/notifications/unread-count');
    const count = res.data || 0;
    const badge = document.getElementById('notifCountBadge');
    if (count > 0) {
      badge.textContent = count > 9 ? '9+' : String(count);
      badge.classList.remove('d-none');
    }
  } catch {
    // Silent failure — notification count is a non-critical UI enhancement,
    // and surfacing an error toast for it on every page load would be noise.
  }
}
