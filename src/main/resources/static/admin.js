document.addEventListener('DOMContentLoaded', async () => {
  const tableBody = document.getElementById('admin-table-body');
  const searchInput = document.getElementById('search-input');
  const filterSelect = document.getElementById('filter-select');
  const nivelFilterSelect = document.getElementById('nivel-filter-select');

  const kpiTotal = document.getElementById('kpiTotal');
  const kpiRestrito = document.getElementById('kpiRestrito');
  const kpiFabricante = document.getElementById('kpiFabricante');
  const kpiFiltrados = document.getElementById('kpiFiltrados');

  const editModal = document.getElementById('editModal');
  const editForm = document.getElementById('editForm');
  const closeEditModalBtn = document.getElementById('closeEditModal');
  const cancelEditBtn = document.getElementById('cancelEditBtn');

  const deleteModal = document.getElementById('deleteModal');
  const closeDeleteModalBtn = document.getElementById('closeDeleteModal');
  const cancelDeleteBtn = document.getElementById('cancelDeleteBtn');
  const confirmDeleteBtn = document.getElementById('confirmDeleteBtn');
  const deleteConfirmText = document.getElementById('deleteConfirmText');

  const fallbackAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0iIzU1NTU1NSI+PHBhdGggZD0iTTEyIDEyYzIuMjEgMCA0LTEuNzkgNC00cy0xLjc5LTQtNC00LTQgMS43OS00IDQgMS43OSA0IDQgNHptMCAyYy0yLjY3IDAtOCAxLjM0LTggNHYyaDE2di0yYzAtMi42Ni01LjMzLTQtOC00eiIvPjwvc3ZnPg==';

  const classes = [
    { value: 'EXECUTIVA', label: 'Executiva' },
    { value: 'HACKER', label: 'Netrunner' },
    { value: 'MILITAR', label: 'Militar' },
    { value: 'CIVIL', label: 'Civil' },
    { value: 'NEKO', label: 'Neko' },
    { value: 'ELFA', label: 'Elfa' },
    { value: 'HUMANO', label: 'Humano' },
    { value: 'PROCURADO', label: 'Procurado' },
    { value: 'CONTRATO_DE_CAÇADA', label: 'Contrato de Caçada' },
    { value: 'REALEZA', label: 'Realeza' },
    { value: 'IMIGRANTE', label: 'Imigrante' },
    { value: 'REFUGIADO', label: 'Refugiado' }
  ];

  classes.forEach(item => {
    const option = document.createElement('option');
    option.value = item.value;
    option.textContent = item.label;
    filterSelect.appendChild(option);
  });

  let allCidadaos = [];
  let pendingDeleteId = null;

  function getCsrfHeaders(extra = {}) {
    const headers = { ...extra };
    const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
    if (match) {
      headers['X-XSRF-TOKEN'] = decodeURIComponent(match[1]);
    }
    return headers;
  }

  function showToast(title, message, isError = false) {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    toast.className = isError ? 'toast toast-error' : 'toast';

    const titleEl = document.createElement('div');
    titleEl.className = 'toast-title';
    titleEl.textContent = title;

    const bodyEl = document.createElement('div');
    bodyEl.textContent = message;

    toast.appendChild(titleEl);
    toast.appendChild(bodyEl);
    container.appendChild(toast);

    setTimeout(() => toast.remove(), 4500);
  }

  function createTextCell(text) {
    const td = document.createElement('td');
    td.textContent = text;
    return td;
  }

  function renderTable(data) {
    tableBody.innerHTML = '';
    kpiFiltrados.textContent = String(data.length);

    if (data.length === 0) {
      const tr = document.createElement('tr');
      const td = document.createElement('td');
      td.colSpan = 8;
      td.className = 'table-empty';
      td.textContent = 'Nenhum ativo corresponde aos critérios selecionados.';
      tr.appendChild(td);
      tableBody.appendChild(tr);
      return;
    }

    data.forEach(cidadao => {
      const row = document.createElement('tr');

      row.appendChild(createTextCell(`#${cidadao.id}`));

      const assetTd = document.createElement('td');
      const assetWrap = document.createElement('div');
      assetWrap.className = 'asset-cell';
      const img = document.createElement('img');
      img.className = 'asset-avatar';
      img.alt = cidadao.nome;
      img.src = cidadao.caminhoFoto || fallbackAvatar;
      img.onerror = () => { img.src = fallbackAvatar; };
      const nameSpan = document.createElement('span');
      nameSpan.textContent = cidadao.nome;
      assetWrap.appendChild(img);
      assetWrap.appendChild(nameSpan);
      assetTd.appendChild(assetWrap);
      row.appendChild(assetTd);

      row.appendChild(createTextCell(`${cidadao.idade}a`));

      const socTd = document.createElement('td');
      const socModel = document.createElement('div');
      socModel.textContent = cidadao.modeloSoc || '—';
      const socVendor = document.createElement('div');
      socVendor.className = 'soc-sub';
      socVendor.textContent = cidadao.criadoraSoc || '—';
      socTd.appendChild(socModel);
      socTd.appendChild(socVendor);
      row.appendChild(socTd);

      const classeTd = document.createElement('td');
      const classeBadge = document.createElement('span');
      classeBadge.className = 'cyber-badge';
      classeBadge.textContent = cidadao.classe;
      classeTd.appendChild(classeBadge);
      row.appendChild(classeTd);

      const nivelTd = document.createElement('td');
      const nivelBadge = document.createElement('span');
      const isHigh = cidadao.nivelAcesso === 'MILITAR' || cidadao.nivelAcesso === 'REALEZA';
      nivelBadge.className = isHigh ? 'cyber-badge badge-accent' : 'cyber-badge';
      nivelBadge.textContent = cidadao.nivelAcesso;
      nivelTd.appendChild(nivelBadge);
      row.appendChild(nivelTd);

      const hwidTd = document.createElement('td');
      const hwidChip = document.createElement('span');
      hwidChip.className = 'hwid-chip';
      hwidChip.textContent = cidadao.hwidSoc;
      hwidTd.appendChild(hwidChip);
      row.appendChild(hwidTd);

      const actionsTd = document.createElement('td');
      const editBtn = document.createElement('button');
      editBtn.type = 'button';
      editBtn.className = 'action-btn edit';
      editBtn.textContent = 'Editar';
      editBtn.addEventListener('click', () => openEditModal(cidadao));

      const deleteBtn = document.createElement('button');
      deleteBtn.type = 'button';
      deleteBtn.className = 'action-btn delete';
      deleteBtn.textContent = 'Excluir';
      deleteBtn.addEventListener('click', () => openDeleteModal(cidadao));

      actionsTd.appendChild(editBtn);
      actionsTd.appendChild(deleteBtn);
      row.appendChild(actionsTd);

      tableBody.appendChild(row);
    });
  }

  function applyFilters() {
    const classeFilter = filterSelect.value;
    const nivelFilter = nivelFilterSelect.value;
    const searchValue = searchInput.value.trim().toLowerCase();

    const filtered = allCidadaos.filter(c => {
      const matchClasse = classeFilter === 'ALL' || c.classe === classeFilter;
      const matchNivel = nivelFilter === 'ALL' || c.nivelAcesso === nivelFilter;
      const matchSearch = !searchValue ||
        c.nome.toLowerCase().includes(searchValue) ||
        c.hwidSoc.toLowerCase().includes(searchValue) ||
        (c.modeloSoc && c.modeloSoc.toLowerCase().includes(searchValue));
      return matchClasse && matchNivel && matchSearch;
    });

    renderTable(filtered);
  }

  function updateKpisFromList() {
    kpiTotal.textContent = String(allCidadaos.length);
    const restrito = allCidadaos.filter(c => c.nivelAcesso === 'MILITAR' || c.nivelAcesso === 'REALEZA').length;
    kpiRestrito.textContent = String(restrito);

    if (allCidadaos.length === 0) {
      kpiFabricante.textContent = '—';
      return;
    }

    const counts = {};
    allCidadaos.forEach(c => {
      counts[c.criadoraSoc] = (counts[c.criadoraSoc] || 0) + 1;
    });
    const top = Object.entries(counts).sort((a, b) => b[1] - a[1])[0];
    kpiFabricante.textContent = top ? top[0] : '—';
  }

  async function loadDashboard() {
    try {
      const response = await fetch('/cidadaos');
      if (response.status === 401 || response.status === 403) {
        window.location.href = '/login';
        return;
      }
      if (!response.ok) {
        throw new Error('Falha ao carregar dados dos ativos.');
      }

      allCidadaos = await response.json();
      updateKpisFromList();
      applyFilters();
    } catch (error) {
      tableBody.innerHTML = '';
      const tr = document.createElement('tr');
      const td = document.createElement('td');
      td.colSpan = 8;
      td.className = 'table-empty';
      td.style.color = 'var(--arasaka-red)';
      td.textContent = error.message;
      tr.appendChild(td);
      tableBody.appendChild(tr);
    }
  }

  function openEditModal(cidadao) {
    document.getElementById('editId').value = cidadao.id;
    document.getElementById('editHwidBadge').textContent = cidadao.hwidSoc;
    document.getElementById('editNome').value = cidadao.nome;
    document.getElementById('editIdade').value = cidadao.idade;
    document.getElementById('editModeloSoc').value = cidadao.modeloSoc || '';
    document.getElementById('editCriadoraSoc').value = cidadao.criadoraSoc;
    document.getElementById('editClasse').value = cidadao.classe;
    document.getElementById('editNivelAcesso').value = cidadao.nivelAcesso;
    document.getElementById('editCaminhoFoto').value = cidadao.caminhoFoto || '';
    editModal.classList.add('show');
  }

  function closeEditModal() {
    editModal.classList.remove('show');
  }

  function openDeleteModal(cidadao) {
    pendingDeleteId = cidadao.id;
    deleteConfirmText.textContent = `Tem certeza que deseja remover "${cidadao.nome}" (HWID: ${cidadao.hwidSoc}) do Datacenter?`;
    deleteModal.classList.add('show');
  }

  function closeDeleteModal() {
    pendingDeleteId = null;
    deleteModal.classList.remove('show');
  }

  editForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('editId').value;
    const payload = {
      nome: document.getElementById('editNome').value.trim(),
      idade: Number(document.getElementById('editIdade').value),
      modeloSoc: document.getElementById('editModeloSoc').value.trim(),
      criadoraSoc: document.getElementById('editCriadoraSoc').value,
      classe: document.getElementById('editClasse').value,
      nivelAcesso: document.getElementById('editNivelAcesso').value,
      caminhoFoto: document.getElementById('editCaminhoFoto').value.trim() || null
    };

    try {
      const response = await fetch(`/cidadaos/${id}`, {
        method: 'PUT',
        headers: getCsrfHeaders({ 'Content-Type': 'application/json' }),
        body: JSON.stringify(payload)
      });

      if (response.ok) {
        closeEditModal();
        showToast('Ativo Atualizado', 'Registro atualizado no Datacenter Arasaka.');
        await loadDashboard();
      } else {
        const err = await response.json().catch(() => ({}));
        const msg = err.fieldErrors ? Object.values(err.fieldErrors).join(' ') : (err.message || 'Falha ao atualizar.');
        showToast('Erro ao Atualizar', msg, true);
      }
    } catch {
      showToast('Falha de Conexão', 'Não foi possível salvar alterações.', true);
    }
  });

  confirmDeleteBtn.addEventListener('click', async () => {
    if (!pendingDeleteId) return;
    const id = pendingDeleteId;

    try {
      const response = await fetch(`/cidadaos/${id}`, {
        method: 'DELETE',
        headers: getCsrfHeaders()
      });

      if (response.ok) {
        closeDeleteModal();
        showToast('Registro Revogado', `Ativo #${id} removido do Datacenter.`);
        await loadDashboard();
      } else {
        showToast('Erro', `Não foi possível excluir o ativo #${id}.`, true);
      }
    } catch {
      showToast('Falha de Conexão', 'Não foi possível excluir o registro.', true);
    }
  });

  [closeEditModalBtn, cancelEditBtn].forEach(btn => btn.addEventListener('click', closeEditModal));
  [closeDeleteModalBtn, cancelDeleteBtn].forEach(btn => btn.addEventListener('click', closeDeleteModal));

  window.addEventListener('click', (event) => {
    if (event.target === editModal) closeEditModal();
    if (event.target === deleteModal) closeDeleteModal();
  });

  searchInput.addEventListener('input', applyFilters);
  filterSelect.addEventListener('change', applyFilters);
  nivelFilterSelect.addEventListener('change', applyFilters);

  await loadDashboard();
});
