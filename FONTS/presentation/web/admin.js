const sessionInfo = document.getElementById('sessionInfo');
const adminStatus = document.getElementById('adminStatus');
const adminEditSection = document.getElementById('adminEditSection');
const adminCurrentTitle = document.getElementById('adminCurrentTitle');
const adminCurrentMeta = document.getElementById('adminCurrentMeta');
const adminDeleteButton = document.getElementById('adminDelete');
const adminExportBtn = document.getElementById('adminExportBtn');
const adminQuestionForm = document.getElementById('adminQuestionForm');
const adminQuestionType = document.getElementById('adminQuestionType');
const adminChoiceFields = document.getElementById('adminChoiceFields');
const adminQuestionTitle = document.getElementById('adminQuestionTitle');
const adminOptionsList = document.getElementById('adminOptionsList');
const adminNewOption = document.getElementById('adminNewOption');
const adminAddOption = document.getElementById('adminAddOption');
const adminQuestionMax = document.getElementById('adminQuestionMax');
const adminMaxHint = document.getElementById('adminMaxHint');
const adminQuestionList = document.getElementById('adminQuestionList');
const adminQuestionEmpty = document.getElementById('adminQuestionEmpty');
const adminResponsesSection = document.getElementById('adminResponsesSection');
const adminResponsesList = document.getElementById('adminResponsesList');
const adminSaveButton = document.getElementById('adminSave');
const adminQuestionWeight = document.getElementById('adminQuestionWeight');

let adminContext = null;
let choiceOptions = [];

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

// Numeric helpers for weights (non-negative)
const sanitizeNumericInput = (value) => {
    if (value === undefined || value === null) return '';
    let cleaned = String(value).replace(/[^0-9.]/g, '');
    const parts = cleaned.split('.');
    if (parts.length > 2) {
        cleaned = parts[0] + '.' + parts.slice(1).join('');
    }
    return cleaned;
};

const parseStrictNumeric = (raw) => {
    const trimmed = (raw ?? '').trim();
    if (trimmed === '') return null;
    if (!/^\d+(\.\d+)?$/.test(trimmed)) return undefined;
    return Number(trimmed);
};

const describeSurveyMeta = (survey) => {
    if (!survey) return '';
    const parts = [];
    if (typeof survey.questionCount === 'number') {
        parts.push(`${survey.questionCount} preguntas`);
    }
    if (survey.createdOn) {
        parts.push(`Creada: ${survey.createdOn}`);
    }
    if (survey.creator) {
        parts.push(`Autor: ${survey.creator}`);
    }
    return parts.join(' - ');
};

const loadSessionInfo = () => {
    const stored = sessionStorage.getItem('session-info');
    if (!stored) {
        if (sessionInfo) sessionInfo.textContent = 'Sin informacion de usuario.';
        return;
    }
    try {
        const data = JSON.parse(stored);
        const user = data.user ?? 'desconocido';
        const role = data.role ?? 'sin rol';
        if (sessionInfo) sessionInfo.textContent = `Sesion activa: ${user} (${role})`;
    } catch (error) {
        if (sessionInfo) sessionInfo.textContent = 'No se pudo leer la informacion almacenada.';
    }
};

const loadAdminContext = () => {
    fetchJson('/api/admin/context').then((result) => {
        if (result.success) {
            adminContext = result.data;
            renderAdminContext();
        } else {
            showAdminStatus('Error al cargar la encuesta para modificar.');
        }
    });
};

const showAdminStatus = (message) => {
    if (adminStatus) {
        adminStatus.textContent = message;
        adminStatus.classList.remove('hidden');
    }
    if (adminEditSection) adminEditSection.classList.add('hidden');
};

