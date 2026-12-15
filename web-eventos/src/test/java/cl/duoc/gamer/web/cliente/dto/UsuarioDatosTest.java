package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UsuarioDatosTest {

    @Test
    void conservaLasTildesDelNombre() {
        UsuarioDatos usuario = Json.leer("{\"id\":9,\"nombreUsuario\":\"francisca\",\"nombre\":\"Francisca Núñez\","
                + "\"email\":\"a@b.cl\",\"rol\":\"USUARIO\"}", UsuarioDatos.class);
        assertThat(usuario).isEqualTo(new UsuarioDatos(9L, "francisca", "Francisca Núñez", "a@b.cl", "USUARIO"));
    }
}
