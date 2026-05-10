// ── shared.js ──────────────────────────────────────────────────────────────
const API = '';

function getToken()  { return localStorage.getItem('token'); }
function getUser()   { return JSON.parse(localStorage.getItem('user') || 'null'); }
function getRole()   { return getUser()?.role || ''; }

function requireAuth() {
  if (!getToken()) { window.location.href = 'login.html'; return false; }
  return true;
}

function requireRole(...roles) {
  const role = getRole();
  if (!roles.map(r => r.toUpperCase()).includes(role.toUpperCase())) {
    window.location.href = roleDashboard();
  }
}

function roleDashboard() {
  const r = getRole();
  if (r === 'ADMIN')      return 'admin-dashboard.html';
  if (r === 'INSTRUCTOR') return 'instructor-dashboard.html';
  if (r === 'STUDENT')    return 'student-dashboard.html';
  return 'login.html';
}

function logout() {
  localStorage.clear();
  window.location.href = 'login.html';
}

async function apiFetch(path, opts = {}) {
  const res = await fetch(`${API}${path}`, {
    ...opts,
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${getToken()}`,
      ...(opts.headers || {})
    }
  });
  if (res.status === 401) { logout(); return; }
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || `Error ${res.status}`);
  return data;
}

function toast(msg, type = 'success') {
  const el = document.createElement('div');
  el.textContent = msg;
  const colors = type === 'success'
    ? 'background:rgba(34,197,94,.15);border:1px solid rgba(34,197,94,.4);color:#86efac'
    : 'background:rgba(239,68,68,.15);border:1px solid rgba(239,68,68,.4);color:#fca5a5';
  el.setAttribute('style', `position:fixed;bottom:1.5rem;right:1.5rem;z-index:9999;
    padding:.75rem 1.25rem;border-radius:10px;font-size:.875rem;
    font-family:'DM Sans',sans-serif;animation:toastIn .3s ease;${colors}`);
  document.head.insertAdjacentHTML('beforeend',
    '<style>@keyframes toastIn{from{opacity:0;transform:translateY(10px)}to{opacity:1;transform:translateY(0)}}</style>');
  document.body.appendChild(el);
  setTimeout(() => el.remove(), 3500);
}

// ── Role-specific nav configs ──────────────────────────────────────────────
const NAV = {
  ADMIN: [
    { id:'admin-dashboard',   label:'Dashboard',   icon:'◈', href:'admin-dashboard.html' },
    { id:'admin-students',    label:'Students',    icon:'🎓', href:'admin-students.html' },
    { id:'admin-instructors', label:'Instructors', icon:'👤', href:'admin-instructors.html' },
    { id:'admin-courses',     label:'Courses',     icon:'📚', href:'admin-courses.html' },
    { id:'admin-ids',         label:'ID Reference', icon:'🔑', href:'admin-ids.html' },
  ],
  INSTRUCTOR: [
    { id:'instructor-dashboard', label:'Dashboard',   icon:'◈', href:'instructor-dashboard.html' },
    { id:'instructor-courses',   label:'My Courses',  icon:'📚', href:'instructor-courses.html' },
    { id:'instructor-grades',    label:'Grades',      icon:'★',  href:'instructor-grades.html' },
    { id:'instructor-attendance',label:'Attendance',  icon:'✓',  href:'instructor-attendance.html' },
  ],
  STUDENT: [
    { id:'student-dashboard',  label:'Dashboard',   icon:'◈', href:'student-dashboard.html' },
    { id:'student-courses',    label:'My Courses',  icon:'📚', href:'student-courses.html' },
    { id:'student-grades',     label:'My Grades',   icon:'★',  href:'student-grades.html' },
    { id:'student-attendance', label:'Attendance',  icon:'✓',  href:'student-attendance.html' },
  ]
};

function buildSidebar(activePage) {
  const user = getUser();
  const role = getRole().toUpperCase();
  const links = NAV[role] || [];
  const roleColor = { ADMIN:'#3b82f6', INSTRUCTOR:'#a78bfa', STUDENT:'#22c55e' }[role] || '#3b82f6';
  const roleBg   = { ADMIN:'rgba(59,130,246,.1)', INSTRUCTOR:'rgba(167,139,250,.1)', STUDENT:'rgba(34,197,94,.1)' }[role] || 'rgba(59,130,246,.1)';

  return `
  <style>
    *,*::before,*::after{box-sizing:border-box;margin:0;padding:0}
    :root{--bg:#080c14;--surface:#0e1420;--surface2:#131b2a;--border:#1c2535;
      --text:#e2e8f0;--muted:#64748b;--accent:${roleColor};--accent-bg:${roleBg}}
    body{background:var(--bg);color:var(--text);font-family:'DM Sans',sans-serif;display:flex;min-height:100vh}
    .sidebar{width:230px;min-height:100vh;background:var(--surface);border-right:1px solid var(--border);
      display:flex;flex-direction:column;padding:1.25rem .875rem;position:sticky;top:0;height:100vh;flex-shrink:0}
    .sidebar-logo{display:flex;align-items:center;gap:.65rem;margin-bottom:.75rem;padding-left:.5rem}
    .logo-icon{width:34px;height:34px;background:linear-gradient(135deg,var(--accent),${roleColor}cc);
      border-radius:9px;display:grid;place-items:center;font-family:'Syne',sans-serif;font-weight:800;color:#fff;font-size:.9rem}
    .logo-text{font-family:'Syne',sans-serif;font-weight:700;font-size:.95rem;color:var(--text)}
    .role-badge{padding:.25rem .65rem;border-radius:20px;font-size:.7rem;font-weight:600;
      background:var(--accent-bg);color:var(--accent);border:1px solid var(--accent);
      margin-left:.5rem;text-transform:uppercase;letter-spacing:.5px}
    .nav-divider{height:1px;background:var(--border);margin:.75rem 0}
    .nav-list{list-style:none;flex:1;display:flex;flex-direction:column;gap:.2rem}
    .nav-link{display:flex;align-items:center;gap:.7rem;padding:.6rem .8rem;border-radius:8px;
      color:var(--muted);text-decoration:none;font-size:.875rem;transition:all .15s}
    .nav-link:hover{background:var(--surface2);color:var(--text)}
    .nav-link.active{background:var(--accent-bg);color:var(--accent);font-weight:500}
    .nav-icon{font-size:.95rem;width:18px;text-align:center}
    .sidebar-footer{margin-top:auto;padding-top:.875rem;border-top:1px solid var(--border)}
    .user-pill{display:flex;align-items:center;gap:.65rem;margin-bottom:.65rem;padding:.5rem}
    .avatar{width:30px;height:30px;background:linear-gradient(135deg,var(--accent),${roleColor}aa);
      border-radius:8px;display:grid;place-items:center;font-weight:700;color:#fff;font-size:.8rem;flex-shrink:0}
    .user-name{font-size:.82rem;font-weight:500;color:var(--text)}
    .user-role{font-size:.7rem;color:var(--muted);text-transform:uppercase;letter-spacing:.5px}
    .logout-btn{width:100%;padding:.5rem;background:rgba(239,68,68,.08);border:1px solid rgba(239,68,68,.2);
      border-radius:8px;color:#f87171;font-size:.8rem;cursor:pointer;transition:all .2s;font-family:'DM Sans',sans-serif}
    .logout-btn:hover{background:rgba(239,68,68,.18)}
    .main{flex:1;padding:2rem 2.5rem;overflow-y:auto;max-width:100%}
    .page-header{margin-bottom:2rem}
    .page-header h1{font-family:'Syne',sans-serif;font-size:1.5rem;font-weight:700}
    .page-header p{color:var(--muted);font-size:.875rem;margin-top:.25rem}
    .card{background:var(--surface);border:1px solid var(--border);border-radius:14px;padding:1.5rem}
    .card-title{font-family:'Syne',sans-serif;font-size:1rem;font-weight:600;margin-bottom:1.25rem}
    .btn{padding:.6rem 1.1rem;border-radius:9px;font-family:'Syne',sans-serif;font-weight:600;
      font-size:.85rem;cursor:pointer;border:none;transition:all .18s;display:inline-flex;align-items:center;gap:.4rem}
    .btn-primary{background:linear-gradient(135deg,var(--accent),${roleColor}cc);color:#fff}
    .btn-primary:hover{opacity:.9}
    .btn-ghost{background:var(--surface);border:1px solid var(--border);color:var(--text)}
    .btn-ghost:hover{border-color:var(--accent);color:var(--accent)}
    .btn-danger{background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.2);color:#f87171}
    .btn-danger:hover{background:rgba(239,68,68,.2)}
    .btn-sm{padding:.38rem .75rem;font-size:.78rem}
    .btn:disabled{opacity:.5;cursor:not-allowed}
    label{display:block;font-size:.74rem;font-weight:500;color:var(--muted);text-transform:uppercase;letter-spacing:.7px;margin-bottom:.4rem}
    input,select,textarea{width:100%;background:var(--bg);border:1px solid var(--border);border-radius:8px;
      padding:.7rem .9rem;color:var(--text);font-family:'DM Sans',sans-serif;font-size:.875rem;outline:none;
      transition:border-color .2s;margin-bottom:.9rem}
    input:focus,select:focus,textarea:focus{border-color:var(--accent)}
    input::placeholder,textarea::placeholder{color:var(--muted)}
    select option{background:var(--surface)}
    .badge{display:inline-flex;padding:.22rem .6rem;border-radius:20px;font-size:.72rem;font-weight:600}
    .badge-green{background:rgba(34,197,94,.1);color:#86efac}
    .badge-blue{background:rgba(59,130,246,.1);color:#93c5fd}
    .badge-amber{background:rgba(245,158,11,.1);color:#fcd34d}
    .badge-red{background:rgba(239,68,68,.1);color:#fca5a5}
    .badge-purple{background:rgba(167,139,250,.1);color:#c4b5fd}
    .badge-gray{background:rgba(100,116,139,.1);color:var(--muted)}
    table{width:100%;border-collapse:collapse}
    thead{background:var(--surface2)}
    th{padding:.7rem 1rem;text-align:left;font-size:.72rem;font-weight:600;color:var(--muted);
      text-transform:uppercase;letter-spacing:.6px;white-space:nowrap}
    td{padding:.85rem 1rem;font-size:.875rem;border-top:1px solid var(--border);vertical-align:middle}
    tr:hover td{background:rgba(255,255,255,.015)}
    .table-card{background:var(--surface);border:1px solid var(--border);border-radius:14px;overflow:hidden}
    .empty-state{text-align:center;padding:3rem;color:var(--muted)}
    .modal-overlay{position:fixed;inset:0;background:rgba(0,0,0,.7);backdrop-filter:blur(4px);
      z-index:1000;display:none;align-items:center;justify-content:center}
    .modal-overlay.open{display:flex;animation:fadeIn .2s ease}
    @keyframes fadeIn{from{opacity:0}to{opacity:1}}
    .modal{background:var(--surface);border:1px solid var(--border);border-radius:18px;padding:2rem;
      width:100%;max-width:500px;max-height:90vh;overflow-y:auto;animation:slideUp .25s ease}
    @keyframes slideUp{from{opacity:0;transform:translateY(20px)}to{opacity:1;transform:translateY(0)}}
    .modal-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:1.5rem}
    .modal-title{font-family:'Syne',sans-serif;font-size:1.1rem;font-weight:700}
    .modal-close{width:30px;height:30px;border-radius:7px;border:1px solid var(--border);background:none;
      color:var(--muted);cursor:pointer;display:grid;place-items:center;font-size:.9rem}
    .modal-close:hover{color:var(--text)}
    .modal-footer{display:flex;gap:.75rem;justify-content:flex-end;margin-top:1.5rem}
    .form-grid-2{display:grid;grid-template-columns:1fr 1fr;gap:1rem}
    .stat-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(180px,1fr));gap:1rem;margin-bottom:2rem}
    .stat-card{background:var(--surface);border:1px solid var(--border);border-radius:14px;padding:1.25rem;transition:transform .2s}
    .stat-card:hover{transform:translateY(-2px)}
    .stat-icon{width:38px;height:38px;border-radius:10px;display:grid;place-items:center;font-size:1rem;
      background:var(--accent-bg);margin-bottom:.75rem}
    .stat-val{font-family:'Syne',sans-serif;font-size:1.75rem;font-weight:700}
    .stat-label{color:var(--muted);font-size:.78rem;margin-top:.2rem}
    @media(max-width:700px){.sidebar{display:none}.main{padding:1.25rem}}
  </style>
  <nav class="sidebar">
    <div class="sidebar-logo">
      <div class="logo-icon">U</div>
      <span class="logo-text">UniSys</span>
      <span class="role-badge">${role}</span>
    </div>
    <div class="nav-divider"></div>
    <ul class="nav-list">
      ${links.map(n => `
        <li><a href="${n.href}" class="nav-link ${activePage === n.id ? 'active' : ''}">
          <span class="nav-icon">${n.icon}</span><span>${n.label}</span>
        </a></li>`).join('')}
    </ul>
    <div class="sidebar-footer">
      <div class="user-pill">
        <div class="avatar">${(user?.username?.[0] || 'U').toUpperCase()}</div>
        <div>
          <div class="user-name">${user?.username || 'User'}</div>
          <div class="user-role">${role}</div>
        </div>
      </div>
      <button class="logout-btn" onclick="logout()">Sign out</button>
    </div>
  </nav>`;
}