const renderAdminContext = () => {
    if (!adminEditSection) return;
    if (!adminContext || !adminContext.canModify || !adminContext.survey) {
        showAdminStatus('Ninguna encuesta preparada para modificar. Vuelve al listado y selecciona una.');
        return;
    }
    if (adminStatus) adminStatus.classList.add('hidden');
    adminEditSection.classList.remove('hidden');
    const survey = adminContext.survey;
    if (adminCurrentTitle) adminCurrentTitle.textContent = survey.title || 'Encuesta';
    if (adminCurrentMeta) adminCurrentMeta.textContent = describeSurveyMeta(survey);
    renderQuestionList(adminContext.questions ?? []);
    loadResponses();
};

const renderQuestionList = (questions = []) => {
    if (!adminQuestionList || !adminQuestionEmpty) return;
    adminQuestionList.innerHTML = '';
    if (!Array.isArray(questions) || !questions.length) {
        adminQuestionEmpty.classList.remove('hidden');
        return;
    }
    adminQuestionEmpty.classList.add('hidden');
    questions.forEach((question) => {
        const card = document.createElement('article');
        card.className = 'question-card';

        const heading = document.createElement('h4');
        heading.textContent = `${question.index}. ${question.title}`;
        card.appendChild(heading);

        const meta = document.createElement('p');
        meta.className = 'question-meta';
        const typeLabel = question.type === 'NUMERIC' ? 'Numerica' : question.type === 'TEXT' ? 'Texto' : 'Opciónes';
        meta.textContent = `Tipo: ${typeLabel} - Peso: ${question.weight ?? 1}`;
        card.appendChild(meta);

        if (Array.isArray(question.options) && question.options.length) {
            const optionMeta = document.createElement('p');
            optionMeta.className = 'question-meta';
            const maxSelections = question.maxSelections ?? question.options.length;
            optionMeta.textContent = `Opciónes (max ${maxSelections})`;
            card.appendChild(optionMeta);
            const list = document.createElement('ul');
            list.className = 'option-list';
            question.options.forEach((option) => {
                const li = document.createElement('li');
                li.textContent = option;
                list.appendChild(li);
            });
            card.appendChild(list);
        }

        adminQuestionList.appendChild(card);
    });
};

const toggleChoiceFields = () => {
    if (!adminChoiceFields || !adminQuestionType) return;
    const isChoice = adminQuestionType.value === 'choice';
    adminChoiceFields.classList.toggle('hidden', !isChoice);
    if (!isChoice) {
        choiceOptions = [];
        renderOptionsList();
        if (adminQuestionMax) adminQuestionMax.value = '1';
        updateMaxConstraints();
    }
};

const renderOptionsList = () => {
    if (!adminOptionsList) return;
    adminOptionsList.innerHTML = '';
    if (choiceOptions.length === 0) {
        const empty = document.createElement('p');
        empty.className = 'description';
        empty.textContent = 'No hay opciónes añadidas. Escribe una opción abajo y pulsa "Añadir opción".';
        adminOptionsList.appendChild(empty);
        return;
    }
    choiceOptions.forEach((option, index) => {
        const item = document.createElement('div');
        item.className = 'option-item';

        const number = document.createElement('span');
        number.className = 'option-number';
        number.textContent = `${index + 1}.`;

        const text = document.createElement('span');
        text.className = 'option-text';
        text.textContent = option;

        const removeBtn = document.createElement('button');
        removeBtn.type = 'button';
        removeBtn.className = 'option-remove';
        removeBtn.textContent = '×';
        removeBtn.title = 'Quitar opción';
        removeBtn.addEventListener('click', () => removeOption(index));

        item.append(number, text, removeBtn);
        adminOptionsList.appendChild(item);
    });
};

const addOption = () => {
    if (!adminNewOption) return;
    const value = adminNewOption.value.trim();
    if (!value) return;
    choiceOptions.push(value);
    adminNewOption.value = '';
    renderOptionsList();
    updateMaxConstraints();
    adminNewOption.focus();
};

const removeOption = (index) => {
    choiceOptions.splice(index, 1);
    renderOptionsList();
    updateMaxConstraints();
};

