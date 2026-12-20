package cl.duoc.gamer.usuarios.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class PerfilControllerTest extends PruebaApi {

    private static final String PERFIL = "/api/usuarios/perfil";

    @Test
    void entregaSoloElPerfilDelUsuarioDelToken() throws Exception {
        Long vale = guardar("vale", "Valentina Mora").getId();
        Long mati = guardar("mati", "Matías Fuentes").getId();
        // El parametro se ignora: nadie puede pedir el perfil de otra persona
        mvc.perform(get(PERFIL).param("id", mati.toString()).with(jwt().jwt(j -> j.claim("uid", vale))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Valentina Mora"))
                .andExpect(jsonPath("$.avatar").value("avatar-1"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void siLaCuentaYaNoExisteResponde404() throws Exception {
        mvc.perform(get(PERFIL).with(jwt().jwt(j -> j.claim("uid", 999L))))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.mensaje").value("El usuario ya no existe"));
    }

    @Test
    void guardaJuegosAvatarNombreDeUsuarioYNotificaciones() throws Exception {
        Long vale = guardar("vale", "Valentina Mora").getId();
        actualizar(vale, "vale_gg", "avatar-3", "[2,1]").andExpect(status().isOk());
        em.flush();
        em.clear();
        mvc.perform(get(PERFIL).with(jwt().jwt(j -> j.claim("uid", vale))))
                .andExpect(jsonPath("$.nombreUsuario").value("vale_gg"))
                .andExpect(jsonPath("$.avatar").value("avatar-3"))
                .andExpect(jsonPath("$.juegos[0]").value(1)).andExpect(jsonPath("$.juegos[1]").value(2))
                .andExpect(jsonPath("$.notificarEventos").value(false))
                .andExpect(jsonPath("$.notificarComunidad").value(true))
                // El rol y el correo no se pueden cambiar por esta via aunque vengan en la peticion
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andExpect(jsonPath("$.email").value("vale@eventosgamer.cl"));
    }

    @Test
    void noPermiteTomarElNombreDeUsuarioDeOtraPersona() throws Exception {
        Long vale = guardar("vale", "Valentina Mora").getId();
        guardar("mati", "Matías Fuentes");
        actualizar(vale, "mati", "avatar-1", "[]").andExpect(status().isConflict());
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {"con espacio;avatar-1;[];nombreUsuario", "vale;avatar-9;[];avatar",
        "vale;../../otro;[];avatar"})
    void rechazaDatosInvalidos(String usuario, String avatar, String juegos, String campo) throws Exception {
        Long vale = guardar("vale", "Valentina Mora").getId();
        actualizar(vale, usuario, avatar, juegos).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles." + campo).exists());
    }

    private ResultActions actualizar(Long id, String usuario, String avatar, String juegos) throws Exception {
        return mvc.perform(put(PERFIL).with(jwt().jwt(j -> j.claim("uid", id)))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombreUsuario":"%s","nombre":"Valentina Mora","avatar":"%s","juegos":%s,
                         "notificarEventos":false,"notificarComunidad":true,"rol":"ADMIN","email":"otro@x.cl"}
                        """.formatted(usuario, avatar, juegos)));
    }
}
