package cl.duoc.gamer.web.modelo;

import static cl.duoc.gamer.web.modelo.ValidacionFormularios.camposConError;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CompartirFormTest {

    @Test
    void elMensajeEsOpcionalYTieneUnLargoMaximo() {
        CompartirForm formulario = new CompartirForm();
        assertThat(camposConError(formulario)).isEmpty();
        formulario.setMensaje("ñ".repeat(280));
        assertThat(camposConError(formulario)).isEmpty();
        formulario.setMensaje("ñ".repeat(281));
        assertThat(camposConError(formulario)).containsExactly("mensaje");
    }
}
