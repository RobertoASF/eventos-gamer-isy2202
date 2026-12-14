package cl.duoc.gamer.eventos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import java.time.LocalDateTime;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class EventoRepositoryTest extends PruebaApi {

    @Autowired
    private EventoRepository repositorio;

    @Test
    void traeElVideojuegoYLaCategoriaJuntoConElEvento() {
        Long id = guardarEvento("Copa Ñuble").getId();
        em.clear();
        Evento detalle = repositorio.findDetalleById(id).orElseThrow();
        assertThat(Hibernate.isInitialized(detalle.getVideojuego())).isTrue();
        assertThat(Hibernate.isInitialized(detalle.getFotos())).isTrue();
        assertThat(repositorio.findByFechaInicioAfter(LocalDateTime.now(), PageRequest.of(0, 5))).hasSize(1);
        assertThat(repositorio.findByFechaInicioAfter(LocalDateTime.now().plusYears(1), PageRequest.of(0, 5))).isEmpty();
    }

    @Test
    void losPaisesYCiudadesNoSeRepiten() {
        guardarEvento("Uno");
        guardarEvento("Dos");
        assertThat(repositorio.listarPaises()).containsExactly("Chile");
        assertThat(repositorio.listarCiudades()).containsExactly("Concepción");
    }
}
