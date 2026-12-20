package cl.duoc.gamer.eventos.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.Modalidad;
import cl.duoc.gamer.eventos.soporte.Datos;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventoDetalleResponseTest {

    @Test
    void reuneLosDatosDelEventoYSusFotos() {
        Evento evento = Datos.eventoConId(1L, "Copa Ñuble");
        evento.setModalidad(Modalidad.ONLINE);
        evento.setEnlaceAcceso("https://discord.gg/copa");
        evento.getFotos().add(Datos.foto(evento, "/img/1.svg", 1));
        EventoDetalleResponse detalle = EventoDetalleResponse.desde(evento, List.of("HyperByte"), true);
        assertThat(detalle.videojuego()).isEqualTo("Valorant");
        assertThat(detalle.generoVideojuego()).isEqualTo("Shooter");
        assertThat(detalle.enlaceAcceso()).isEqualTo("https://discord.gg/copa");
        assertThat(detalle.fotos()).containsExactly(new FotoResponse("/img/1.svg", "Foto 1"));
        assertThat(detalle.valorEntrada()).isEqualTo(5000);
        assertThat(detalle.cupos()).isEqualTo(64);
        assertThat(detalle.marcas()).containsExactly("HyperByte");
        assertThat(detalle.editable()).isTrue();
    }
}
