const sessionInfo = document.getElementById('sessionInfo');
const clusterStatus = document.getElementById('clusterStatus');
const clusterSection = document.getElementById('clusterSection');
const clusterSurveyTitle = document.getElementById('clusterSurveyTitle');
const clusterSurveyMeta = document.getElementById('clusterSurveyMeta');
const clusterForm = document.getElementById('clusterForm');
const clusterAlgorithm = document.getElementById('clusterAlgorithm');
const clusterStrategy = document.getElementById('clusterStrategy');
const clusterK = document.getElementById('clusterK');
const clusterMessages = document.getElementById('clusterMessages');
const clusterList = document.getElementById('clusterList');
const clusterEmpty = document.getElementById('clusterEmpty');
const clustersSaveButton = document.getElementById('clustersSave');
const clustersExitButton = document.getElementById('clustersExit');
const pcaModal = document.getElementById('pcaModal');
const pcaImage = document.getElementById('pcaImage');
const pcaClose = document.getElementById('pcaClose');
const jsonModal = document.getElementById('jsonModal');
const jsonContent = document.getElementById('jsonContent');
const jsonClose = document.getElementById('jsonClose');
const tableModal = document.getElementById('tableModal');
const tableBody = document.getElementById('tableBody');
const tableClose = document.getElementById('tableClose');
const tableMeta = document.getElementById('tableMeta');
let pcaCurrentScale = 1;
let pcaOffsetX = 0;
let pcaOffsetY = 0;
let isPanning = false;
let panStartX = 0;
let panStartY = 0;
let panBaseOffsetX = 0;
let panBaseOffsetY = 0;
const PCA_MIN_ZOOM = 1;
const PCA_MAX_ZOOM = 4;
const PCA_ZOOM_STEP = 0.3;
const OPTIMAL_STORAGE_KEY = 'clusters-optimal-computed';
const toClusterKey = (uuid) => (uuid == null ? '' : String(uuid));
const optimalKState = loadOptimalComputed();
let optimalKInProgress = false;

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
    }, 6000);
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
        return null;
    }
    try {
        const data = JSON.parse(stored);
        const user = data.user ?? 'desconocido';
        const role = data.role ?? 'sin rol';
        if (sessionInfo) sessionInfo.textContent = `Sesion activa: ${user} (${role})`;
        return data;
    } catch (error) {
        if (sessionInfo) sessionInfo.textContent = 'No se pudo leer la informacion almacenada.';
        return null;
    }
};

const showStatus = (message) => {
    if (!clusterStatus) return;
    clusterStatus.textContent = message;
    clusterStatus.classList.remove('hidden');
};

const hideStatus = () => {
    if (!clusterStatus) return;
    clusterStatus.classList.add('hidden');
};

const showMessage = (msg) => {
    if (!clusterMessages) return;
    clusterMessages.textContent = msg;
    clusterMessages.classList.remove('hidden');
};

const hideMessage = () => {
    if (!clusterMessages) return;
    clusterMessages.classList.add('hidden');
};

function loadOptimalComputed() {
    const map = new Map();
    try {
        const raw = localStorage.getItem(OPTIMAL_STORAGE_KEY);
        if (!raw) return map;
        const parsed = JSON.parse(raw);
        // Backward compatible: array of ids or object {id:{k}}
        if (Array.isArray(parsed)) {
            parsed.forEach((id) => {
                if (id) map.set(String(id), { k: null, persisted: true });
            });
        } else if (parsed && typeof parsed === 'object') {
            Object.entries(parsed).forEach(([id, val]) => {
                if (!id) return;
                const k = val && typeof val.k !== 'undefined' ? val.k : null;
                map.set(String(id), { k, persisted: true });
            });
        }
    } catch (e) {
        // ignore
    }
    return map;
}

const persistOptimalComputed = () => {
    try {
        const data = {};
        optimalKState.forEach((value, key) => {
            if (!key) return;
            data[key] = { k: value?.k ?? null };
        });
        localStorage.setItem(OPTIMAL_STORAGE_KEY, JSON.stringify(data));
    } catch (e) {
        /* ignore quota errors */
    }
};

