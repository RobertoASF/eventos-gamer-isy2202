package cl.duoc.gamer.usuarios.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import org.junit.jupiter.api.Test;

class PerfilControllerTest extends PruebaApi {

    @Test
    void entregaSoloElPerfilDelUsuarioDelToken() throws Exception {
        guardar("vale", "Valentina Mora");
        guardar("mati", "Matías Fuentes");
        // El parametro se ignora: nadie puede pedir el perfil de otra persona
        mvc.perform(get("/api/usuarios/perfil").param("nombreUsuario", "mati").with(jwt().jwt(j -> j.subject("vale"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Valentina Mora"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void siLaCuentaYaNoExisteResponde404() throws Exception {
        mvc.perform(get("/api/usuarios/perfil").with(jwt().jwt(j -> j.subject("borrado"))))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.mensaje").value("El usuario ya no existe"));
    }
}
