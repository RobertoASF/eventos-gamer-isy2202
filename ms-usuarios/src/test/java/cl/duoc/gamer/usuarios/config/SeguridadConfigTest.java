package cl.duoc.gamer.usuarios.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.usuarios.service.TokenService;
import cl.duoc.gamer.usuarios.soporte.ClavesPrueba;
import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import com.nimbusds.jwt.JWTClaimsSet;
import java.security.KeyPair;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

class SeguridadConfigTest extends PruebaApi {

    private static final String PERFIL = "/api/usuarios/perfil";

    private Long id = 1L;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @ParameterizedTest
    @ValueSource(strings = {PERFIL, "/api/usuarios", "/api/auth/otra", "/ruta-que-no-existe"})
    void lasRutasPrivadasSinTokenResponden401(String ruta) throws Exception {
        mvc.perform(get(ruta)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Debes iniciar sesión con un token válido"));
    }

    @Test
    void laRutaPublicaDelTokenCsrfNoPideSesion() throws Exception {
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk());
    }

    @Test
    void elLoginSinTokenCsrfSeRechaza() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombreUsuario\":\"vale\",\"password\":\"x\"}"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.estado").value(403));
    }

    @Test
    void unTokenValidoPermiteEntrar() throws Exception {
        id = guardar("vale", "Valentina Mora").getId();
        pedir(token(ClavesPrueba.CLAVES, TokenService.EMISOR, 60)).andExpect(status().isOk());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"vencido,ms-usuarios,-3600,false", "otro emisor,otro-servicio,60,false", "otra firma,ms-usuarios,60,true"})
    void unTokenQueNoCumpleLasReglasSeRechaza(String caso, String emisor, long segundos, boolean otraClave)
            throws Exception {
        guardar("vale", "Valentina Mora");
        KeyPair clave = otraClave ? ClavesPrueba.generar() : ClavesPrueba.CLAVES;
        pedir(token(clave, emisor, segundos)).andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenAlteradoSeRechaza() throws Exception {
        String[] partes = token(ClavesPrueba.CLAVES, TokenService.EMISOR, 60).split("\\.");
        pedir(partes[0] + "." + partes[1] + "A." + partes[2]).andExpect(status().isUnauthorized());
        pedir("no-es-un-token").andExpect(status().isUnauthorized());
    }

    @Test
    void lasClavesSeGuardanConBcrypt() {
        String hash = passwordEncoder.encode("clave");
        assertThat(hash).startsWith("$2").doesNotContain("clave");
        assertThat(passwordEncoder.matches("clave", hash)).isTrue();
        assertThat(passwordEncoder.encode("clave")).isNotEqualTo(hash);
    }

    private org.springframework.test.web.servlet.ResultActions pedir(String token) throws Exception {
        return mvc.perform(get(PERFIL).header("Authorization", "Bearer " + token));
    }

    private String token(KeyPair claves, String emisor, long segundos) {
        Instant ahora = Instant.now();
        return ClavesPrueba.firmar(claves, new JWTClaimsSet.Builder().subject("vale")
                .issuer(emisor).issueTime(Date.from(ahora.minusSeconds(7200)))
                .expirationTime(Date.from(ahora.plusSeconds(segundos))).claim("uid", id).claim("rol", "USUARIO").build());
    }
}