const syncOptimalComputedWith = (clusters = []) => {
    const validMap = new Map();
    (clusters || []).forEach((c) => {
        const id = toClusterKey(c?.uuid);
        if (id) validMap.set(id, c);
    });
    let changed = false;
    optimalKState.forEach((entry, id) => {
        const cluster = validMap.get(id);
        if (!cluster) {
            optimalKState.delete(id);
            changed = true;
            return;
        }
        if (entry && entry.k != null && cluster.k != null && Number(entry.k) !== Number(cluster.k)) {
            optimalKState.delete(id);
            changed = true;
        }
    });
    if (changed) persistOptimalComputed();
};

const shouldDisableOptimal = (uuid, currentK) => {
    const key = toClusterKey(uuid);
    const entry = optimalKState.get(key);
    if (!entry) return false;
    if (entry.k != null && currentK != null && Number(entry.k) !== Number(currentK)) return false;
    return true;
};

const markOptimalPersisted = () => {
    optimalKState.forEach((entry, key) => {
        optimalKState.set(key, { ...entry, persisted: true });
    });
    persistOptimalComputed();
};

const setBodyScrollBlocked = (blocked) => {
    const flag = Boolean(blocked);
    if (document?.body) document.body.classList.toggle('no-scroll', flag);
    const root = document?.documentElement;
    if (root) root.classList.toggle('no-scroll', flag);
};

const ensureOptimalOverlay = () => {
    let overlay = document.getElementById('optimalKOverlay');
    if (!overlay) {
        overlay = document.createElement('div');
        overlay.id = 'optimalKOverlay';
        overlay.className = 'modal-overlay hidden';
        const box = document.createElement('div');
        box.className = 'card';
        box.style.maxWidth = '420px';
        box.style.width = 'min(90vw, 420px)';
        box.style.textAlign = 'center';
        box.style.display = 'flex';
        box.style.flexDirection = 'column';
        box.style.alignItems = 'center';
        box.style.gap = '0.75rem';

        const spinner = document.createElement('span');
        spinner.className = 'spinner';
        spinner.style.width = '32px';
        spinner.style.height = '32px';

        const title = document.createElement('h3');
        title.className = 'optimal-overlay-title';
        title.textContent = 'Calculando k optima...';

        const subtitle = document.createElement('p');
        subtitle.className = 'description optimal-overlay-body';
        subtitle.textContent = 'No salir ni recargar la pagina.';

        box.append(spinner, title, subtitle);
        overlay.appendChild(box);
        document.body.appendChild(overlay);
    }
    return overlay;
};

const showOptimalOverlay = (titleText, bodyText) => {
    const overlay = ensureOptimalOverlay();
    const title = overlay.querySelector('.optimal-overlay-title');
    const body = overlay.querySelector('.optimal-overlay-body');
    if (title && titleText) title.textContent = titleText;
    if (body && bodyText) body.textContent = bodyText;
    overlay.classList.remove('hidden');
    setBodyScrollBlocked(true);
    return () => {
        overlay.classList.add('hidden');
        setBodyScrollBlocked(false);
    };
};

const markOptimalButtonDone = (btn) => {
    if (!btn) return;
    btn.disabled = true;
    btn.classList.remove('is-loading');
    btn.textContent = 'k optima calculada';
};

const loadContext = () => {
    return fetchJson('/api/admin/context').then((result) => {
        if (result.success && result.data) {
            const ctx = result.data;
            if (!ctx.canModify || !ctx.survey) {
                showStatus('Ninguna encuesta preparada. Vuelve al listado y selecciona Modificar.');
                clusterSection?.classList.add('hidden');
                return;
            }
            hideStatus();
            clusterSection?.classList.remove('hidden');
            const survey = ctx.survey;
            if (clusterSurveyTitle) clusterSurveyTitle.textContent = survey.title || 'Encuesta';
            if (clusterSurveyMeta) clusterSurveyMeta.textContent = describeSurveyMeta(survey);
            renderClusters(ctx.clusters || []);
        } else {
            showStatus('Error al cargar el contexto de la encuesta.');
        }
    }).catch(() => showStatus('Error al cargar el contexto de la encuesta.'));
};

