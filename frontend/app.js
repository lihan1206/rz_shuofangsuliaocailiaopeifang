const API_BASE = '/api';

const state = {
  token: localStorage.getItem('formula_auth_token') || '',
  user: JSON.parse(localStorage.getItem('formula_user') || 'null'),
  materials: [],
  formulas: [],
  deleteTarget: null,
  editMaterialId: null,
  editingFormulaId: null,
};

const el = (id) => document.getElementById(id);

const loginView = el('loginView');
const appView = el('appView');
const userBadge = el('userBadge');
const welcomeName = el('welcomeName');
const toastContainer = el('toastContainer');
const deleteModal = new bootstrap.Modal(el('deleteConfirmModal'));
const materialModal = new bootstrap.Modal(el('materialModal'));

function authHeader() {
  return state.token ? { Authorization: state.token } : {};
}

async function api(path, options = {}) {
  const headers = {
    ...(options.headers || {}),
    ...authHeader(),
  };
  if (options.body && !(options.body instanceof FormData)) {
    headers['Content-Type'] = 'application/json';
  }
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });
  const text = await response.text();
  let payload = null;
  try {
    payload = text ? JSON.parse(text) : null;
  } catch {
    payload = text;
  }
  if (!response.ok) {
    const message = payload && payload.message ? payload.message : `请求失败（${response.status}）`;
    throw new Error(message);
  }
  return payload;
}

function showToast(message, type = 'success') {
  const wrapper = document.createElement('div');
  wrapper.className = 'toast align-items-center text-bg-' + (type === 'success' ? 'success' : type === 'warning' ? 'warning' : 'danger') + ' border-0';
  wrapper.role = 'alert';
  wrapper.ariaLive = 'assertive';
  wrapper.ariaAtomic = 'true';
  wrapper.innerHTML = `
    <div class="d-flex">
      <div class="toast-body">${message}</div>
      <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
    </div>
  `;
  toastContainer.appendChild(wrapper);
  const toast = new bootstrap.Toast(wrapper, { delay: 2600 });
  wrapper.addEventListener('hidden.bs.toast', () => wrapper.remove());
  toast.show();
}

function showSection(name) {
  ['dashboard', 'materials', 'formulas', 'analysis'].forEach((section) => {
    const node = el(`${section}Section`);
    node.classList.toggle('d-none', section !== name);
  });
  document.querySelectorAll('[data-jump]').forEach((button) => {
    button.classList.toggle('active', button.dataset.jump === name);
  });
}

function formatDate(value) {
  if (!value) return '-';
  return new Date(value).toLocaleString('zh-CN', { hour12: false });
}

function numberText(value, digits = 2) {
  if (value === null || value === undefined || value === '') return '-';
  const num = Number(value);
  if (Number.isNaN(num)) return value;
  return num.toFixed(digits);
}

function requireAdmin() {
  return state.user && state.user.role === 'ADMIN';
}

function setLoggedIn(user) {
  state.user = user;
  userBadge.textContent = `${user.displayName} · ${user.role === 'ADMIN' ? '管理员' : '普通用户'}`;
  welcomeName.textContent = user.displayName;
  loginView.classList.add('d-none');
  appView.classList.remove('d-none');
  if (!requireAdmin()) {
    el('materialsSection').classList.add('d-none');
    document.querySelectorAll('[data-jump="materials"]').forEach((node) => node.classList.add('d-none'));
  }
}

function setLoggedOut() {
  state.token = '';
  state.user = null;
  localStorage.removeItem('formula_auth_token');
  localStorage.removeItem('formula_user');
  appView.classList.add('d-none');
  loginView.classList.remove('d-none');
}

function renderStats(stats) {
  el('statMaterials').textContent = stats.materialCount ?? 0;
  el('statFormulas').textContent = stats.formulaCount ?? 0;
  el('statPublished').textContent = stats.publishedFormulaCount ?? 0;
  el('statUsers').textContent = stats.userCount ?? 0;
}

function renderRecentFormulas() {
  const tbody = el('recentFormulaBody');
  if (!state.formulas.length) {
    tbody.innerHTML = '<tr><td colspan="5" class="text-center text-secondary py-4">暂无配方数据</td></tr>';
    return;
  }
  tbody.innerHTML = state.formulas.slice(0, 5).map((formula) => `
    <tr>
      <td>${formula.name}</td>
      <td><span class="badge text-bg-${formula.status === '已发布' ? 'success' : 'secondary'}">${formula.status}</span></td>
      <td>${formula.createdBy}</td>
      <td>${formatDate(formula.updatedAt)}</td>
      <td>${formula.analysis?.summary || '暂无分析结果'}</td>
    </tr>
  `).join('');
}

