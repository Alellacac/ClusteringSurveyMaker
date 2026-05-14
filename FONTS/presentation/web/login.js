const loginForm = document.getElementById('loginForm');
const exitLoginButton = document.getElementById('exitLogin');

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

loginForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const usernameValue = document.getElementById('username').value?.trim() || '';
    if (usernameValue.length > 25) {
        showToast('El usuario no puede superar los 25 caracteres.', 'error');
        return;
    }
    const isValidName = /^[\p{L}0-9 ]+$/u.test(usernameValue);
    if (!isValidName) {
        showToast('El usuario solo puede contener letras, numeros y espacios.', 'error');
        return;
    }
    const payload = {
        username: usernameValue,
        mode: document.querySelector('input[name="mode"]:checked').value
    };
    fetchJson('/api/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    }).then((result) => {
        if (result.success && result.data) {
            sessionStorage.setItem('session-info', JSON.stringify(result.data));
            window.location.href = '/ui/surveys';
        } else {
            showToast('Error al iniciar sesion: ' + (result.error || 'desconocido'), 'error');
        }
    }).catch(() => {
        showToast('Error de conexion con el servidor', 'error');
    });
});

if (exitLoginButton) {
    exitLoginButton.addEventListener('click', () => {
        requestExit();
    });
}
