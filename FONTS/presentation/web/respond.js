const sessionInfo = document.getElementById('sessionInfo');
const respondStatus = document.getElementById('respondStatus');
const respondAnswerForm = document.getElementById('respondAnswerForm');
const respondSurveyTitle = document.getElementById('respondSurveyTitle');
const respondSurveyMeta = document.getElementById('respondSurveyMeta');
const respondQuestionsList = document.getElementById('respondQuestionsList');
const respondSubmitAll = document.getElementById('respondSubmitAll');
const respondSaveButton = document.getElementById('respondSave');

let respondContext = null;

const sanitizeNumericInput = (value) => {
    if (value === undefined || value === null) return '';
    let cleaned = String(value).replace(/[^0-9.\-]/g, '');
    // Allow a single leading minus
    if (cleaned.includes('-')) {
        cleaned = cleaned.replace(/-/g, '');
        cleaned = '-' + cleaned;
    }
    // Allow a single decimal point
    const parts = cleaned.split('.');
    if (parts.length > 2) {
        cleaned = parts[0] + '.' + parts.slice(1).join('');
    }
    return cleaned;
};

const parseStrictNumeric = (raw) => {
    const trimmed = (raw ?? '').trim();
    if (trimmed === '') return null;
    if (!/^-?\d+(\.\d+)?$/.test(trimmed)) return undefined;
    return Number(trimmed);
};

// Sanitize free-text answers, keeping letters, digits, spaces and accents (ñ, ç, tildes).
const sanitizeFreeText = (raw) => {
    const original = (raw ?? '').trim();
    const cleaned = original.replace(/[^A-Za-z0-9ÁÉÍÓÚÜáéíóúüÑñÇç\s]/g, '');
    const collapsed = cleaned.replace(/\s+/g, ' ').trim();
    return {
        sanitized: collapsed === '' ? null : collapsed,
        changed: collapsed !== original
    };
};

// Persistent modal to warn about text sanitization
const ensureSanitizeModal = () => {
    let overlay = document.getElementById('sanitizeModal');
    if (overlay) return overlay;

    overlay = document.createElement('div');
    overlay.id = 'sanitizeModal';
    overlay.className = 'modal-overlay hidden';

    const content = document.createElement('div');
    content.className = 'modal-content card compact-modal';

    const title = document.createElement('h3');
    title.textContent = 'Limpiar caracteres especiales';
    content.appendChild(title);

    const body = document.createElement('p');
    body.className = 'description';
    body.textContent = 'Se eliminarán los caracteres especiales de las respuestas de texto antes de enviarlas. ¿Quieres continuar?';
    content.appendChild(body);

    const buttons = document.createElement('div');
    buttons.className = 'button-row left-buttons';

    const cancelBtn = document.createElement('button');
    cancelBtn.type = 'button';
    cancelBtn.className = 'ghost';
    cancelBtn.textContent = 'Cancelar';

    const confirmBtn = document.createElement('button');
    confirmBtn.type = 'button';
    confirmBtn.className = 'primary';
    confirmBtn.textContent = 'Aceptar';

    buttons.append(cancelBtn, confirmBtn);
    content.appendChild(buttons);
    overlay.appendChild(content);
    document.body.appendChild(overlay);

    overlay._cancelBtn = cancelBtn;
    overlay._confirmBtn = confirmBtn;
    return overlay;
};

const askSanitizeConfirmation = () =>
    new Promise((resolve) => {
        const overlay = ensureSanitizeModal();
        overlay.classList.remove('hidden');

        const cleanup = (result) => {
            overlay.classList.add('hidden');
            overlay._confirmBtn.onclick = null;
            overlay._cancelBtn.onclick = null;
            overlay.onclick = null;
            resolve(result);
        };

        overlay._confirmBtn.onclick = () => cleanup(true);
        overlay._cancelBtn.onclick = () => cleanup(false);
        overlay.onclick = (e) => {
            if (e.target === overlay) cleanup(false);
        };
    });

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

const loadRespondContext = () => {
    fetchJson('/api/respond/context').then((result) => {
        if (result.success) {
            respondContext = result.data;
            renderRespondContext();
        } else {
            if (respondStatus) {
                respondStatus.textContent = 'Error al cargar la encuesta.';
                respondStatus.classList.remove('hidden');
            }
            if (respondAnswerForm) respondAnswerForm.classList.add('hidden');
        }
    });
};