const updateMaxConstraints = () => {
    if (!adminQuestionMax) return;
    const total = choiceOptions.length;
    // Set max attribute to limit input
    adminQuestionMax.max = total > 0 ? total : 1;
    // Adjust current value if it exceeds options count
    const currentMax = Number(adminQuestionMax.value) || 1;
    if (total > 0 && currentMax > total) {
        adminQuestionMax.value = total;
    }
    updateMaxHint();
};

const updateMaxHint = () => {
    if (!adminMaxHint || !adminQuestionMax) return;
    const max = Number(adminQuestionMax.value) || 1;
    const total = choiceOptions.length;
    if (total === 0) {
        adminMaxHint.textContent = '(añade opciónes primero)';
    } else if (max > total) {
        adminMaxHint.textContent = `⚠️ No puede ser mayor que ${total}`;
        adminMaxHint.style.color = '#dc2626';
    } else if (max === 1) {
        adminMaxHint.textContent = `(seleccion unica de ${total} opciónes)`;
        adminMaxHint.style.color = '';
    } else {
        adminMaxHint.textContent = `(hasta ${max} de ${total} opciónes)`;
        adminMaxHint.style.color = '';
    }
};

if (adminAddOption) {
    adminAddOption.addEventListener('click', addOption);
}

if (adminNewOption) {
    adminNewOption.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            addOption();
        }
    });
}

if (adminQuestionMax) {
    adminQuestionMax.addEventListener('input', () => {
        // Enforce max constraint on input
        const total = choiceOptions.length;
        const current = Number(adminQuestionMax.value) || 1;
        if (total > 0 && current > total) {
            adminQuestionMax.value = total;
        }
        if (current < 1) {
            adminQuestionMax.value = 1;
        }
        updateMaxHint();
    });
}

if (adminQuestionWeight) {
    adminQuestionWeight.addEventListener('input', () => {
        const cleaned = sanitizeNumericInput(adminQuestionWeight.value);
        if (cleaned !== adminQuestionWeight.value) {
            adminQuestionWeight.value = cleaned;
        }
    });
}

if (adminDeleteButton) {
    adminDeleteButton.addEventListener('click', () => {
        if (!confirm('¿Seguro que deseas eliminar esta encuesta?')) return;
        fetchJson('/api/admin/delete', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ confirm: true })
        }).then((result) => {
            if (result.success) {
                window.location.href = '/ui/surveys';
            }
        });
    });
}

if (adminExportBtn) {
    adminExportBtn.addEventListener('click', () => {
        fetchJson('/api/admin/export-content').then((result) => {
            if (result.success && result.data?.content) {
                const filename = result.data?.filename || 'encuesta_export.csv';
                const blob = new Blob([result.data.content], { type: 'text/csv;charset=utf-8;' });
                const link = document.createElement('a');
                link.href = URL.createObjectURL(blob);
                link.download = filename;
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
                URL.revokeObjectURL(link.href);
            } else {
                showToast('Error al exportar: ' + (result.error || 'desconocido'), 'error');
            }
        });
    });
}

