const surveyList = document.getElementById('surveyList');
const sessionInfo = document.getElementById('sessionInfo');
const listReturnButton = document.getElementById('listReturn');
const listExitButton = document.getElementById('listExit');
const filterSelect = document.getElementById('filterSelect');
const orderSelect = document.getElementById('orderSelect');
const searchInput = document.getElementById('searchInput');
const createSurveyBtn = document.getElementById('createSurveyBtn');
const createModal = document.getElementById('createModal');
const createForm = document.getElementById('createForm');
const createTitle = document.getElementById('createTitle');
const createCancel = document.getElementById('createCancel');
const importFile = document.getElementById('importFile');
const importBtn = document.getElementById('importBtn');
const listSaveButton = document.getElementById('listSave');

let currentFilter = 'all';
let currentOrder = 'recent';
let searchTerm = '';
let isAdmin = false;
let cachedSurveys = [];
let respondedCount = null;
let sessionData = null;

// Permitir letras (incluyendo tildes/ñ/ç), numeros y espacios
const isValidName = (value) => /^[\p{L}0-9 ]+$/u.test(value || '');

const showToast = (message, type = 'info') => {
    if (!message) return;
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    requestAnimationFrame(() => toast.classList.add('visible'));
    setTimeout(() => {
        toast.classList.remove('visible');
        setTimeout(() => toast.remove(), 250);
    }, 3200);
};

const fetchJson = (url, options = {}) =>
    fetch(url, options).then((response) => response.json());

const requestExit = () =>
    fetchJson('/api/exit', { method: 'POST' }).then((result) => {
        sessionStorage.removeItem('session-info');
        return result;
    });

const redirectToLogin = () => {
    window.location.href = '/ui/login';
};

const shutdownServer = () => {
    requestExit().then(() => {
        redirectToLogin();
    });
};

const renderSessionInfo = () => {
    if (!sessionInfo) return;
    const user = sessionData?.user ?? 'desconocido';
    const role = sessionData?.role ?? 'sin rol';
    let text = `Sesion activa: ${user} (${role})`;
    if (typeof respondedCount === 'number') {
        text += ` · Encuestas respondidas: ${respondedCount}`;
    }
    sessionInfo.textContent = text;
};

const loadSessionInfo = () => {
    const stored = sessionStorage.getItem('session-info');
    if (!stored) {
        if (sessionInfo) sessionInfo.textContent = 'Sin informacion de usuario. Vuelve a la pagina de login.';
        isAdmin = false;
        syncAdminButtons();
        return;
    }
    try {
        sessionData = JSON.parse(stored);
        const user = sessionData.user ?? 'desconocido';
        const role = sessionData.role ?? 'sin rol';
        if (typeof sessionData.respondedCount === 'number') {
            respondedCount = sessionData.respondedCount;
        }
        renderSessionInfo();
        isAdmin = role.trim().toLowerCase() === 'admin';
        syncAdminButtons();
    } catch (error) {
        if (sessionInfo) sessionInfo.textContent = 'No se pudo leer la informacion almacenada.';
        isAdmin = false;
        syncAdminButtons();
    }
};

const syncAdminButtons = () => {
    if (createSurveyBtn) {
        createSurveyBtn.classList.toggle('hidden', !isAdmin);
    }
};

const renderSurveyList = (surveys = []) => {
    cachedSurveys = Array.isArray(surveys) ? surveys : [];
    renderFilteredSurveys();
};

const renderFilteredSurveys = () => {
    if (!surveyList) return;
    surveyList.innerHTML = '';
    
    // Apply local search filter
    let filtered = cachedSurveys;
    if (searchTerm) {
        const term = searchTerm.toLowerCase();
        filtered = cachedSurveys.filter((s) => 
            s.title?.toLowerCase().includes(term) || 
            s.creator?.toLowerCase().includes(term)
        );
    }
    
    if (!filtered.length) {
        const li = document.createElement('li');
        li.textContent = searchTerm 
            ? 'No hay encuestas que coincidan con la busqueda.'
            : 'No hay encuestas para mostrar.';
        surveyList.appendChild(li);
        return;
    }
    filtered.forEach((entry) => {
        const li = document.createElement('li');
        const title = document.createElement('h3');
        title.textContent = `${entry.title}`;
        const meta = document.createElement('div');
        meta.className = 'survey-meta';
        const author = document.createElement('span');
        author.textContent = `Autor: ${entry.creator}`;
        const created = document.createElement('span');
        created.textContent = entry.createdOn ? `Creada: ${entry.createdOn}` : 'Fecha sin registrar';
        const pill = document.createElement('span');
        pill.className = 'pill';
        pill.textContent = `${entry.questions} preguntas / ${entry.responses ?? 0} respuestas`;
        meta.append(author, created, pill);

        const actions = document.createElement('div');
        actions.className = 'survey-actions';

        // Boton Responder
        const respondButton = document.createElement('button');
        respondButton.type = 'button';
        respondButton.className = 'primary';
        const alreadyAnswered = !!entry.answered;
        respondButton.textContent = alreadyAnswered ? 'Respondida' : 'Responder';
        respondButton.disabled = alreadyAnswered;
        if (!alreadyAnswered) {
            respondButton.addEventListener('click', () => goToRespond(entry));
        }
        actions.appendChild(respondButton);

        // Boton Modificar (solo admin)
        if (isAdmin) {
            const editButton = document.createElement('button');
            editButton.type = 'button';
            editButton.className = 'ghost';
            editButton.textContent = 'Modificar/Consultar';
            editButton.addEventListener('click', () => goToAdmin(entry));
            actions.appendChild(editButton);

            const clusterButton = document.createElement('button');
            clusterButton.type = 'button';
            clusterButton.className = 'ghost';
            clusterButton.textContent = 'Clusters';
            clusterButton.addEventListener('click', () => goToClusters(entry));
            actions.appendChild(clusterButton);
        }

        li.append(title, meta, actions);
        surveyList.appendChild(li);
    });
};

