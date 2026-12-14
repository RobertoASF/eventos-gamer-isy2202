package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;

class EventoTest extends PruebaApi {

    @Test
    void laModalidadSeGuardaComoTexto() {
        guardarEvento("Copa Ñuble");
        assertThat(em.createNativeQuery("select modalidad from eventos").getSingleResult()).isEqualTo("PRESENCIAL");
    }

    @Test
    void lasFotosSeLeenSegunSuOrden() {
        Evento evento = guardarEvento("Copa Ñuble");
        guardar(Datos.foto(evento, "/img/2.svg", 2));
        guardar(Datos.foto(evento, "/img/1.svg", 1));
        em.clear();
        assertThat(em.find(Evento.class, evento.getId()).getFotos()).extracting(FotoEvento::getUrl)
                .containsExactly("/img/1.svg", "/img/2.svg");
    }
}
