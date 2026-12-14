package cl.duoc.gamer.eventos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Compartido;
import cl.duoc.gamer.eventos.model.DestinoCompartido;
import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class CompartidoRepositoryTest extends PruebaApi {

    @Autowired
    private CompartidoRepository repositorio;

    @Test
    void cuentaPorDestinoYReconoceLoYaCompartido() {
        Evento evento = guardarEvento("Copa Ñuble");
        guardar(Datos.compartido(evento, Datos.VALE, DestinoCompartido.X, Datos.AHORA));
        guardar(Datos.compartido(evento, Datos.MATI, DestinoCompartido.X, Datos.AHORA));
        assertThat(repositorio.contarPorDestino(evento.getId())).singleElement()
                .satisfies(fila -> assertThat(fila).containsExactly(DestinoCompartido.X, 2L));
        assertThat(repositorio.existsByEventoIdAndUsuarioIdAndDestino(evento.getId(), 2L, DestinoCompartido.X)).isTrue();
        assertThat(repositorio.existsByEventoIdAndUsuarioIdAndDestino(evento.getId(), 2L, DestinoCompartido.SITIO)).isFalse();
        assertThat(repositorio.findByEventoIdAndUsuarioIdAndDestino(evento.getId(), 3L, DestinoCompartido.X)).isPresent();
    }

    @Test
    void laComunidadSeLeeEnUnaSolaConsultaConSuEvento() {
        Evento evento = guardarEvento("Copa Ñuble");
        guardar(Datos.compartido(evento, Datos.VALE, DestinoCompartido.SITIO, Datos.AHORA));
        guardar(Datos.compartido(evento, Datos.MATI, DestinoCompartido.SITIO, Datos.AHORA.plusHours(1)));
        em.clear();
        var pagina = repositorio.findByDestinoOrderByFechaCreacionDesc(DestinoCompartido.SITIO, PageRequest.of(0, 1));
        assertThat(pagina).extracting(Compartido::getUsuario).containsExactly("mati");
        assertThat(Hibernate.isInitialized(pagina.get(0).getEvento())).isTrue();
    }
}
