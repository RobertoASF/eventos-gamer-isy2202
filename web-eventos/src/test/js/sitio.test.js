// Pruebas de sitio.js. Ejecutar desde web-eventos: node --test --experimental-test-coverage src/test/js/sitio.test.js
'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const ruta = require.resolve('../../main/resources/static/js/sitio.js');

function elemento(datos = {}) {
    const acciones = {};
    const clases = new Set();
    return {
        dataset: datos, textContent: '', clases,
        classList: { add: (clase) => clases.add(clase), remove: (clase) => clases.delete(clase) },
        addEventListener: (tipo, accion) => { acciones[tipo] = accion; },
        disparar: (tipo, evento) => acciones[tipo](evento)
    };
}

function cargar(conDialogo) {
    const pagina = {
        avance: elemento(), ventana: elemento(), aceptar: elemento(), cancelar: elemento(), texto: elemento(),
        formulario: elemento({ confirmar: '¿Eliminar Copa?' }), dialogo: elemento({ estado: 'cerrado' }),
        abierto: false, enviados: 0, detenidos: 0
    };
    pagina.formulario.submit = () => { pagina.enviados += 1; };
    pagina.dialogo.showModal = () => { pagina.abierto = true; };
    pagina.dialogo.close = () => { pagina.abierto = false; };
    pagina.dialogo.getAnimations = () => [{ finished: Promise.resolve() }];
    pagina.dialogo.querySelector = (selector) => selector === '[data-aceptar]' ? pagina.aceptar : pagina.cancelar;
    pagina.evento = { preventDefault: () => { pagina.detenidos += 1; } };
    const ids = { confirmacion: pagina.dialogo, 'confirmacion-texto': pagina.texto };
    globalThis.window = pagina.ventana;
    globalThis.document = {
        createElement: () => pagina.avance,
        body: { appendChild: () => {} },
        getElementById: (id) => conDialogo ? ids[id] : null,
        querySelectorAll: () => [pagina.formulario]
    };
    delete require.cache[ruta];
    require(ruta);
    return pagina;
}

test('la linea de avance aparece al navegar y se quita al volver', () => {
    const pagina = cargar(false);
    pagina.ventana.disparar('beforeunload');
    assert.ok(pagina.avance.clases.has('avance--activo'));
    pagina.ventana.disparar('pageshow');
    assert.equal(pagina.avance.clases.size, 0);
});

test('eliminar pide confirmar antes de enviar el formulario', () => {
    const pagina = cargar(true);
    pagina.formulario.disparar('submit', pagina.evento);
    assert.equal(pagina.detenidos, 1);
    assert.equal(pagina.enviados, 0);
    assert.equal(pagina.abierto, true);
    assert.equal(pagina.texto.textContent, '¿Eliminar Copa?');
    pagina.aceptar.disparar('click');
    assert.equal(pagina.enviados, 1);
});

test('cancelar cierra el dialogo solo cuando termina su salida', async () => {
    const pagina = cargar(true);
    for (const cancelar of [() => pagina.cancelar.disparar('click'), () => pagina.dialogo.disparar('cancel', pagina.evento)]) {
        pagina.formulario.disparar('submit', pagina.evento);
        cancelar();
        assert.equal(pagina.dialogo.dataset.estado, 'cerrando');
        assert.equal(pagina.abierto, true);
        await new Promise(setImmediate);
        assert.equal(pagina.abierto, false);
        assert.equal(pagina.dialogo.dataset.estado, 'cerrado');
    }
    assert.equal(pagina.enviados, 0);
});
