package cl.duoc.gamer.eventos.dto;

import static cl.duoc.gamer.eventos.dto.Validacion.camposConError;
import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.DestinoCompartido;
import org.junit.jupiter.api.Test;

class CompartirRequestTest {

    @Test
    void elDestinoEsObligatorioYElMensajeTieneUnMaximo() {
        assertThat(camposConError(new CompartirRequest(DestinoCompartido.X, null))).isEmpty();
        assertThat(camposConError(new CompartirRequest(null, "a".repeat(281)))).containsExactly("destino", "mensaje");
    }
}
