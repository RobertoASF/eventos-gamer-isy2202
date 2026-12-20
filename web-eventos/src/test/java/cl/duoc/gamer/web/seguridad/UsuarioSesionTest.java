package cl.duoc.gamer.web.seguridad;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.web.soporte.Datos;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.Test;

class UsuarioSesionTest {

    @Test
    void elTextoNoIncluyeElToken() {
        assertThat(Datos.VALE.toString()).contains("vale", "USUARIO").doesNotContain("token-vale", "renovacion-vale");
        assertThat(Datos.VALE.getName()).isEqualTo("vale");
    }

    @Test
    void sePuedeGuardarEnLaSesion() throws Exception {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        new ObjectOutputStream(salida).writeObject(Datos.VALE);
        Object leido = new ObjectInputStream(new ByteArrayInputStream(salida.toByteArray())).readObject();
        assertThat(leido).isEqualTo(Datos.VALE);
    }
}