const renderClusters = (clusters = []) => {
    if (!clusterList || !clusterEmpty) return;
    clusterList.innerHTML = '';
    hideMessage();
    syncOptimalComputedWith(clusters);
    if (!clusters.length) {
        clusterEmpty.classList.remove('hidden');
        return;
    }
    clusterEmpty.classList.add('hidden');
    clusters.forEach((cluster) => {
        const clusterUuid = cluster.uuid ? String(cluster.uuid) : '';
        const card = document.createElement('article');
        card.className = 'cluster-card';
        if (clusterUuid) {
            card.dataset.clusterUuid = clusterUuid;
        }

        const header = document.createElement('div');
        header.className = 'cluster-card-header';
        const title = document.createElement('h4');
        title.textContent = cluster.index ? `Cluster ${cluster.index}` : 'Cluster';
        const meta = document.createElement('span');
        meta.className = 'pill';
        meta.textContent = cluster.type || 'desconocido';
        header.append(title, meta);

        const body = document.createElement('div');
        body.className = 'cluster-card-body';
        const kInfo = document.createElement('p');
        kInfo.textContent = `k = ${cluster.k ?? '?'}`;
        const sil = document.createElement('p');
        sil.textContent = `Silhouette: ${Number(cluster.silhouette ?? 0).toFixed(3)}`;
        const time = document.createElement('p');
        time.className = 'cluster-time';
        const effectiveTime = Number(cluster.executionMs ?? 0);
        time.textContent = `Tiempo k actual: ${formatNumber(effectiveTime)} ms`;
        body.append(kInfo, sil, time);

        const actions = document.createElement('div');
        actions.className = 'cluster-actions';
        const btnOptimal = document.createElement('button');
        btnOptimal.type = 'button';
        btnOptimal.className = 'primary';
        btnOptimal.textContent = 'Ajustar k optimo';
        btnOptimal.addEventListener('click', () => setOptimalK(clusterUuid || cluster.uuid, btnOptimal, actions));
        if (clusterUuid && shouldDisableOptimal(clusterUuid, cluster.k)) {
            markOptimalButtonDone(btnOptimal);
        }

        const btnPca = document.createElement('button');
        btnPca.type = 'button';
        btnPca.className = 'ghost';
        btnPca.textContent = 'Ver PCA';
        btnPca.addEventListener('click', () => viewClusterPca(cluster.uuid, btnPca));

        const btnTable = document.createElement('button');
        btnTable.type = 'button';
        btnTable.className = 'ghost';
        btnTable.textContent = 'Tabla';
        btnTable.addEventListener('click', () => viewClusterTable(cluster.uuid, btnTable));

        const btnExport = document.createElement('button');
        btnExport.type = 'button';
        btnExport.className = 'ghost';
        btnExport.textContent = 'Exportar CSV';
        btnExport.addEventListener('click', () => exportClusterCsv(cluster.uuid, btnExport));

        const btnJson = document.createElement('button');
        btnJson.type = 'button';
        btnJson.className = 'ghost';
        btnJson.textContent = 'Ver JSON';
        btnJson.addEventListener('click', () => viewClusterDetails(cluster.uuid, btnJson));

        actions.append(btnOptimal, btnPca, btnTable, btnExport, btnJson);
        card.append(header, body, actions);
        clusterList.appendChild(card);
    });
};

