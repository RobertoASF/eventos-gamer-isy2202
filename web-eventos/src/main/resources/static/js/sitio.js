// Comun a todas las paginas: linea de avance al navegar y confirmacion antes de eliminar
(function () {
    'use strict';

    var avance = document.createElement('div');
    avance.className = 'avance';
    document.body.appendChild(avance);
    window.addEventListener('beforeunload', function () {
        avance.classList.add('avance--activo');
    });
    // Al volver con el boton Atras la pagina puede venir de la memoria del navegador
    window.addEventListener('pageshow', function () {
        avance.classList.remove('avance--activo');
    });

    var dialogo = document.getElementById('confirmacion');
    if (!dialogo || !dialogo.showModal) {
        return;
    }
    var pendiente = null;

    function cerrar() {
        dialogo.dataset.estado = 'cerrando';
        function terminar() {
            dialogo.dataset.estado = 'cerrado';
            dialogo.close();
        }
        // Si el navegador cancela la animacion el dialogo igual se cierra
        Promise.all(dialogo.getAnimations().map(function (animacion) {
            return animacion.finished;
        })).then(terminar, terminar);
    }

    document.querySelectorAll('form[data-confirmar]').forEach(function (formulario) {
        formulario.addEventListener('submit', function (evento) {
            evento.preventDefault();
            pendiente = formulario;
            document.getElementById('confirmacion-texto').textContent = formulario.dataset.confirmar;
            dialogo.showModal();
            dialogo.dataset.estado = 'abierto';
        });
    });
    dialogo.querySelector('[data-aceptar]').addEventListener('click', function () {
        // submit() no vuelve a disparar el evento, asi que no se pide confirmar dos veces
        pendiente.submit();
    });
    dialogo.querySelector('[data-cancelar]').addEventListener('click', cerrar);
    dialogo.addEventListener('cancel', function (evento) {
        evento.preventDefault();
        cerrar();
    });
})();
