package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class PaginaResponseTest {

    @Test
    void copiaLosDatosDeLaPaginacion() {
        PaginaResponse<String> pagina = PaginaResponse.de(new PageImpl<>(List.of(1, 2), PageRequest.of(1, 2), 5), List.of("a", "b"));
        assertThat(pagina).isEqualTo(new PaginaResponse<>(List.of("a", "b"), 1, 2, 5, 3));
    }
}