const setLoadingState = (btn, label) => {
    if (!btn) return () => {};
    const group = btn.closest('.cluster-actions');
    const buttons = group ? Array.from(group.querySelectorAll('button')) : [btn];
    const original = btn.innerHTML;
    buttons.forEach((b) => {
        b.disabled = true;
        b.classList.add('is-loading');
    });
    if (group) group.classList.add('loading');
    btn.innerHTML = `<span class="spinner"></span> ${label}`;
    return () => {
        buttons.forEach((b) => {
            b.disabled = false;
            b.classList.remove('is-loading');
        });
        if (group) group.classList.remove('loading');
        btn.innerHTML = original;
    };
};

const viewClusterDetails = (uuid, btn) => {
    const restore = setLoadingState(btn, 'Abriendo...');
    fetchJson(`/api/admin/clusters/details?id=${encodeURIComponent(uuid)}`).then((result) => {
        if (result.success && result.data?.json) {
            openJsonModal(result.data.json);
        } else {
            showMessage('No se pudo obtener el detalle del cluster.');
        }
    }).catch(() => showMessage('No se pudo obtener el detalle del cluster.')).finally(restore);
};

const exportClusterCsv = (uuid, btn) => {
    const restore = setLoadingState(btn, 'Exportando...');
    fetchJson(`/api/admin/clusters/export?id=${encodeURIComponent(uuid)}`).then((result) => {
        if (result.success && result.data?.content) {
            const filename = result.data?.filename || `cluster_${uuid}.csv`;
            const blob = new Blob([result.data.content], { type: 'text/csv;charset=utf-8;' });
            const link = document.createElement('a');
            link.href = URL.createObjectURL(blob);
            link.download = filename;
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            URL.revokeObjectURL(link.href);
        } else {
            showMessage('No se pudo exportar el cluster.');
        }
    }).catch(() => showMessage('No se pudo exportar el cluster.')).finally(restore);
};

const setOptimalK = (uuid, buttonRef, actionsContainer) => {
    if (optimalKInProgress) {
        showToast('Ya se esta calculando el k optimo. Espera a que termine.', 'warning');
        return;
    }
    optimalKInProgress = true;
    const clusterKey = toClusterKey(uuid);
    const btn = buttonRef;
    const relatedButtons = Array.from(actionsContainer?.querySelectorAll('button') || []);
    relatedButtons.forEach((b) => {
        b.disabled = true;
        b.classList.add('is-loading');
    });
    const original = btn ? btn.textContent : null;
    const startedAt = Date.now();
    const hideOverlay = showOptimalOverlay('Calculando k optima...', 'No salir ni recargar la pagina.');
    if (btn) {
        btn.innerHTML = '<span class="spinner"></span> Calculando...';
    }
    let completedSuccessfully = false;
    let computedK = null;
    fetchJson('/api/admin/clusters/optimal', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ uuid })
    })
        .then((result) => {
            if (!result.success) {
                showMessage('No se pudo calcular el k optimo.');
                return;
            }
            completedSuccessfully = true;
            computedK = typeof result.data?.k === 'number' ? result.data.k : null;
            const elapsed = Math.max(0, Date.now() - startedAt);
            if (clusterKey) {
                optimalKState.set(clusterKey, { k: computedK, persisted: false });
            }
            markOptimalButtonDone(btn);
            return loadContext().then(() => {
                showToast(`k optimo calculado en ${formatNumber(elapsed)} ms.`, 'info');
            });
        })
        .catch(() => {
            if (!completedSuccessfully) {
                showMessage('No se pudo calcular el k optimo.');
            }
        })
        .finally(() => {
            hideOverlay();
            optimalKInProgress = false;
            relatedButtons.forEach((b) => {
                const keepDisabled = completedSuccessfully && btn && b === btn;
                b.disabled = keepDisabled;
                b.classList.remove('is-loading');
            });
            if (btn && !completedSuccessfully) {
                btn.textContent = original;
            }
        });
};
const viewClusterPca = (uuid, btn) => {
    const restore = setLoadingState(btn, 'Cargando...');
    fetchJson(`/api/admin/clusters/pca?id=${encodeURIComponent(uuid)}`).then((result) => {
        if (result.success && result.data?.imageBase64) {
            const src = `data:${result.data.mime || 'image/jpeg'};base64,${result.data.imageBase64}`;
            if (pcaImage) pcaImage.src = src;
            if (pcaModal) pcaModal.classList.remove('hidden');
            applyPcaZoom(1, true);
            if (pcaImage) {
                const w = pcaImage.naturalWidth || 0;
                const h = pcaImage.naturalHeight || 0;
                if (w && h) {
                    const viewport = document.querySelector('.pca-image-viewport');
                    if (viewport) {
                        viewport.style.maxWidth = `${Math.min(w, 1000)}px`;
                        viewport.style.maxHeight = `${Math.min(h, 800)}px`;
                    }
                }
            }
        } else {
            showMessage('No se pudo obtener la imagen PCA.');
        }
    }).catch(() => showMessage('No se pudo obtener la imagen PCA.')).finally(restore);
};