function renderMaterials(materials) {
  const tbody = el('materialBody');
  if (!materials.length) {
    tbody.innerHTML = '<tr><td colspan="8" class="text-center text-secondary py-4">暂无原材料</td></tr>';
    return;
  }
  tbody.innerHTML = materials.map((material) => `
    <tr>
      <td>${material.name}</td>
      <td>${material.type}</td>
      <td>${numberText(material.density, 4)}</td>
      <td>${numberText(material.price, 2)}</td>
      <td>${numberText(material.tensileStrength, 2)}</td>
      <td>${numberText(material.heatResistance, 2)}</td>
      <td>${numberText(material.processability, 2)}</td>
      <td>
        <div class="btn-group btn-group-sm">
          <button class="btn btn-outline-primary" data-action="edit-material" data-id="${material.id}">编辑</button>
          <button class="btn btn-outline-danger" data-action="delete-material" data-id="${material.id}">删除</button>
        </div>
      </td>
    </tr>
  `).join('');
}

function renderFormulaRows() {
  const tbody = el('formulaBody');
  if (!state.formulas.length) {
    tbody.innerHTML = '<tr><td colspan="5" class="text-center text-secondary py-4">暂无配方</td></tr>';
    return;
  }
  tbody.innerHTML = state.formulas.map((formula) => `
    <tr>
      <td>
        <div class="fw-semibold">${formula.name}</div>
        <div class="small text-secondary">${formula.description || '暂无说明'}</div>
      </td>
      <td><span class="badge text-bg-${formula.status === '已发布' ? 'success' : 'secondary'}">${formula.status}</span></td>
      <td>${formula.createdBy}</td>
      <td>
        <div class="small text-secondary">${formula.components.map((item) => `${item.materialName} ${item.ratioPercent}%`).join('，')}</div>
      </td>
      <td>
        <div class="btn-group btn-group-sm flex-wrap">
          <button class="btn btn-outline-success" data-action="analysis-formula" data-id="${formula.id}">分析</button>
          <button class="btn btn-outline-primary" data-action="edit-formula" data-id="${formula.id}">编辑</button>
          <button class="btn btn-outline-danger" data-action="delete-formula" data-id="${formula.id}">删除</button>
        </div>
      </td>
    </tr>
  `).join('');
}

function renderAnalysisOptions() {
  const select = el('analysisFormulaSelect');
  select.innerHTML = state.formulas.map((formula) => `<option value="${formula.id}">${formula.name}</option>`).join('');
}

function renderAnalysisPanel(formula) {
  const panel = el('analysisPanel');
  if (!formula) {
    panel.innerHTML = '<div class="text-secondary">请选择一个配方查看分析结果。</div>';
    return;
  }
  const a = formula.analysis;
  panel.innerHTML = `
    <div class="mb-3">
      <div class="h5 fw-bold mb-1">${formula.name}</div>
      <div class="text-secondary">${formula.description || '暂无说明'}</div>
    </div>
    ${a ? `
      <div class="row g-3 mb-3">
        <div class="col-6 col-md-4"><div class="p-3 rounded-4 bg-light border"><div class="text-secondary small">密度</div><div class="h4 mb-0">${numberText(a.density, 4)}</div></div></div>
        <div class="col-6 col-md-4"><div class="p-3 rounded-4 bg-light border"><div class="text-secondary small">拉伸强度</div><div class="h4 mb-0">${numberText(a.tensileStrength, 4)}</div></div></div>
        <div class="col-6 col-md-4"><div class="p-3 rounded-4 bg-light border"><div class="text-secondary small">耐热性</div><div class="h4 mb-0">${numberText(a.heatResistance, 4)}</div></div></div>
        <div class="col-6 col-md-4"><div class="p-3 rounded-4 bg-light border"><div class="text-secondary small">加工性</div><div class="h4 mb-0">${numberText(a.processability, 4)}</div></div></div>
        <div class="col-6 col-md-4"><div class="p-3 rounded-4 bg-light border"><div class="text-secondary small">成本</div><div class="h4 mb-0">${numberText(a.cost, 2)} 元/公斤</div></div></div>
        <div class="col-6 col-md-4"><div class="p-3 rounded-4 bg-light border"><div class="text-secondary small">分析时间</div><div class="h6 mb-0">${formatDate(a.analyzedAt)}</div></div></div>
      </div>
      <div class="alert alert-primary mb-0">${a.summary}</div>
    ` : '<div class="alert alert-warning mb-0">该配方暂无分析结果，请先执行分析。</div>'}
  `;
}