const renderRespondContext = () => {
    if (!respondStatus || !respondAnswerForm) return;
    const hasSurvey = respondContext?.hasSurvey && respondContext?.survey;
    const questions = Array.isArray(respondContext?.questions) ? respondContext.questions : [];
    const alreadyAnswered = !!respondContext?.alreadyAnswered;
    if (!hasSurvey) {
        respondStatus.textContent = 'Ninguna encuesta preparada. Vuelve al listado y selecciona una.';
        respondStatus.classList.remove('hidden');
        respondAnswerForm.classList.add('hidden');
        return;
    }
    if (!questions.length) {
        respondStatus.textContent = 'La encuesta seleccionada no tiene preguntas todavia.';
        respondStatus.classList.remove('hidden');
        respondAnswerForm.classList.add('hidden');
        return;
    }
    respondStatus.classList.add('hidden');
    respondAnswerForm.classList.remove('hidden');
    if (respondSurveyTitle) respondSurveyTitle.textContent = respondContext.survey.title || 'Encuesta';
    if (respondSurveyMeta) respondSurveyMeta.textContent = describeSurveyMeta(respondContext.survey);
    if (alreadyAnswered) {
        respondStatus.textContent = 'Ya has respondido a esta encuesta.';
        respondStatus.classList.remove('hidden');
        if (respondSubmitAll) {
            respondSubmitAll.disabled = true;
            respondSubmitAll.textContent = 'Ya respondida';
        }
    } else if (respondSubmitAll) {
        respondSubmitAll.disabled = false;
        respondSubmitAll.textContent = 'Enviar todas las respuestas';
    }
    renderAllQuestions(questions);
};

const renderAllQuestions = (questions) => {
    if (!respondQuestionsList) return;
    respondQuestionsList.innerHTML = '';
    
    questions.forEach((question) => {
        const card = document.createElement('article');
        card.className = 'respond-question-card';
        card.dataset.uuid = question.uuid;
        card.dataset.type = question.type;
        
        const header = document.createElement('div');
        header.className = 'respond-question-header';
        
        const title = document.createElement('h4');
        title.textContent = `${question.index}. ${question.title}`;
        
        const typeBadge = document.createElement('span');
        typeBadge.className = 'type-badge';
        typeBadge.textContent = getTypeLabel(question.type);
        
        header.append(title, typeBadge);
        card.appendChild(header);
        
        const inputArea = document.createElement('div');
        inputArea.className = 'respond-question-input';
        
        if (question.type === 'NUMERIC') {
            const input = document.createElement('input');
            input.type = 'text';
            input.inputMode = 'decimal';
            input.pattern = '^-?\\d+(\\.\\d+)?$';
            input.placeholder = 'Introduce un numero (ej: 4.5)';
            input.className = 'respond-input-numeric';
            input.addEventListener('input', () => {
                const cleaned = sanitizeNumericInput(input.value);
                if (input.value !== cleaned) {
                    input.value = cleaned;
                }
            });
            inputArea.appendChild(input);
        } else if (question.type === 'TEXT') {
            const textarea = document.createElement('textarea');
            textarea.rows = 2;
            textarea.placeholder = 'Escribe tu respuesta...';
            textarea.className = 'respond-input-text';
            inputArea.appendChild(textarea);
        } else if (question.type === 'CHOICE') {
            const meta = document.createElement('p');
            meta.className = 'choice-meta';
            const max = question.maxSelections ?? question.options?.length ?? 1;
            meta.textContent = `Selecciona hasta ${max} opcion(es)`;
            inputArea.appendChild(meta);
            
            const optionsGrid = document.createElement('div');
            optionsGrid.className = 'choice-option-grid';
            optionsGrid.dataset.max = max;
            
            const options = Array.isArray(question.options) ? question.options : [];
            options.forEach((option, index) => {
                const label = document.createElement('label');
                const checkbox = document.createElement('input');
                checkbox.type = 'checkbox';
                checkbox.value = String(index + 1);
                checkbox.addEventListener('change', (e) => enforceChoiceLimit(e, optionsGrid, max));
                const text = document.createElement('span');
                text.textContent = option;
                label.append(checkbox, text);
                optionsGrid.appendChild(label);
            });
            inputArea.appendChild(optionsGrid);
        }
        
        card.appendChild(inputArea);
        respondQuestionsList.appendChild(card);
    });
};