const closePcaModal = () => {
    if (pcaModal) pcaModal.classList.add('hidden');
    if (pcaImage) pcaImage.src = '';
};

if (clusterForm) {
    clusterForm.addEventListener('submit', (event) => {
        event.preventDefault();
        const algorithm = clusterAlgorithm?.value || 'kmeans';
        const strategy = clusterStrategy?.value || 'random';
        const k = Number(clusterK?.value) || 0;
        if (k <= 0) {
            showMessage('El valor de k debe ser mayor que 0.');
            return;
        }
        const prevText = clusterForm.querySelector('button[type="submit"]').textContent;
        const submitBtn = clusterForm.querySelector('button[type="submit"]');
        if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<span class="spinner"></span> Calculando...';
        }
        fetchJson('/api/admin/clusters/create', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ algorithm, strategy, k })
        }).then((result) => {
            if (result.success) {
                hideMessage();
                loadContext();
            } else {
                showMessage(result.error || 'No se pudo crear el cluster.');
            }
        }).catch(() => showMessage('No se pudo crear el cluster.')).finally(() => {
            if (submitBtn) {
                submitBtn.disabled = false;
                submitBtn.textContent = prevText;
            }
        });
    });
}

const manualSave = () => {
    return fetchJson('/api/save', { method: 'POST' })
        .then((result) => {
            if (result.success) {
                showToast(result.data?.message || 'Datos guardados', 'success');
                return result;
            }
            showToast('No se pudo guardar: ' + (result.error || 'desconocido'), 'error');
            throw new Error('save failed');
        })
        .catch((err) => {
            showToast('No se pudo guardar', 'error');
            throw err;
        });
};

if (clustersSaveButton) {
    clustersSaveButton.addEventListener('click', () => {
        const prev = clustersSaveButton.textContent;
        clustersSaveButton.disabled = true;
        clustersSaveButton.innerHTML = '<span class="spinner"></span> Guardando...';
        fetchJson('/api/save', { method: 'POST' })
            .then((result) => {
                if (result.success) {
                    showToast(result.data?.message || 'Datos guardados', 'success');
                    markOptimalPersisted();
                } else {
                    showToast('No se pudo guardar: ' + (result.error || 'desconocido'), 'error');
                }
            })
            .catch(() => showToast('No se pudo guardar', 'error'))
            .finally(() => {
                clustersSaveButton.disabled = false;
                clustersSaveButton.textContent = prev;
            });
    });
}

const shutdownServer = () => {
    fetchJson('/api/exit', { method: 'POST' }).then(() => {
        window.location.href = '/ui/login';
    });
};

