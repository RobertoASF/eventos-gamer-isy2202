package cl.duoc.gamer.eventos.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.security.UsuarioToken;
import cl.duoc.gamer.eventos.soporte.ClavesPrueba;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import com.nimbusds.jwt.JWTClaimsSet;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class PublicacionTest extends PruebaApi {

    private static final String EVENTOS = "/api/eventos";
    private static final String MANANA = LocalDateTime.now().plusDays(1).withNano(0).toString();

    @Test
    void publicaUnEventoConServiciosYExpositores() throws Exception {
        Long id = publicar(Datos.VALE, json());
        pedir(HttpMethod.GET, EVENTOS + "/" + id, Datos.VALE, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Copa Biobío"))
                .andExpect(jsonPath("$.lugar").value("Av. Collao 1202"))
                .andExpect(jsonPath("$.estacionamiento").value(true))
                .andExpect(jsonPath("$.locomocion").value(true))
                .andExpect(jsonPath("$.comida").value(false))
                .andExpect(jsonPath("$.alojamiento").value(true))
                .andExpect(jsonPath("$.expositores[0].nombre").value("Daniela Fuentes"))
                .andExpect(jsonPath("$.expositores[1].tema").value("Narración"))
                .andExpect(jsonPath("$.editable").value(true));
        pedir(HttpMethod.GET, EVENTOS + "/" + id, Datos.MATI, null).andExpect(jsonPath("$.editable").value(false));
        assertThat(em.find(Evento.class, id).getAutorId()).isEqualTo(Datos.VALE.id());
        pedir(HttpMethod.GET, EVENTOS + "/mios", Datos.VALE, null).andExpect(jsonPath("$.length()").value(1));
        pedir(HttpMethod.GET, EVENTOS + "/mios", Datos.MATI, null).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void sinSesionNoSePuedePublicar() throws Exception {
        mvc.perform(post(EVENTOS).contentType(MediaType.APPLICATION_JSON).content(json()))
                .andExpect(status().is4xxClientError());
        mvc.perform(get(EVENTOS + "/mios")).andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenSinElPermisoNoPuedePublicar() throws Exception {
        String token = ClavesPrueba.firmar(ClavesPrueba.CLAVES, new JWTClaimsSet.Builder().subject("vale")
                .issuer("ms-usuarios").issueTime(new Date()).expirationTime(Date.from(Instant.now().plusSeconds(60)))
                .claim("uid", 2).build());
        mvc.perform(post(EVENTOS).header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON)
                .content(json())).andExpect(status().isForbidden());
    }

    @Test
    void elAutorEditaYReemplazaLosExpositores() throws Exception {
        Long id = publicar(Datos.VALE, json());
        pedir(HttpMethod.GET, EVENTOS + "/" + id + "/edicion", Datos.VALE, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.videojuegoId").value(1)).andExpect(jsonPath("$.expositores.length()").value(2));
        String online = json().replace("Copa Biobío", "Copa Online").replace("PRESENCIAL", "ONLINE")
                .replace("\"enlaceAcceso\":\"\"", "\"enlaceAcceso\":\"https://discord.gg/copa\"")
                .replaceAll("\"expositores\":\\[.*]", "\"expositores\":[{\"nombre\":\"Ana\",\"tema\":\"Final\"}]");
        pedir(HttpMethod.PUT, EVENTOS + "/" + id, Datos.VALE, online).andExpect(status().isNoContent());
        em.flush();
        em.clear();
        Evento editado = em.find(Evento.class, id);
        assertThat(editado.getNombre()).isEqualTo("Copa Online");
        assertThat(editado.getExpositores()).extracting("nombre").containsExactly("Ana");
        // Un evento online no conserva direccion ni servicios del recinto
        assertThat(editado.getLugar()).isNull();
        assertThat(editado.isEstacionamiento()).isFalse();
    }

    @Test
    void otraPersonaNoPuedeEditarNiEliminarPeroUnAdministradorSi() throws Exception {
        String ruta = EVENTOS + "/" + publicar(Datos.VALE, json());
        pedir(HttpMethod.PUT, ruta, Datos.MATI, json()).andExpect(status().isForbidden());
        pedir(HttpMethod.GET, ruta + "/edicion", Datos.MATI, null).andExpect(status().isForbidden());
        pedir(HttpMethod.DELETE, ruta, Datos.MATI, null).andExpect(status().isForbidden());
        pedir(HttpMethod.DELETE, ruta, Datos.ADMIN, null).andExpect(status().isNoContent());
        pedir(HttpMethod.GET, ruta, Datos.VALE, null).andExpect(status().isNotFound());
        pedir(HttpMethod.PUT, ruta, Datos.VALE, json()).andExpect(status().isNotFound());
    }

    @Test
    void unEventoDeLaPlataformaNoPerteneceANingunUsuario() throws Exception {
        Long id = guardarEvento("Oficial").getId();
        pedir(HttpMethod.DELETE, EVENTOS + "/" + id, Datos.VALE, null).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"Copa Biobío||nombre", "https://x|javascript:alert(1)|enlaceAcceso",
        "Daniela Fuentes||expositores[0].nombre"})
    void rechazaDatosInvalidos(String original, String reemplazo, String campo) throws Exception {
        String datos = json().replace("\"enlaceAcceso\":\"\"", "\"enlaceAcceso\":\"https://x\"")
                .replace(original, reemplazo == null ? "" : reemplazo);
        pedir(HttpMethod.POST, EVENTOS, Datos.VALE, datos).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles['" + campo + "']").exists());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"Av. Collao 1202|''|Escribe la dirección del evento",
        "PRESENCIAL|ONLINE|Escribe el enlace del evento online",
        "\"videojuegoId\":1|\"videojuegoId\":99|El videojuego no existe",
        "\"categoriaId\":1|\"categoriaId\":99|La categoría no existe"})
    void explicaPorQueNoSePuedePublicar(String original, String reemplazo, String mensaje) throws Exception {
        pedir(HttpMethod.POST, EVENTOS, Datos.VALE, json().replace(original, reemplazo))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensaje").value(mensaje));
    }

    @Test
    void limitaLasPublicacionesPorDia() throws Exception {
        for (int i = 0; i < 10; i++) {
            publicar(Datos.VALE, json());
        }
        pedir(HttpMethod.POST, EVENTOS, Datos.VALE, json()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Puedes publicar hasta 10 eventos por día"));
    }

    @Test
    void losDestacadosSonPublicos() throws Exception {
        mvc.perform(get(EVENTOS + "/destacados")).andExpect(status().isOk());
    }

    private Long publicar(UsuarioToken usuario, String json) throws Exception {
        ResultActions resultado = pedir(HttpMethod.POST, EVENTOS, usuario, json).andExpect(status().isCreated());
        em.flush();
        em.clear();
        return Long.valueOf(resultado.andReturn().getResponse().getContentAsString().replaceAll("\\D", ""));
    }

    private static String json() {
        return """
                {"nombre":"Copa Biobío","resumen":"Torneo regional","descripcion":"Dos días de torneo",
                 "videojuegoId":1,"categoriaId":1,"modalidad":"PRESENCIAL","pais":"Chile","ciudad":"Concepción",
                 "lugar":"Av. Collao 1202","enlaceAcceso":"","fechaInicio":"%s","organizador":"Liga Biobío",
                 "requisitos":"Traer mouse","inscripcion":"En la entrada","valorEntrada":5000,"cupos":64,
                 "estacionamiento":true,"locomocion":true,"comida":false,"alojamiento":true,
                 "expositores":[{"nombre":"Daniela Fuentes","tema":"Estrategia"},{"nombre":"Ignacio Soto","tema":"Narración"}]}
                """.formatted(MANANA);
    }
}