function renderComponentRow(component = {}) {
  const row = document.createElement('div');
  row.className = 'row g-2 align-items-center component-row';
  row.innerHTML = `
    <div class="col-7">
      <select class="form-select component-material" required>
        <option value="">请选择原材料</option>
        ${state.materials.map((material) => `<option value="${material.id}">${material.name}（${material.type}）</option>`).join('')}
      </select>
    </div>
    <div class="col-3">
      <input type="number" class="form-control ratio-input component-ratio" min="0.01" step="0.01" placeholder="比例%" required />
    </div>
    <div class="col-2">
      <button type="button" class="btn btn-outline-danger w-100 remove-component-btn">删除</button>
    </div>
  `;
  row.querySelector('.component-material').value = component.materialId || '';
  row.querySelector('.component-ratio').value = component.ratioPercent || '';
  row.querySelector('.remove-component-btn').addEventListener('click', () => {
    if (document.querySelectorAll('.component-row').length === 1) {
      showToast('至少保留一个原材料项', 'warning');
      return;
    }
    row.remove();
  });
  return row;
}

function refreshComponentSelectOptions() {
  document.querySelectorAll('.component-row').forEach((row) => {
    const select = row.querySelector('.component-material');
    const currentValue = select.value;
    select.innerHTML = `
      <option value="">请选择原材料</option>
      ${state.materials.map((material) => `<option value="${material.id}">${material.name}（${material.type}）</option>`).join('')}
    `;
    select.value = currentValue;
  });
}

function clearFormulaForm() {
  el('formulaId').value = '';
  el('formulaName').value = '';
  el('formulaDescription').value = '';
  el('formulaFormTitle').textContent = '新建配方';
  const container = el('componentList');
  container.innerHTML = '';
  container.appendChild(renderComponentRow());
}

function fillFormulaForm(formula) {
  el('formulaId').value = formula.id;
  el('formulaName').value = formula.name;
  el('formulaDescription').value = formula.description || '';
  el('formulaFormTitle').textContent = '编辑配方';
  const container = el('componentList');
  container.innerHTML = '';
  formula.components.forEach((component) => {
    container.appendChild(renderComponentRow({
      materialId: component.materialId,
      ratioPercent: component.ratioPercent,
    }));
  });
  if (!formula.components.length) {
    container.appendChild(renderComponentRow());
  }
}

function collectFormulaPayload() {
  const name = el('formulaName').value.trim();
  const description = el('formulaDescription').value.trim();
  const components = [...document.querySelectorAll('.component-row')].map((row) => ({
    materialId: Number(row.querySelector('.component-material').value),
    ratioPercent: Number(row.querySelector('.component-ratio').value),
  }));
  const ratioSum = components.reduce((sum, item) => sum + item.ratioPercent, 0);
  if (!name) throw new Error('配方名称不能为空');
  if (components.some((item) => !item.materialId || !item.ratioPercent)) throw new Error('请补全所有配方组成');
  if (Math.abs(ratioSum - 100) > 0.001) throw new Error('所有原材料比例之和必须等于 100%');
  return { name, description, components };
}

async function loadDashboard() {
  const stats = await api('/dashboard/stats');
  renderStats(stats);
  state.formulas = await api('/formulas');
  renderRecentFormulas();
  renderFormulaRows();
  renderAnalysisOptions();
  if (state.formulas.length > 0) {
    renderAnalysisPanel(state.formulas[0]);
  } else {
    renderAnalysisPanel(null);
  }
}

async function loadMaterials() {
  state.materials = await api('/materials');
  renderMaterials(state.materials);
  if (!document.querySelector('.component-row')) {
    el('componentList').appendChild(renderComponentRow());
  } else {
    refreshComponentSelectOptions();
  }
}

async function refreshAll() {
  await Promise.all([loadDashboard(), loadMaterials().catch(() => {})]);
  renderFormulaRows();
  renderAnalysisOptions();
}

async function loadFormulaDetail(id) {
  return api(`/formulas/${id}`);
}