if (adminQuestionForm) {
    adminQuestionForm.addEventListener('submit', (event) => {
        event.preventDefault();
        const type = adminQuestionType?.value;
        const title = adminQuestionTitle?.value?.trim();
        if (!title) return;
        const titleOk = /^[A-Za-z0-9ÁÉÍÓÚÜáéíóúüÑñÇç\s]+$/.test(title);
        if (!titleOk) {
            showToast('El enunciado no puede contener simbolos; solo letras, numeros, espacios.', 'warning');
            return;
        }
        const parsedWeight = parseStrictNumeric(adminQuestionWeight?.value);
        if (parsedWeight === undefined) {
            showToast('Peso invalido: usa solo digitos y punto decimal (>= 0).', 'warning');
            return;
        }
        const weight = parsedWeight === null ? 1.0 : parsedWeight;
        if (weight < 0) {
            showToast('El peso debe ser mayor o igual a 0.', 'warning');
            return;
        }
        const payload = { type, title, weight };
        if (type === 'choice') {
            if (choiceOptions.length === 0) {
                showToast('Debes añadir al menos una opción', 'warning');
                return;
            }
            payload.options = [...choiceOptions];
            const max = Number(adminQuestionMax?.value) || 1;
            if (max < 1 || max > choiceOptions.length) {
                showToast('El máximo debe estar entre 1 y el numero de opciónes', 'warning');
                return;
            }
            payload.maxSelections = max;
        }
        fetchJson('/api/admin/questions', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        }).then((result) => {
            if (result.success) {
                adminQuestionForm.reset();
                if (adminQuestionType) adminQuestionType.value = 'text';
                choiceOptions = [];
                renderOptionsList();
                toggleChoiceFields();
                loadAdminContext();
            }
        });
    });
}

if (adminQuestionType) {
    adminQuestionType.addEventListener('change', toggleChoiceFields);
    toggleChoiceFields();
}

const loadResponses = () => {
    fetchJson('/api/admin/responses').then((result) => {
        if (result.success && result.data) {
            renderResponses(result.data.responses ?? []);
        } else {
            if (adminResponsesSection) adminResponsesSection.classList.add('hidden');
        }
    }).catch(() => {
        if (adminResponsesSection) adminResponsesSection.classList.add('hidden');
    });
};

const manualSave = () => {
    fetchJson('/api/save', { method: 'POST' })
        .then((result) => {
            if (result.success) {
                showToast(result.data?.message || 'Datos guardados', 'success');
            } else {
                showToast('No se pudo guardar: ' + (result.error || 'desconocido'), 'error');
            }
        })
        .catch(() => showToast('No se pudo guardar', 'error'));
};

if (adminSaveButton) {
    adminSaveButton.addEventListener('click', () => {
        const prev = adminSaveButton.textContent;
        adminSaveButton.disabled = true;
        adminSaveButton.innerHTML = '<span class="spinner"></span> Guardando...';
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
                adminSaveButton.disabled = false;
                adminSaveButton.textContent = prev;
            });
    });
}

const renderResponses = (responses) => {
    if (!adminResponsesSection || !adminResponsesList) return;
    
    // Check if there are any responses at all
    const hasAnyResponses = responses.some((q) => q.answers && q.answers.length > 0);
    
    if (!responses.length) {
        adminResponsesSection.classList.add('hidden');
        return;
    }
    
    adminResponsesSection.classList.remove('hidden');
    adminResponsesList.innerHTML = '';
    
    responses.forEach((question) => {
        const card = document.createElement('article');
        card.className = 'response-card';
        
        const header = document.createElement('div');
        header.className = 'response-card-header';
        
        const title = document.createElement('h4');
        title.textContent = `${question.index}. ${question.title}`;
        
        const count = document.createElement('span');
        count.className = 'response-count';
        const answerCount = question.answers?.length ?? 0;
        count.textContent = `${answerCount} respuesta${answerCount !== 1 ? 's' : ''}`;
        
        header.append(title, count);
        
        const body = document.createElement('div');
        body.className = 'response-card-body hidden';
        
        if (answerCount === 0) {
            const noResp = document.createElement('p');
            noResp.className = 'no-responses';
            noResp.textContent = 'Aun no hay respuestas para esta pregunta.';
            body.appendChild(noResp);
        } else {
            const list = document.createElement('ul');
            question.answers.forEach((answer) => {
                const li = document.createElement('li');
                li.textContent = answer;
                list.appendChild(li);
            });
            body.appendChild(list);
        }
        
        header.addEventListener('click', () => {
            body.classList.toggle('hidden');
            header.classList.toggle('expanded');
        });
        
        card.append(header, body);
        adminResponsesList.appendChild(card);
    });
};

loadSessionInfo();
loadAdminContext();
