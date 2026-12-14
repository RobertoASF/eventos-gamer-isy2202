package cl.duoc.gamer.eventos.model;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;

class CompartidoTest extends PruebaApi {

    @Test
    void elDestinoSeGuardaComoTextoYElMensajeEsOpcional() {
        guardar(Datos.compartido(guardarEvento("Copa"), Datos.VALE, DestinoCompartido.TELEGRAM, Datos.AHORA));
        Object[] fila = (Object[]) em.createNativeQuery("select destino, mensaje from compartidos_evento").getSingleResult();
        assertThat(fila).containsExactly("TELEGRAM", null);
    }
}