const confirmAndShutdown = () => {
    const btn = clustersExitButton;
    const restore = setLoadingState(btn, 'Cerrando...');
    const proceedExit = () => shutdownServer();
    const askSave = window.confirm('¿Quieres guardar antes de cerrar el servidor?');
    if (!askSave) {
        restore();
        const confirmExit = window.confirm('Cerrar sin guardar? Se perderan los cambios no guardados.');
        if (confirmExit) {
            const restoreExit = setLoadingState(btn, 'Cerrando...');
            proceedExit().finally(restoreExit);
        }
        return;
    }
    const restoreSave = setLoadingState(btn, 'Guardando y cerrando...');
    manualSave()
        .then(() => proceedExit())
        .catch(() => {
            restoreSave();
            const confirmExit = window.confirm('No se pudo guardar. ¿Cerrar igualmente?');
            if (confirmExit) {
                const restoreExit = setLoadingState(btn, 'Cerrando...');
                proceedExit().finally(restoreExit);
            }
        });
};

if (clustersExitButton) {
    clustersExitButton.addEventListener('click', confirmAndShutdown);
}

if (pcaClose) {
    pcaClose.addEventListener('click', closePcaModal);
}

if (pcaModal) {
    pcaModal.addEventListener('click', (event) => {
        if (event.target === pcaModal) {
            closePcaModal();
        }
    });
}

const applyPcaZoom = (scale, resetOrigin = false) => {
    pcaCurrentScale = Math.min(PCA_MAX_ZOOM, Math.max(PCA_MIN_ZOOM, scale));
    if (!pcaImage) return;
    if (resetOrigin) {
        pcaImage.style.transformOrigin = 'center center';
        pcaOffsetX = 0;
        pcaOffsetY = 0;
    }
    pcaImage.classList.toggle('pca-zoomed', pcaCurrentScale > 1);
    updatePcaTransform();
    updatePcaCursor();
};

const viewClusterTable = (uuid, btn) => {
    const restore = setLoadingState(btn, 'Cargando...');
    fetchJson(`/api/admin/clusters/details?id=${encodeURIComponent(uuid)}`).then((result) => {
        if (result.success && result.data?.json) {
            openTableModal(result.data.json);
        } else {
            showMessage('No se pudo obtener la tabla del cluster.');
        }
    }).catch(() => showMessage('No se pudo obtener la tabla del cluster.')).finally(restore);
};

if (pcaImage) {
    pcaImage.addEventListener('dblclick', (event) => {
        if (!pcaImage) return;
        const rect = pcaImage.getBoundingClientRect();
        const xPercent = ((event.clientX - rect.left) / rect.width) * 100;
        const yPercent = ((event.clientY - rect.top) / rect.height) * 100;
        if (pcaCurrentScale > 1) {
            applyPcaZoom(1, true);
        } else {
            pcaImage.style.transformOrigin = `${xPercent}% ${yPercent}%`;
            applyPcaZoom(3.5, false);
        }
    });

    pcaImage.addEventListener('wheel', (event) => {
        event.preventDefault();
        const direction = event.deltaY > 0 ? -PCA_ZOOM_STEP : PCA_ZOOM_STEP;
        applyPcaZoom(pcaCurrentScale + direction);
    }, { passive: false });

    pcaImage.addEventListener('mousedown', (event) => {
        if (pcaCurrentScale <= 1) return;
        isPanning = true;
        panStartX = event.clientX;
        panStartY = event.clientY;
        panBaseOffsetX = pcaOffsetX;
        panBaseOffsetY = pcaOffsetY;
        pcaImage.style.cursor = 'grabbing';
        event.preventDefault();
    });

    window.addEventListener('mouseup', () => {
        if (isPanning) {
            isPanning = false;
            updatePcaCursor();
        }
    });

    window.addEventListener('mouseleave', () => {
        if (isPanning) {
            isPanning = false;
            updatePcaCursor();
        }
    });

    window.addEventListener('mousemove', (event) => {
        if (!isPanning || pcaCurrentScale <= 1) return;
        const dx = event.clientX - panStartX;
        const dy = event.clientY - panStartY;
        pcaOffsetX = panBaseOffsetX + dx;
        pcaOffsetY = panBaseOffsetY + dy;
        clampPcaOffsets();
        updatePcaTransform();
    });
}