function wireEvents() {
  document.querySelectorAll('[data-jump]').forEach((button) => {
    button.addEventListener('click', () => showSection(button.dataset.jump));
  });

  el('logoutBtn').addEventListener('click', () => {
    setLoggedOut();
    showToast('已退出登录', 'success');
  });

  el('refreshDashboardBtn').addEventListener('click', refreshAll);

  el('loginForm').addEventListener('submit', async (event) => {
    event.preventDefault();
    const username = el('loginUsername').value.trim();
    const password = el('loginPassword').value;
    const token = 'Basic ' + btoa(`${username}:${password}`);
    try {
      const me = await api('/auth/me', { headers: { Authorization: token } });
      state.token = token;
      localStorage.setItem('formula_auth_token', token);
      localStorage.setItem('formula_user', JSON.stringify(me));
      setLoggedIn(me);
      await refreshAll();
      showSection('dashboard');
      showToast('登录成功', 'success');
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });

  el('searchMaterialsBtn').addEventListener('click', async () => {
    try {
      const keyword = el('materialSearchInput').value.trim();
      state.materials = await api(`/materials${keyword ? `?keyword=${encodeURIComponent(keyword)}` : ''}`);
      renderMaterials(state.materials);
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });

  el('resetMaterialsBtn').addEventListener('click', async () => {
    el('materialSearchInput').value = '';
    await loadMaterials();
    showToast('已重置筛选条件', 'success');
  });

  el('openAddMaterialBtn').addEventListener('click', () => {
    if (!requireAdmin()) {
      showToast('当前账号没有原材料管理权限', 'warning');
      return;
    }
    el('materialModalTitle').textContent = '新增原材料';
    el('materialForm').reset();
    el('materialId').value = '';
    materialModal.show();
  });

  el('saveMaterialBtn').addEventListener('click', async () => {
    try {
      const payload = {
        name: el('materialName').value.trim(),
        type: el('materialType').value.trim(),
        density: Number(el('materialDensity').value),
        price: Number(el('materialPrice').value),
        tensileStrength: Number(el('materialTensileStrength').value),
        heatResistance: Number(el('materialHeatResistance').value),
        processability: Number(el('materialProcessability').value),
        description: el('materialDescription').value.trim(),
      };
      const id = el('materialId').value;
      if (id) {
        await api(`/materials/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
        showToast('原材料已更新', 'success');
      } else {
        await api('/materials', { method: 'POST', body: JSON.stringify(payload) });
        showToast('原材料已新增', 'success');
      }
      materialModal.hide();
      await refreshAll();
      showSection('materials');
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });

  el('materialBody').addEventListener('click', async (event) => {
    const button = event.target.closest('button[data-action]');
    if (!button) return;
    const id = button.dataset.id;
    if (button.dataset.action === 'edit-material') {
      try {
        const material = await api(`/materials/${id}`);
        state.editMaterialId = id;
        el('materialModalTitle').textContent = '编辑原材料';
        el('materialId').value = material.id;
        el('materialName').value = material.name;
        el('materialType').value = material.type;
        el('materialDensity').value = material.density;
        el('materialPrice').value = material.price;
        el('materialTensileStrength').value = material.tensileStrength;
        el('materialHeatResistance').value = material.heatResistance;
        el('materialProcessability').value = material.processability;
        el('materialDescription').value = material.description || '';
        materialModal.show();
      } catch (error) {
        showToast(error.message, 'danger');
      }
    }
    if (button.dataset.action === 'delete-material') {
      state.deleteTarget = { type: 'material', id };
      el('deleteConfirmTitle').textContent = '确认删除该原材料？';
      el('deleteConfirmText').textContent = '删除后无法恢复，若该原材料已被配方引用，系统会阻止删除。';
      deleteModal.show();
    }
  });

  el('confirmDeleteBtn').addEventListener('click', async () => {
    if (!state.deleteTarget) return;
    const { type, id } = state.deleteTarget;
    try {
      if (type === 'material') {
        await api(`/materials/${id}`, { method: 'DELETE' });
        showToast('原材料已删除', 'success');
      }
      if (type === 'formula') {
        await api(`/formulas/${id}`, { method: 'DELETE' });
        showToast('配方已删除', 'success');
      }
      deleteModal.hide();
      state.deleteTarget = null;
      await refreshAll();
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });

  el('clearFormulaFormBtn').addEventListener('click', () => clearFormulaForm());
  el('addComponentBtn').addEventListener('click', () => {
    el('componentList').appendChild(renderComponentRow());
  });

  el('formulaForm').addEventListener('submit', async (event) => {
    event.preventDefault();
    try {
      const payload = collectFormulaPayload();
      const id = el('formulaId').value;
      if (id) {
        await api(`/formulas/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
        showToast('配方已更新', 'success');
      } else {
        await api('/formulas', { method: 'POST', body: JSON.stringify(payload) });
        showToast('配方已保存', 'success');
      }
      clearFormulaForm();
      await refreshAll();
      showSection('formulas');
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });

  el('searchFormulasBtn').addEventListener('click', async () => {
    try {
      const keyword = el('formulaSearchInput').value.trim();
      state.formulas = await api(`/formulas${keyword ? `?keyword=${encodeURIComponent(keyword)}` : ''}`);
      renderFormulaRows();
      renderAnalysisOptions();
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });

  el('exportFormulasBtn').addEventListener('click', () => {
    if (!state.formulas.length) {
      showToast('当前没有可导出的配方', 'warning');
      return;
    }
    const header = ['名称', '状态', '创建者', '说明', '组成'];
    const rows = state.formulas.map((formula) => [
      formula.name,
      formula.status,
      formula.createdBy,
      formula.description || '',
      formula.components.map((item) => `${item.materialName}:${item.ratioPercent}%`).join('；'),
    ]);
    const csv = [header, ...rows]
      .map((row) => row.map((cell) => `"${String(cell).replaceAll('"', '""')}"`).join(','))
      .join('\n');
    const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = '配方导出.csv';
    a.click();
    URL.revokeObjectURL(url);
    showToast('已导出配方 CSV', 'success');
  });

  el('formulaBody').addEventListener('click', async (event) => {
    const button = event.target.closest('button[data-action]');
    if (!button) return;
    const id = button.dataset.id;
    if (button.dataset.action === 'edit-formula') {
      try {
        const formula = await loadFormulaDetail(id);
        fillFormulaForm(formula);
        showSection('formulas');
      } catch (error) {
        showToast(error.message, 'danger');
      }
    }
    if (button.dataset.action === 'delete-formula') {
      state.deleteTarget = { type: 'formula', id };
      el('deleteConfirmTitle').textContent = '确认删除该配方？';
      el('deleteConfirmText').textContent = '删除后配方和关联分析结果都会一并清除。';
      deleteModal.show();
    }
    if (button.dataset.action === 'analysis-formula') {
      try {
        const analysis = await api(`/formulas/${id}/analyze`, { method: 'POST' });
        const formula = await loadFormulaDetail(id);
        formula.analysis = analysis;
        renderAnalysisPanel(formula);
        showToast('已重新完成分析', 'success');
        await refreshAll();
      } catch (error) {
        showToast(error.message, 'danger');
      }
    }
  });

  el('viewAnalysisBtn').addEventListener('click', async () => {
    const id = el('analysisFormulaSelect').value;
    if (!id) {
      showToast('请选择一个配方', 'warning');
      return;
    }
    try {
      const formula = await loadFormulaDetail(id);
      renderAnalysisPanel(formula);
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });

  el('reanalyzeBtn').addEventListener('click', async () => {
    const id = el('analysisFormulaSelect').value;
    if (!id) {
      showToast('请选择一个配方', 'warning');
      return;
    }
    try {
      await api(`/formulas/${id}/analyze`, { method: 'POST' });
      const formula = await loadFormulaDetail(id);
      renderAnalysisPanel(formula);
      showToast('分析结果已更新', 'success');
      await refreshAll();
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });

  el('analysisFormulaSelect').addEventListener('change', async () => {
    const id = el('analysisFormulaSelect').value;
    if (!id) return;
    try {
      const formula = await loadFormulaDetail(id);
      renderAnalysisPanel(formula);
    } catch (error) {
      showToast(error.message, 'danger');
    }
  });
}

async function bootstrapApp() {
  wireEvents();
  if (!state.token) {
    return;
  }
  try {
    const me = await api('/auth/me');
    state.user = me;
    localStorage.setItem('formula_user', JSON.stringify(me));
    setLoggedIn(me);
    await refreshAll();
    showSection('dashboard');
  } catch {
    setLoggedOut();
  }
}

document.addEventListener('DOMContentLoaded', async () => {
  clearFormulaForm();
  await bootstrapApp();
});
