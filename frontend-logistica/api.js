// Código compartido por todas las páginas: URL del servidor, sesión y peticiones.
const SERVIDOR = 'https://api-bodega-dax6.onrender.com';
const CLAVE_SESION = 'bodega-token';

// Render apaga el servidor gratis tras 15 min sin uso. Al abrir cualquier página lo despertamos,
// así arranca mientras la persona escribe y no cuando le da a Guardar.
fetch(`${SERVIDOR}/salud`).catch(() => {});

function leerToken() {
    try { return localStorage.getItem(CLAVE_SESION); } catch { return null; }
}

function guardarToken(token) {
    localStorage.setItem(CLAVE_SESION, token);
}

function cerrarSesion() {
    try { localStorage.removeItem(CLAVE_SESION); } catch { /* sin almacenamiento no hay nada que borrar */ }
    window.location.href = 'login.html';
}

// Las páginas privadas llaman a esto al cargar
function exigirSesion() {
    if (!leerToken()) window.location.replace('login.html');
}

// Hace una petición a /api y devuelve el JSON. Si algo falla lanza un Error con un mensaje para mostrar.
async function pedir(ruta, metodo = 'GET', datos = null) {
    const opciones = { method: metodo, headers: {} };
    const token = leerToken();
    if (token) opciones.headers['Authorization'] = `Bearer ${token}`;
    if (datos) {
        opciones.headers['Content-Type'] = 'application/json';
        opciones.body = JSON.stringify(datos);
    }

    let respuesta;
    try {
        respuesta = await fetch(`${SERVIDOR}/api${ruta}`, opciones);
    } catch {
        throw new Error('No se pudo conectar con el servidor. Revisa tu internet e intenta de nuevo.');
    }

    if (respuesta.status === 401) {
        if (ruta === '/login') throw new Error('Usuario o contraseña incorrectos');
        cerrarSesion();
        throw new Error('Tu sesión venció. Vuelve a ingresar.');
    }
    if (!respuesta.ok) {
        throw new Error('El servidor no aceptó los datos. Revísalos e intenta de nuevo.');
    }
    return respuesta.json();
}

// Deshabilita el botón mientras se ejecuta la acción (evita registros dobles por doble clic)
// y avisa si el servidor se está demorando porque estaba dormido.
async function conBotonOcupado(boton, accion) {
    const textoOriginal = boton.innerText;
    boton.disabled = true;
    boton.innerText = 'Un momento...';
    const aviso = setTimeout(() => { boton.innerText = 'Encendiendo el servidor (hasta 1 min)...'; }, 4000);
    try {
        return await accion();
    } finally {
        clearTimeout(aviso);
        boton.disabled = false;
        boton.innerText = textoOriginal;
    }
}