const updatePcaCursor = () => {
    if (!pcaImage) return;
    if (pcaCurrentScale > 1) {
        pcaImage.style.cursor = isPanning ? 'grabbing' : 'grab';
    } else {
        pcaImage.style.cursor = 'zoom-in';
    }
};

const clampPcaOffsets = () => {
    if (!pcaImage) return;
    const viewport = document.querySelector('.pca-image-viewport');
    if (!viewport) return;
    const viewportRect = viewport.getBoundingClientRect();
    const imgNaturalW = pcaImage.naturalWidth || pcaImage.clientWidth;
    const imgNaturalH = pcaImage.naturalHeight || pcaImage.clientHeight;
    const scaledW = imgNaturalW * pcaCurrentScale;
    const scaledH = imgNaturalH * pcaCurrentScale;
    const excessX = Math.max(0, (scaledW - viewportRect.width) / 2);
    const excessY = Math.max(0, (scaledH - viewportRect.height) / 2);
    pcaOffsetX = Math.min(excessX, Math.max(-excessX, pcaOffsetX));
    pcaOffsetY = Math.min(excessY, Math.max(-excessY, pcaOffsetY));
};

const updatePcaTransform = () => {
    if (!pcaImage) return;
    clampPcaOffsets();
    pcaImage.style.transform = `translate(${pcaOffsetX}px, ${pcaOffsetY}px) scale(${pcaCurrentScale})`;
};

const prettifyJson = (raw) => {
    if (!raw) return '';
    try {
        const parsed = typeof raw === 'string' ? JSON.parse(raw) : raw;
        return JSON.stringify(parsed, null, 2);
    } catch (e) {
        return String(raw);
    }
};

const openJsonModal = (rawJson) => {
    if (!jsonModal || !jsonContent) return;
    jsonContent.textContent = prettifyJson(rawJson);
    jsonModal.classList.remove('hidden');
};

const closeJsonModal = () => {
    if (!jsonModal) return;
    jsonModal.classList.add('hidden');
};

if (jsonClose) {
    jsonClose.addEventListener('click', closeJsonModal);
}

if (jsonModal) {
    jsonModal.addEventListener('click', (event) => {
        if (event.target === jsonModal) {
            closeJsonModal();
        }
    });
}

const parseClusterTableData = (rawJson) => {
    try {
        const parsed = typeof rawJson === 'string' ? JSON.parse(rawJson) : rawJson;
        return {
            meta: {
                type: parsed?.type,
                strat: parsed?.stratType,
                k: parsed?.k,
                silhouette: parsed?.silhouetteScore,
                execution: parsed?.executionTime,
                centroidLabels: parsed?.centroidLabels
            },
            prototypes: Array.isArray(parsed?.prototypes) ? parsed.prototypes : []
        };
    } catch (e) {
        return { meta: {}, prototypes: [] };
    }
};

const formatResponderList = (responders = []) => {
    if (!Array.isArray(responders) || responders.length === 0) return 'Sin respuestas';
    const names = responders
        .map((r) => (r && typeof r.username === 'string' ? r.username : ''))
        .filter(Boolean);
    if (!names.length) return 'Sin respuestas';
    const preview = names.slice(0, 6).join(', ');
    const extra = names.length > 6 ? ` (+${names.length - 6})` : '';
    return preview + extra;
};

const summarizeCentroid = (centroid = []) => {
    if (!Array.isArray(centroid) || centroid.length === 0) return 'Sin datos';
    const summary = [];
    centroid.forEach((c, idx) => {
        if (!c) return;
        if (typeof c === 'string') {
            summary.push(`"${c}"`);
            return;
        }
        if (typeof c === 'number') {
            summary.push(formatNumber(c));
            return;
        }
        if (typeof c === 'boolean') {
            summary.push(c ? 'Si' : 'No');
            return;
        }
        if (typeof c === 'object') {
            const type = (c.type || '').toString().toLowerCase();
            if (type.includes('numeric')) {
                const val = c.value != null ? formatNumber(c.value) : 'N/D';
                summary.push(val);
                return;
            }
            if (type.includes('text')) {
                const text = c.text ?? c.normalized ?? '';
                summary.push(text ? `"${text}"` : '');
                return;
            }
            if ('value' in c) {
                summary.push(formatNumber(c.value));
                return;
            }
            summary.push(JSON.stringify(c));
            return;
        }
        summary.push(String(c));
    });
    return summary.length ? summary.join(' | ') : prettifyJson(centroid);
};

