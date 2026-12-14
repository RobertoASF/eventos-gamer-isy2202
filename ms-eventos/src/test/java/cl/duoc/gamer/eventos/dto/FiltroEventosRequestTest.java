package cl.duoc.gamer.eventos.dto;

import static cl.duoc.gamer.eventos.dto.Validacion.camposConError;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FiltroEventosRequestTest {

    @Test
    void losFiltrosSonOpcionalesPeroTienenLimites() {
        assertThat(camposConError(new FiltroEventosRequest(null, null, null, null, null, null, null, null))).isEmpty();
        assertThat(camposConError(new FiltroEventosRequest("a".repeat(81), 0L, -1L, "a".repeat(61), "a".repeat(61),
                null, null, null))).containsExactly("categoriaId", "ciudad", "nombre", "pais", "videojuegoId");
    }
}
