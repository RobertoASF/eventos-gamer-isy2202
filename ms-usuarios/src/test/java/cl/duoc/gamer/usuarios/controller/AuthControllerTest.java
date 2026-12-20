package cl.duoc.gamer.usuarios.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.usuarios.service.IntentosLoginService;
import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.ResultActions;

class AuthControllerTest extends PruebaApi {

    // Sesgo: cinco personas con el mismo rol y nombres de distinto origen reciben exactamente el mismo trato
    @ParameterizedTest(name = "{1}")
    @CsvSource({"p_vale,Valentina Mora", "p_jose,José Muñoz", "p_camila,Camila Rojas", "p_sebastian,Sebastián González",
        "p_francisca,Francisca Núñez"})
    void elNombreDeLaPersonaNoCambiaElResultadoDelLogin(String usuario, String nombre) throws Exception {
        guardar(usuario, nombre);
        login(usuario, CLAVE).andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiraEnSegundos").value(900))
                .andExpect(jsonPath("$.usuario.rol").value("USUARIO"))
                .andExpect(jsonPath("$.usuario.nombre").value(nombre));
    }

    @Test
    void laRespuestaNoIncluyeLaClaveNiSuHash() throws Exception {
        guardar("priv_vale", "Valentina Mora");
        login("priv_vale", CLAVE).andExpect(status().isOk())
                .andExpect(content().string(not(containsString(CLAVE))))
                .andExpect(content().string(not(containsString(HASH))))
                .andExpect(jsonPath("$.usuario.passwordHash").doesNotExist());
    }

    @Test
    void elTokenEntregadoSirveParaUnaRutaPrivada() throws Exception {
        guardar("ruta_vale", "Valentina Mora");
        String json = login("ruta_vale", CLAVE).andReturn().getResponse().getContentAsString();
        String token = json.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
        mvc.perform(get("/api/usuarios/perfil").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombreUsuario").value("ruta_vale"));
    }

    @Test
    void noRevelaSiUnUsuarioExiste() throws Exception {
        guardar("existe", "Persona Registrada");
        String conClaveMala = mensaje(login("existe", "incorrecta").andExpect(status().isUnauthorized()));
        String sinCuenta = mensaje(login("no_existe", "incorrecta").andExpect(status().isUnauthorized()));
        assertThat(conClaveMala).isEqualTo(sinCuenta).isEqualTo("Usuario o clave incorrectos");
    }

    // El bloqueo tiene que ser igual para todas las cuentas, existan o no y sin importar su rol
    @ParameterizedTest
    @CsvSource({"bloq_vale,true", "bloq_nadie,false"})
    void bloqueaLaCuentaAlQuintoIntento(String usuario, boolean registrada) throws Exception {
        if (registrada) {
            guardar(usuario, "Valentina Mora");
        }
        for (int i = 0; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            login(usuario, "incorrecta").andExpect(status().isUnauthorized());
        }
        login(usuario, CLAVE).andExpect(status().isTooManyRequests()).andExpect(header().string("Retry-After", "900"));
    }

    @ParameterizedTest
    @CsvSource({"'',clave,nombreUsuario", "vale,'',password"})
    void exigeUsuarioYClave(String usuario, String clave, String campo) throws Exception {
        login(usuario, clave).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detalles." + campo).exists());
    }

    @Test
    void renovarEntregaTokensNuevosQueSirven() throws Exception {
        guardar("renueva", "Valentina Mora");
        String primero = campo(login("renueva", CLAVE), "tokenRenovacion");
        ResultActions renovacion = enviar("renovar", primero).andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.nombreUsuario").value("renueva"));
        assertThat(campo(renovacion, "tokenRenovacion")).isNotEqualTo(primero);
        mvc.perform(get("/api/usuarios/perfil").header("Authorization", "Bearer " + campo(renovacion, "token")))
                .andExpect(status().isOk());
    }

    // Robo de token: cuando aparece uno ya usado tambien deja de servir el que esta vigente
    @Test
    void reutilizarUnTokenDeRenovacionCierraLaSesionCompleta() throws Exception {
        guardar("robado", "Valentina Mora");
        String primero = campo(login("robado", CLAVE), "tokenRenovacion");
        String vigente = campo(enviar("renovar", primero), "tokenRenovacion");
        enviar("renovar", primero).andExpect(status().isUnauthorized());
        enviar("renovar", vigente).andExpect(status().isUnauthorized());
    }

    @Test
    void despuesDeSalirNoSePuedeRenovar() throws Exception {
        guardar("sale", "Valentina Mora");
        String token = campo(login("sale", CLAVE), "tokenRenovacion");
        enviar("salir", token).andExpect(status().isNoContent());
        enviar("renovar", token).andExpect(status().isUnauthorized());
        enviar("salir", "desconocido").andExpect(status().isNoContent());
    }

    @Test
    void renovarExigeTokenCsrfYUnTokenConFormatoValido() throws Exception {
        mvc.perform(post("/api/auth/renovar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"tokenRenovacion\":\"x\"}")).andExpect(status().isForbidden());
        enviar("renovar", "").andExpect(status().isBadRequest());
        enviar("renovar", "x".repeat(65)).andExpect(status().isBadRequest());
    }

    private ResultActions enviar(String accion, String token) throws Exception {
        return publicar("/api/auth/" + accion, "{\"tokenRenovacion\":\"" + token + "\"}");
    }

    private static String campo(ResultActions resultado, String nombre) throws Exception {
        return resultado.andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"" + nombre + "\":\"([^\"]+)\".*", "$1");
    }

    private ResultActions login(String usuario, String clave) throws Exception {
        return publicar("/api/auth/login", "{\"nombreUsuario\":\"" + usuario + "\",\"password\":\"" + clave + "\"}");
    }

    private ResultActions publicar(String ruta, String json) throws Exception {
        MockHttpServletResponse csrf = mvc.perform(get("/api/auth/csrf")).andReturn().getResponse();
        Cookie cookie = csrf.getCookie("XSRF-TOKEN");
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getAttribute("SameSite")).isEqualTo("Strict");
        return mvc.perform(post(ruta).cookie(cookie).header("X-XSRF-TOKEN", cookie.getValue())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private static String mensaje(ResultActions resultado) throws Exception {
        return resultado.andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll(".*\"mensaje\":\"([^\"]+)\".*", "$1");
    }
}