const goToRespond = (survey) => {
    fetchJson('/api/surveys/select', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title: survey.title })
    }).then((result) => {
        if (result.success) {
            window.location.href = '/ui/respond';
        }
    });
};

const goToAdmin = (survey) => {
    fetchJson('/api/surveys/modify', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title: survey.title })
    }).then((result) => {
        if (result.success) {
            window.location.href = '/ui/admin';
        }
    });
};

const goToClusters = (survey) => {
    fetchJson('/api/surveys/modify', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title: survey.title })
    }).then((result) => {
        if (result.success) {
            window.location.href = '/ui/clusters';
        }
    });
};

const refreshSurveys = () => {
    const query = new URLSearchParams({ filter: currentFilter, order: currentOrder }).toString();
    fetchJson(`/api/surveys?${query}`).then((result) => {
        if (result.success && result.data) {
            currentFilter = result.data.filter ?? currentFilter;
            currentOrder = result.data.order ?? currentOrder;
            if (typeof result.data.respondedCount === 'number') {
                respondedCount = result.data.respondedCount;
                renderSessionInfo();
            }
            renderSurveyList(result.data.surveys ?? []);
        }
    });
};

const openCreateModal = () => {
    if (createModal) createModal.classList.remove('hidden');
};

const closeCreateModal = () => {
    if (createModal) createModal.classList.add('hidden');
    if (createForm) createForm.reset();
    if (importFile) importFile.value = '';
    if (importBtn) importBtn.disabled = true;
};

if (listReturnButton) {
    listReturnButton.addEventListener('click', redirectToLogin);
}

if (listExitButton) {
    listExitButton.addEventListener('click', shutdownServer);
}

if (listSaveButton) {
    listSaveButton.addEventListener('click', () => {
        const prev = listSaveButton.textContent;
        listSaveButton.disabled = true;
        listSaveButton.innerHTML = '<span class="spinner"></span> Guardando...';
        fetchJson('/api/save', { method: 'POST' })
            .then((result) => {
                if (result.success) {
                    showToast(result.data?.message || 'Datos guardados', 'success');
                } else {
                    showToast('No se pudo guardar: ' + (result.error || 'desconocido'), 'error');
                }
            })
            .catch(() => showToast('No se pudo guardar', 'error'))
            .finally(() => {
                listSaveButton.disabled = false;
                listSaveButton.textContent = prev;
            });
    });
}

if (filterSelect) {
    filterSelect.addEventListener('change', (event) => {
        currentFilter = event.target.value || 'all';
        refreshSurveys();
    });
}

if (orderSelect) {
    orderSelect.addEventListener('change', (event) => {
        currentOrder = event.target.value || 'recent';
        refreshSurveys();
    });
}

if (searchInput) {
    searchInput.addEventListener('input', (event) => {
        searchTerm = event.target.value.trim();
        renderFilteredSurveys();
    });
}

if (createSurveyBtn) {
    createSurveyBtn.addEventListener('click', openCreateModal);
}

if (createCancel) {
    createCancel.addEventListener('click', closeCreateModal);
}

if (createModal) {
    createModal.addEventListener('click', (event) => {
        if (event.target === createModal) closeCreateModal();
    });
}

if (createForm) {
    createForm.addEventListener('submit', (event) => {
        event.preventDefault();
        const title = createTitle?.value?.trim();
        if (!isValidName(title)) {
            showToast('El titulo solo puede contener letras, numeros y espacios.', 'warning');
            return;
        }
        if (!title) return;
        fetchJson('/api/surveys', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title })
        }).then((result) => {
            if (result.success) {
                closeCreateModal();
                refreshSurveys();
                showToast('Encuesta creada', 'success');
            } else {
                const msg = result.error || 'No se pudo crear la encuesta';
                showToast(msg, 'error');
            }
        }).catch(() => {
            showToast('No se pudo crear la encuesta', 'error');
        });
    });
}

// Habilitar boton importar cuando hay archivo
if (importFile) {
    importFile.addEventListener('change', () => {
        if (importBtn) {
            importBtn.disabled = !importFile.files || importFile.files.length === 0;
        }
    });
}

// Importar archivo CSV
if (importBtn) {
    importBtn.addEventListener('click', () => {
        if (!importFile?.files?.length) return;
        const file = importFile.files[0];
        const reader = new FileReader();
        reader.onload = (e) => {
            const content = e.target.result;
            fetchJson('/api/surveys/import-content', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ content, filename: file.name })
            }).then((result) => {
                if (result.success) {
                    closeCreateModal();
                    refreshSurveys();
                    showToast('Encuesta importada correctamente', 'success');
                } else {
                    showToast('Error al importar: ' + (result.error || 'desconocido'), 'error');
                }
            });
        };
        reader.onerror = () => {
            showToast('Error al leer el archivo', 'error');
        };
        reader.readAsText(file);
    });
}

loadSessionInfo();
refreshSurveys();
