package cl.duoc.gamer.eventos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.model.Comentario;
import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ComentarioRepositoryTest extends PruebaApi {

    @Autowired
    private ComentarioRepository repositorio;

    @Test
    void listaSoloLosDelEventoDelMasNuevoAlMasAntiguo() {
        Evento evento = guardarEvento("Copa Ñuble");
        Evento otro = guardarEvento("Otro");
        Comentario antiguo = guardar(Datos.comentario(evento, Datos.VALE, 3, Datos.AHORA));
        Comentario nuevo = guardar(Datos.comentario(evento, Datos.MATI, 5, Datos.AHORA.plusDays(1)));
        guardar(Datos.comentario(otro, Datos.VALE, 1, Datos.AHORA));

        assertThat(repositorio.findByEventoIdOrderByFechaCreacionDesc(evento.getId())).containsExactly(nuevo, antiguo);
        assertThat(repositorio.findByEventoIdAndUsuarioId(evento.getId(), Datos.VALE.id())).contains(antiguo);
        assertThat(repositorio.findByIdAndEventoId(antiguo.getId(), otro.getId())).isEmpty();
    }
}
