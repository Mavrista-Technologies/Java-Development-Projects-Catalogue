(function () {
  const cfg = window.APP_CONFIG;
  let token = localStorage.getItem('mavrista_token_' + cfg.title) || '';
  let editingId = null;

  function headers() {
    const h = { 'Content-Type': 'application/json' };
    if (token) h['X-Auth-Token'] = token;
    return h;
  }

  function showToast(msg) {
    const el = document.getElementById('toast');
    el.textContent = msg;
    el.classList.remove('hidden');
    setTimeout(() => el.classList.add('hidden'), 3500);
  }

  function updateAuthUI() {
    if (!cfg.authRequired) return;
    const status = document.getElementById('authStatus');
    const loginForm = document.getElementById('loginForm');
    const logoutBtn = document.getElementById('logoutBtn');
    if (token) {
      status.textContent = '✅ Signed in (Edit & Audit unlocked)';
      loginForm.classList.add('hidden');
      logoutBtn.classList.remove('hidden');
    } else {
      status.textContent = '🔒 Read-only mode (Sign in: admin / admin123)';
      loginForm.classList.remove('hidden');
      logoutBtn.classList.add('hidden');
    }
  }

  async function loadSummary() {
    const res = await fetch('/api/summary');
    const data = await res.json();
    document.getElementById('kpiTotal').textContent = data.totalRecords;
    document.getElementById('kpiMetric').textContent = data.metricValue;
    document.getElementById('kpiAlert').textContent = data.alertCount;
    const health = await (await fetch('/api/health')).json();
    document.getElementById('kpiJava').textContent = 'JDK ' + health.javaVersion;
  }

  async function loadRecords(q = '') {
    const url = q ? '/api/records?q=' + encodeURIComponent(q) : '/api/records';
    const res = await fetch(url);
    const rows = await res.json();
    const head = document.getElementById('tableHead');
    const body = document.getElementById('tableBody');
    head.innerHTML = '<tr>' + cfg.fields.map(f => `<th>${f.label}</th>`).join('') + '<th>Actions</th></tr>';
    body.innerHTML = rows.map(r => {
      const cells = cfg.fields.map(f => {
        const val = r[f.key] || '';
        return f.key === 'status' ? `<td><span class="status-pill">${val}</span></td>` : `<td>${val}</td>`;
      }).join('');
      const actBtns = cfg.actions.map(a => `<button class="btn btn-sm" title="${a.desc}" onclick="window.runAction('${r.id}','${a.id}')">${a.label}</button>`).join('');
      return `<tr>${cells}<td class="actions-cell">${actBtns}<button class="btn btn-sm" onclick='window.openEdit(${JSON.stringify(r)})'>Edit</button><button class="btn btn-sm btn-danger" onclick="window.delRecord('${r.id}')">Delete</button></td></tr>`;
    }).join('');
  }

  async function loadAudit() {
    const tbl = document.querySelector('#auditTable tbody');
    if (!tbl) return;
    const rows = await (await fetch('/api/audit')).json();
    tbl.innerHTML = rows.map(r => `<tr><td>${(r.timestamp||'').replace('T',' ').slice(0,19)}</td><td>${r.actor}</td><td>${r.action}</td><td>${r.detail}</td></tr>`).join('');
  }

  window.runAction = async function (id, action) {
    const res = await fetch('/api/action', { method: 'POST', headers: headers(), body: JSON.stringify({ id, action }) });
    const data = await res.json();
    if (!res.ok) return showToast('Error: ' + (data.error || 'Action failed'));
    showToast(data.message);
    refreshAll();
  };

  window.delRecord = async function (id) {
    if (!confirm('Delete record #' + id + '?')) return;
    const res = await fetch('/api/records/' + id, { method: 'DELETE', headers: headers() });
    if (!res.ok) {
      const d = await res.json();
      return showToast('Error: ' + (d.error || 'Delete failed'));
    }
    showToast('Deleted record #' + id);
    refreshAll();
  };

  function openModal(rec) {
    editingId = rec ? rec.id : null;
    document.getElementById('modalTitle').textContent = editingId ? 'Edit ' + cfg.primaryEntity + ' #' + editingId : 'Add ' + cfg.primaryEntity;
    const form = document.getElementById('recordForm');
    form.innerHTML = '<div class="form-grid">' + cfg.fields.map(f => {
      const val = rec ? (rec[f.key] || '') : '';
      if (f.type.startsWith('select:')) {
        const opts = f.type.slice(7).split(',').map(o => `<option value="${o}" ${o === val ? 'selected' : ''}>${o}</option>`).join('');
        return `<label class="form-field">${f.label}<select name="${f.key}">${opts}</select></label>`;
      }
      const itype = f.type === 'number' ? 'number' : 'text';
      return `<label class="form-field">${f.label}<input type="${itype}" step="any" name="${f.key}" value="${val}" ${f.required ? 'required' : ''}></label>`;
    }).join('') + '<div class="form-actions"><button type="button" class="btn btn-ghost" onclick="document.getElementById('modal').classList.add('hidden')">Cancel</button><button type="submit" class="btn btn-primary">Save</button></div></div>';
    document.getElementById('modal').classList.remove('hidden');
  }

  window.openEdit = openModal;

  document.getElementById('recordForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {};
    new FormData(e.target).forEach((v, k) => payload[k] = String(v));
    const url = editingId ? '/api/records/' + editingId : '/api/records';
    const method = editingId ? 'PUT' : 'POST';
    const res = await fetch(url, { method, headers: headers(), body: JSON.stringify(payload) });
    const data = await res.json();
    if (!res.ok) return showToast('Error: ' + (data.error || 'Save failed'));
    document.getElementById('modal').classList.add('hidden');
    showToast(editingId ? 'Updated record #' + editingId : 'Created record #' + data.id);
    refreshAll();
  });

  document.getElementById('openAddBtn').addEventListener('click', () => openModal(null));
  document.getElementById('closeModal').addEventListener('click', () => document.getElementById('modal').classList.add('hidden'));
  document.getElementById('searchInput').addEventListener('input', (e) => loadRecords(e.target.value));

  const loginForm = document.getElementById('loginForm');
  if (loginForm) {
    loginForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const username = document.getElementById('loginUser').value;
      const password = document.getElementById('loginPass').value;
      const res = await fetch('/api/login', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username, password }) });
      const data = await res.json();
      if (!res.ok) return showToast(data.error || 'Login failed');
      token = data.token;
      localStorage.setItem('mavrista_token_' + cfg.title, token);
      updateAuthUI();
      showToast('Signed in as ' + username);
      refreshAll();
    });
    document.getElementById('logoutBtn').addEventListener('click', () => {
      token = '';
      localStorage.removeItem('mavrista_token_' + cfg.title);
      updateAuthUI();
      showToast('Signed out');
    });
    document.getElementById('refreshAudit').addEventListener('click', loadAudit);
  }

  function refreshAll() {
    loadSummary();
    loadRecords(document.getElementById('searchInput').value);
    loadAudit();
  }

  updateAuthUI();
  refreshAll();
})();