const formatNumber = (value) => {
    const num = Number(value);
    if (Number.isNaN(num)) return value;
    return Number(num.toFixed(3));
};

const inferQuestionLabels = (prototypes = []) => {
    if (!Array.isArray(prototypes) || prototypes.length === 0) return null;
    const centroid = prototypes[0]?.centroid;
    if (!Array.isArray(centroid) || centroid.length === 0) return null;
    const labels = centroid.map((c, idx) => {
        const prefix = `Q${idx + 1}`;
        if (!c) return prefix;
        const type = (c.type || '').toString().toLowerCase();
        if (type.includes('numeric')) return `${prefix} (numérica)`;
        if (type.includes('text')) return `${prefix} (texto)`;
        if (type.includes('string')) return `${prefix} (texto)`;
        return `${prefix}`;
    });
    return labels.join(', ');
};

const openTableModal = (rawJson) => {
    if (!tableModal || !tableBody) return;
    const { meta, prototypes } = parseClusterTableData(rawJson);
    if (tableMeta) {
        const typeLabel = meta?.type ? `Tipo: ${meta.type}` : 'Tipo: N/D';
        const stratLabel = meta?.strat ? `Estrategia: ${JSON.stringify(meta.strat)}` : 'Estrategia: N/D';
        const kLabel = meta?.k != null ? `k = ${meta.k}` : 'k: N/D';
        const silLabel = meta?.silhouette != null ? `Silhouette: ${formatNumber(meta.silhouette)}` : 'Silhouette: N/D';
        const timeLabel = meta?.execution != null ? `Tiempo: ${formatNumber(meta.execution)} ms` : 'Tiempo: N/D';
        const labelsFromMeta = Array.isArray(meta?.centroidLabels) && meta.centroidLabels.length
            ? meta.centroidLabels.map((lbl, i) => lbl || `Q${i + 1}`).join(', ')
            : null;
        const labelsFromData = labelsFromMeta || inferQuestionLabels(prototypes);
        const questionLabels = labelsFromData ? `Preguntas: ${labelsFromData}` : 'Preguntas: N/D';
        tableMeta.innerHTML = `${typeLabel} · ${stratLabel} · ${kLabel} · ${silLabel} · ${timeLabel}<br>${questionLabels}`;
    }
    tableBody.innerHTML = '';
    if (!prototypes.length) {
        const row = document.createElement('tr');
        const cell = document.createElement('td');
        cell.colSpan = 3;
        cell.textContent = 'No hay datos de prototipos para este cluster.';
        row.appendChild(cell);
        tableBody.appendChild(row);
    } else {
        prototypes.forEach((proto, index) => {
            const row = document.createElement('tr');
            const colProto = document.createElement('td');
            colProto.textContent = `#${index + 1}`;
            const colResp = document.createElement('td');
            colResp.textContent = formatResponderList(proto.responders);
            const colCentro = document.createElement('td');
            colCentro.textContent = summarizeCentroid(proto.centroid);
            row.append(colProto, colResp, colCentro);
            tableBody.appendChild(row);
        });
    }
    tableModal.classList.remove('hidden');
};

const closeTableModal = () => {
    if (!tableModal) return;
    tableModal.classList.add('hidden');
};

if (tableClose) {
    tableClose.addEventListener('click', closeTableModal);
}

if (tableModal) {
    tableModal.addEventListener('click', (event) => {
        if (event.target === tableModal) {
            closeTableModal();
        }
    });
}

loadSessionInfo();
loadContext();
