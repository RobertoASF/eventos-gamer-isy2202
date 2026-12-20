package cl.duoc.gamer.eventos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.eventos.dto.EventoResumenResponse;
import cl.duoc.gamer.eventos.dto.FiltroEventosRequest;
import cl.duoc.gamer.eventos.dto.FotoResponse;
import cl.duoc.gamer.eventos.dto.OpcionResponse;
import cl.duoc.gamer.eventos.dto.PaginaResponse;
import cl.duoc.gamer.eventos.exception.RecursoNoEncontradoException;
import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.Modalidad;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

class EventoServiceTest extends PruebaApi {

    @Autowired
    private EventoService servicio;
    private Evento copa;
    private Evento lan;

    @BeforeEach
    void preparar() {
        var dota = guardar(Datos.videojuego(2L, "Dota 2"));
        var lanParty = guardar(Datos.categoria(2L, "LAN party"));
        copa = Datos.evento("Copa Ñuble 100%", valorant, torneo);
        copa.setFechaInicio(LocalDateTime.of(2099, 3, 10, 23, 30));
        copa.setFechaPublicacion(Datos.AHORA.minusDays(5));
        copa.setInteresados(90);
        lan = Datos.evento("LAN Austral", dota, lanParty);
        lan.setFechaInicio(LocalDateTime.of(2099, 5, 1, 10, 0));
        lan.setModalidad(Modalidad.ONLINE);
        lan.setPais("Perú");
        lan.setCiudad("Lima");
        lan.setInteresados(20);
        Evento pasado = Datos.evento("Final pasada", valorant, torneo);
        pasado.setFechaInicio(LocalDateTime.of(2020, 1, 1, 10, 0));
        pasado.setInteresados(999);
        guardar(copa);
        guardar(lan);
        guardar(pasado);
        em.clear();
    }

    @Test
    void recientesYPopularesOmitenLosEventosPasados() {
        assertThat(servicio.recientes(6)).extracting(EventoResumenResponse::nombre)
                .containsExactly("LAN Austral", "Copa Ñuble 100%");
        assertThat(servicio.populares(6)).extracting(EventoResumenResponse::nombre)
                .containsExactly("Copa Ñuble 100%", "LAN Austral");
        assertThat(servicio.populares(1)).hasSize(1);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(nullValues = "-", value = {
        "nombre sin distinguir mayusculas,ÑUBLE,-,-,-,-,-,-,-,1",
        "el porcentaje no es comodin,0%,-,-,-,-,-,-,-,1",
        "el guion bajo no es comodin,_,-,-,-,-,-,-,-,0",
        "videojuego,-,2,-,-,-,-,-,-,1",
        "categoria,-,-,2,-,-,-,-,-,1",
        "pais con espacios,-,-,-,' Perú ',-,-,-,-,1",
        "ciudad,-,-,-,-,Concepción,-,-,-,2",
        "modalidad,-,-,-,-,-,ONLINE,-,-,1",
        "desde incluye el dia,-,-,-,-,-,-,2099-05-01,-,1",
        "hasta incluye todo el dia,-,-,-,-,-,-,2099-03-10,2099-03-10,1",
        "texto vacio no filtra,' ',-,-,'',' ',-,-,-,3",
        "varios filtros a la vez,copa,1,1,Chile,Concepción,PRESENCIAL,-,-,1",
        "un texto con sql no altera la consulta,x' or '1'='1,-,-,-,-,-,-,-,0"})
    void cadaFiltroReduceElResultado(String caso, String nombre, Long videojuego, Long categoria, String pais,
            String ciudad, Modalidad modalidad, LocalDate desde, LocalDate hasta, int esperados) {
        FiltroEventosRequest filtro =
                new FiltroEventosRequest(nombre, videojuego, categoria, pais, ciudad, modalidad, desde, hasta);
        assertThat(servicio.buscar(filtro, 0, 9).contenido()).hasSize(esperados);
    }

    @Test
    void losDestacadosSonLosMarcadosQueAunNoOcurren() {
        em.createQuery("update Evento e set e.destacado = true where e.nombre <> 'LAN Austral'").executeUpdate();
        assertThat(servicio.destacados(4)).extracting(EventoResumenResponse::nombre).containsExactly("Copa Ñuble 100%");
    }

    @Test
    void laBusquedaSePagina() {
        FiltroEventosRequest todos = new FiltroEventosRequest(null, null, null, null, null, null, null, null);
        PaginaResponse<EventoResumenResponse> pagina = servicio.buscar(todos, 1, 2);
        assertThat(pagina.contenido()).extracting(EventoResumenResponse::nombre).containsExactly("LAN Austral");
        assertThat(pagina.totalElementos()).isEqualTo(3);
        assertThat(pagina.totalPaginas()).isEqualTo(2);
    }

    @Test
    void elDetalleTraeLasFotosEnOrden() {
        Evento evento = em.getReference(Evento.class, copa.getId());
        guardar(Datos.foto(evento, "/img/b.svg", 2));
        guardar(Datos.foto(evento, "/img/a.svg", 1));
        em.clear();
        assertThat(servicio.detalle(copa.getId(), Datos.VALE).fotos()).extracting(FotoResponse::url)
                .containsExactly("/img/a.svg", "/img/b.svg");
    }

    @Test
    void unEventoInexistenteSeInforma() {
        assertThatThrownBy(() -> servicio.detalle(999999L, Datos.VALE)).isInstanceOf(RecursoNoEncontradoException.class);
        assertThatThrownBy(() -> servicio.verificarQueExiste(999999L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void losFiltrosSalenDeLaBaseDeDatos() {
        var filtros = servicio.filtros();
        assertThat(filtros.videojuegos()).extracting(OpcionResponse::nombre).containsExactly("Dota 2", "Valorant");
        assertThat(filtros.categorias()).extracting(OpcionResponse::nombre).containsExactly("LAN party", "Torneo");
        assertThat(filtros.paises()).isEqualTo(List.of("Chile", "Perú"));
        assertThat(filtros.ciudades()).isEqualTo(List.of("Concepción", "Lima"));
        assertThat(filtros.modalidades()).containsExactly(Modalidad.values());
    }
}
