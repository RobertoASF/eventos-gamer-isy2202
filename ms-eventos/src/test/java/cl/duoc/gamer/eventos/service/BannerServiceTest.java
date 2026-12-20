package cl.duoc.gamer.eventos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cl.duoc.gamer.eventos.dto.BannerResponse;
import cl.duoc.gamer.eventos.model.Seccion;
import cl.duoc.gamer.eventos.repository.BannerRepository;
import cl.duoc.gamer.eventos.soporte.Datos;
import java.util.List;
import org.junit.jupiter.api.Test;

class BannerServiceTest {

    @Test
    void mantieneElOrdenDelRepositorio() {
        BannerRepository repositorio = mock(BannerRepository.class);
        when(repositorio.listarActivos(Seccion.INICIO))
                .thenReturn(List.of(Datos.banner("Uno", 1, true), Datos.banner("Dos", 2, true)));
        assertThat(new BannerService(repositorio).activos(Seccion.INICIO)).extracting(BannerResponse::marca).containsExactly("Uno", "Dos");
    }
}