const getTypeLabel = (type) => {
    switch (type) {
        case 'NUMERIC': return 'Numerica';
        case 'TEXT': return 'Texto';
        case 'CHOICE': return 'Opcion multiple';
        default: return type;
    }
};

const enforceChoiceLimit = (event, container, max) => {
    if (!container || !max) return;
    const checked = container.querySelectorAll('input[type="checkbox"]:checked');
    if (checked.length > max) {
        event.target.checked = false;
    }
};

const collectAllAnswers = () => {
    const answers = [];
    let invalidNumeric = false;
    let textChanged = false;
    if (!respondQuestionsList) return { answers, invalidNumeric, textChanged };
    
    const cards = respondQuestionsList.querySelectorAll('.respond-question-card');
    cards.forEach((card) => {
        const uuid = card.dataset.uuid;
        const type = card.dataset.type;
        const payload = { uuid };
        
        if (type === 'NUMERIC') {
            const input = card.querySelector('.respond-input-numeric');
            const rawValue = input?.value?.trim() ?? '';
            const parsed = parseStrictNumeric(rawValue);
            if (parsed === undefined) {
                invalidNumeric = true;
            } else {
                payload.numeric = parsed;
            }
        } else if (type === 'TEXT') {
            const textarea = card.querySelector('.respond-input-text');
            const rawText = textarea?.value ?? '';
            const { sanitized, changed } = sanitizeFreeText(rawText);
            payload.text = sanitized;
            if (changed) textChanged = true;
        } else if (type === 'CHOICE') {
            const optionsGrid = card.querySelector('.choice-option-grid');
            const selected = optionsGrid
                ? Array.from(optionsGrid.querySelectorAll('input[type="checkbox"]:checked'))
                      .map((input) => Number(input.value))
                      .filter((value) => !Number.isNaN(value))
                : [];
            payload.selection = selected;
        }
        
        answers.push(payload);
    });
    
    return { answers, invalidNumeric, textChanged };
};

const submitAllAnswers = async () => {
    const { answers, invalidNumeric, textChanged } = collectAllAnswers();
    if (invalidNumeric) {
        showToast('Revisa los valores numericos: solo se permiten digitos y punto decimal.', 'error');
        return;
    }
    if (textChanged) {
        const confirmSanitize = await askSanitizeConfirmation();
        if (!confirmSanitize) return;
    }
    if (!answers.length) {
        showToast('No hay preguntas que responder', 'warning');
        return;
    }
    if (respondContext?.alreadyAnswered) {
        showToast('Ya has respondido a esta encuesta.', 'info');
        return;
    }
    
    if (respondSubmitAll) {
        respondSubmitAll.disabled = true;
        respondSubmitAll.textContent = 'Enviando...';
    }
    
    let successCount = 0;
    let errorCount = 0;
    let savingMessage = 'Enviando...';
    
    for (const payload of answers) {
        try {
            const result = await fetchJson('/api/respond/answer', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            if (result.success) {
                successCount++;
            } else {
                errorCount++;
            }
        } catch (error) {
            errorCount++;
        }
    }
    if (respondSubmitAll) {
        respondSubmitAll.disabled = false;
        respondSubmitAll.textContent = 'Enviar todas las respuestas';
    }
    
    if (successCount > 0) {
        const message = errorCount > 0
            ? `Se enviaron ${successCount} respuestas (con ${errorCount} error/es)`
            : `Se enviaron ${successCount} respuestas correctamente`;
        showToast(message, errorCount > 0 ? 'warning' : 'success');
    } else if (errorCount > 0) {
        showToast('Error al enviar las respuestas', 'error');
    }
};

if (respondSubmitAll) {
    respondSubmitAll.addEventListener('click', submitAllAnswers);
}

if (respondSaveButton) {
    respondSaveButton.classList.add('hidden');
}

loadSessionInfo();
loadRespondContext();
