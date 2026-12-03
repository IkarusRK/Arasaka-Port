document.addEventListener('DOMContentLoaded', () => {
  const formRegisto = document.getElementById('cidadaoForm');
  const submitButton = document.getElementById('btnSubmitAtivo');
  const nomeInput = document.getElementById('nome');
  const idadeInput = document.getElementById('idade');
  const modeloInput = document.getElementById('modeloSoc');
  const criadoraSelect = document.getElementById('criadoraSoc');
  const classeSelect = document.getElementById('classe');
  const nivelSelect = document.getElementById('nivelAcesso');
  const urlFotoInput = document.getElementById('caminhoFoto');

  const previewImage = document.getElementById('profilePicPreview');
  const errorDiv = document.getElementById('profilePicError');
  const previewNome = document.getElementById('previewNome');
  const previewIdade = document.getElementById('previewIdade');
  const previewModelo = document.getElementById('previewModelo');
  const previewFabricante = document.getElementById('previewFabricante');
  const previewClasse = document.getElementById('previewClasse');
  const previewNivel = document.getElementById('previewNivel');
  const previewHwid = document.getElementById('previewHwid');

  const modal = document.getElementById('modalLogin');
  const btnLoginAdm = document.getElementById('btnLoginAdm');
  const spanFechar = document.getElementById('fecharModal');

  const defaultIcon = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCIgZmlsbD0iIzU1NTU1NSI+PHBhdGggZD0iTTIxIDE5VjVINWMtMS4xIDAtMiAuOS0yIDJ2MTBjMCAxLjEuOSAyIDIgMmgxNGMxLjEgMCAyLS45IDItMnpNNi41IDE1LjVMMTAgMTJsMyA0aDQuNWwtNi41LTguNUw2LjUgMTUuNXoiLz48L3N2Zz4=';

  function getCsrfToken() {
    const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
    return match ? decodeURIComponent(match[1]) : null;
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

    setTimeout(() => toast.remove(), 5500);
  }

  function syncDossierPreview() {
    const nome = nomeInput.value.trim();
    const idade = idadeInput.value.trim();
    const modelo = modeloInput.value.trim();

    previewNome.textContent = nome ? nome.toUpperCase() : 'AGUARDANDO ENTRADA...';
    previewIdade.textContent = idade ? `${idade} ANOS` : '—';
    previewModelo.textContent = modelo || '—';
    previewFabricante.textContent = criadoraSelect.value;
    previewClasse.textContent = classeSelect.options[classeSelect.selectedIndex].text.toUpperCase();
    previewNivel.textContent = nivelSelect.value;
  }

  previewImage.onerror = function () {
    this.style.display = 'none';
    errorDiv.style.display = 'block';
  };

  previewImage.onload = function () {
    this.style.display = 'block';
    errorDiv.style.display = 'none';
  };

  urlFotoInput.addEventListener('input', () => {
    const url = urlFotoInput.value.trim();
    if (url) {
      previewImage.src = url;
    } else {
      previewImage.src = defaultIcon;
      previewImage.style.display = 'block';
      errorDiv.style.display = 'none';
    }
  });

  [nomeInput, idadeInput, modeloInput].forEach(el => el.addEventListener('input', syncDossierPreview));
  [criadoraSelect, classeSelect, nivelSelect].forEach(el => el.addEventListener('change', syncDossierPreview));
  syncDossierPreview();

  formRegisto.addEventListener('submit', async function (e) {
    e.preventDefault();

    const payload = {
      nome: nomeInput.value.trim(),
      idade: Number(idadeInput.value),
      modeloSoc: modeloInput.value.trim(),
      criadoraSoc: criadoraSelect.value,
      classe: classeSelect.value,
      nivelAcesso: nivelSelect.value,
      caminhoFoto: urlFotoInput.value.trim() || null
    };

    const headers = { 'Content-Type': 'application/json' };
    const csrfToken = getCsrfToken();
    if (csrfToken) {
      headers['X-XSRF-TOKEN'] = csrfToken;
    }

    submitButton.disabled = true;
    try {
      const response = await fetch('/cidadaos', {
        method: 'POST',
        headers,
        body: JSON.stringify(payload)
      });

      if (response.ok) {
        const criado = await response.json();
        previewHwid.textContent = criado.hwidSoc;
        showToast('Ativo Registrado', `${criado.nome} — HWID: ${criado.hwidSoc}`);
        formRegisto.reset();
        previewImage.src = defaultIcon;
        syncDossierPreview();
      } else {
        let mensagem = 'Falha ao registrar ativo.';
        try {
          const errJson = await response.json();
          if (errJson.fieldErrors && Object.keys(errJson.fieldErrors).length > 0) {
            mensagem = Object.values(errJson.fieldErrors).join(' ');
          } else if (errJson.message) {
            mensagem = errJson.message;
          }
        } catch {
          mensagem = await response.text();
        }
        showToast('Erro de Validação', mensagem, true);
      }
    } catch {
      showToast('Falha de Conexão', 'Não foi possível comunicar com o servidor Arasaka.', true);
    } finally {
      submitButton.disabled = false;
    }
  });

  function openLoginModal() {
    modal.classList.add('show');
    document.getElementById('usuario').focus();
  }

  function closeLoginModal() {
    modal.classList.remove('show');
  }

  btnLoginAdm.addEventListener('click', openLoginModal);
  spanFechar.addEventListener('click', closeLoginModal);

  window.addEventListener('click', (event) => {
    if (event.target === modal) {
      closeLoginModal();
    }
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && modal.classList.contains('show')) {
      closeLoginModal();
    }
  });
});
