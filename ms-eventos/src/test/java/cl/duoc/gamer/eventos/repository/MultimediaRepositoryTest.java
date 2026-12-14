package cl.duoc.gamer.eventos.repository;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.dto.MultimediaInfo;
import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class MultimediaRepositoryTest extends PruebaApi {

    @Autowired
    private MultimediaRepository repositorio;

    @Test
    void listaCuentaLeeYEliminaArchivos() {
        Evento evento = guardarEvento("Copa Ñuble");
        Long primero = guardar(Datos.multimedia(evento, Datos.VALE, new byte[] {1, 2, 3})).getId();
        Long segundo = guardar(Datos.multimedia(evento, Datos.VALE, new byte[] {4})).getId();

        assertThat(repositorio.listarPorEvento(evento.getId())).extracting(MultimediaInfo::id).containsExactly(segundo, primero);
        assertThat(repositorio.countByEventoIdAndUsuarioId(evento.getId(), Datos.VALE.id())).isEqualTo(2);
        assertThat(repositorio.buscarContenido(evento.getId(), primero)).get()
                .satisfies(archivo -> assertThat(archivo.contenido()).containsExactly(1, 2, 3));
        assertThat(repositorio.buscarInfo(evento.getId() + 1, primero)).isEmpty();

        repositorio.eliminar(primero);
        assertThat(repositorio.buscarInfo(evento.getId(), primero)).isEmpty();
    }
}
