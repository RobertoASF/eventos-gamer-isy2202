package cl.duoc.gamer.eventos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.eventos.dto.CompartidoResponse;
import cl.duoc.gamer.eventos.dto.CompartirRequest;
import cl.duoc.gamer.eventos.dto.ResumenCompartidosResponse;
import cl.duoc.gamer.eventos.exception.RecursoNoEncontradoException;
import cl.duoc.gamer.eventos.model.DestinoCompartido;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class CompartidoServiceTest extends PruebaApi {

    @Autowired
    private CompartidoService servicio;
    private Long evento;

    @BeforeEach
    void preparar() {
        evento = guardarEvento("Copa Ñuble").getId();
    }

    @Test
    void compartirDosVecesActualizaElMismoRegistro() {
        servicio.compartir(evento, Datos.VALE, new CompartirRequest(DestinoCompartido.SITIO, "Primero"));
        ResumenCompartidosResponse resumen =
                servicio.compartir(evento, Datos.VALE, new CompartirRequest(DestinoCompartido.SITIO, "Segundo"));
        assertThat(resumen.total()).isEqualTo(1);
        assertThat(servicio.comunidad(10)).extracting(CompartidoResponse::mensaje).containsExactly("Segundo");
    }

    @Test
    void unMensajeVacioSeGuardaComoNuloYElDeUnaRedSeDescarta() {
        servicio.compartir(evento, Datos.VALE, new CompartirRequest(DestinoCompartido.SITIO, "  "));
        servicio.compartir(evento, Datos.VALE, new CompartirRequest(DestinoCompartido.X, "no guardar"));
        assertThat(em.createQuery("select c.mensaje from Compartido c", String.class).getResultList())
                .hasSize(2).containsOnlyNulls();
    }

    @Test
    void elResumenSumaPorDestinoYDistingueAlUsuario() {
        servicio.compartir(evento, Datos.VALE, new CompartirRequest(DestinoCompartido.X, null));
        servicio.compartir(evento, Datos.MATI, new CompartirRequest(DestinoCompartido.X, null));
        servicio.compartir(evento, Datos.MATI, new CompartirRequest(DestinoCompartido.SITIO, "Vamos"));
        ResumenCompartidosResponse resumen = servicio.resumen(evento, Datos.VALE);
        assertThat(resumen.total()).isEqualTo(3);
        assertThat(resumen.porDestino()).containsEntry(DestinoCompartido.X, 2L);
        assertThat(resumen.compartidoEnSitio()).isFalse();
        assertThat(servicio.resumen(evento, Datos.MATI).compartidoEnSitio()).isTrue();
    }

    @Test
    void noSePuedeCompartirUnEventoInexistente() {
        CompartirRequest datos = new CompartirRequest(DestinoCompartido.SITIO, null);
        assertThatThrownBy(() -> servicio.compartir(999999L, Datos.VALE, datos))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
