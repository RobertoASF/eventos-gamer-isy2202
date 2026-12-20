package cl.duoc.gamer.usuarios.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class LoginResponseTest {

    private final LoginResponse respuesta = new LoginResponse("jwt-privado", "Bearer", 900, "renovacion-privada",
            new UsuarioResponse(2L, "vale", "Valentina Mora", "vale@eventosgamer.cl", "USUARIO"));

    @Test
    void elJsonLlevaElTokenQueNecesitaElSitio() {
        assertThat(JsonMapper.builder().build().writeValueAsString(respuesta))
                .contains("\"token\":\"jwt-privado\"", "\"expiraEnSegundos\":900");
    }

    // Regresion: igual que la clave, el token no debe quedar en un registro
    @Test
    void elTokenNoApareceAlImprimirLaRespuesta() {
        assertThat(respuesta.toString()).contains("vale").doesNotContain("jwt-privado", "renovacion-privada");
    }
}
