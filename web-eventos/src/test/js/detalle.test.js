// Pruebas de detalle.js con el ejecutor incluido en Node, sin dependencias externas.
// Ejecutar desde web-eventos: node --test --experimental-test-coverage src/test/js/detalle.test.js
'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const ruta = require.resolve('../../main/resources/static/js/detalle.js');

// Elemento minimo de la pagina: guarda sus datos y permite disparar sus eventos
function elemento(datos = {}) {
    const acciones = {};
    return {
        dataset: datos, hidden: true, textContent: '',
        addEventListener: (tipo, accion) => { acciones[tipo] = accion; },
        disparar: (tipo, evento) => acciones[tipo](evento),
        escucha: (tipo) => tipo in acciones
    };
}

function cargar({ selectores = {}, ids = {}, portapapeles } = {}) {
    globalThis.document = {
        querySelector: (selector) => selectores[selector] ?? null,
        getElementById: (id) => ids[id] ?? null
    };
    Object.defineProperty(globalThis, 'navigator', { value: { clipboard: portapapeles }, configurable: true });
    delete require.cache[ruta];
    require(ruta);
}

function formulario(archivo) {
    const subida = elemento({ limiteFoto: '5', limiteVideo: '7' });
    subida.querySelector = () => ({ files: archivo ? [archivo] : [] });
    const error = elemento();
    cargar({ selectores: { '[data-limite-foto]': subida }, ids: { 'error-archivo': error } });
    let detenido = false;
    subida.disparar('submit', { preventDefault: () => { detenido = true; } });
    return { detenido, error };
}

test('la pagina carga aunque no tenga formularios', () => {
    assert.doesNotThrow(() => cargar());
});

test('deja subir archivos dentro del limite de su tipo', () => {
    assert.equal(formulario({ type: 'image/png', size: 5 }).detenido, false);
    assert.equal(formulario({ type: 'video/webm', size: 7 }).detenido, false);
    assert.equal(formulario(null).detenido, false);
});

test('detiene una foto o un video que supera su limite y explica el motivo', () => {
    const foto = formulario({ type: 'image/png', size: 6 });
    assert.equal(foto.detenido, true);
    assert.equal(foto.error.hidden, false);
    assert.match(foto.error.textContent, /5 MB/);
    const video = formulario({ type: 'video/webm', size: 8 });
    assert.equal(video.detenido, true);
    assert.match(video.error.textContent, /7 MB/);
});

test('registra el compartido con el token CSRF y tolera una falla de red', async () => {
    const enlace = elemento({ registro: '/eventos/detalle/1/compartir/X' });
    const redes = elemento({ csrfCabecera: 'X-CSRF-TOKEN', csrf: 'abc' });
    redes.querySelectorAll = () => [enlace];
    const llamadas = [];
    globalThis.fetch = (url, opciones) => { llamadas.push({ url, opciones }); return Promise.reject(new Error('red')); };
    cargar({ ids: { redes } });
    enlace.disparar('click');
    await new Promise(setImmediate);
    assert.equal(llamadas[0].url, '/eventos/detalle/1/compartir/X');
    assert.equal(llamadas[0].opciones.method, 'POST');
    assert.equal(llamadas[0].opciones.credentials, 'same-origin');
    assert.deepEqual(llamadas[0].opciones.headers, { 'X-CSRF-TOKEN': 'abc' });
});

test('copia el enlace del evento o avisa que no se pudo', async () => {
    for (const [copiar, esperado] of [[() => Promise.resolve(), /copiado/], [() => Promise.reject(new Error('x')), /No se pudo/]]) {
        const boton = elemento({ copiar: 'https://sitio.cl/eventos/detalle/1' });
        const estado = elemento();
        let copiado;
        cargar({
            selectores: { '[data-copiar]': boton }, ids: { 'estado-copiar': estado },
            portapapeles: { writeText: (texto) => { copiado = texto; return copiar(); } }
        });
        assert.equal(boton.hidden, false);
        boton.disparar('click');
        await new Promise(setImmediate);
        assert.equal(copiado, 'https://sitio.cl/eventos/detalle/1');
        assert.match(estado.textContent, esperado);
    }
});

test('el boton de copiar sigue oculto si el navegador no lo permite', () => {
    const boton = elemento({ copiar: 'x' });
    cargar({ selectores: { '[data-copiar]': boton } });
    assert.equal(boton.hidden, true);
    assert.equal(boton.escucha('click'), false);
});
