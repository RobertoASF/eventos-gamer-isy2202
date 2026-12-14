package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UsuarioDatosTest {

    @Test
    void conservaLasTildesDelNombre() {
        UsuarioDatos usuario = Json.leer("{\"id\":9,\"nombreUsuario\":\"ayelen\",\"nombre\":\"Ayelén Ñancupil\","
                + "\"email\":\"a@b.cl\",\"rol\":\"USUARIO\"}", UsuarioDatos.class);
        assertThat(usuario).isEqualTo(new UsuarioDatos(9L, "ayelen", "Ayelén Ñancupil", "a@b.cl", "USUARIO"));
    }
}
