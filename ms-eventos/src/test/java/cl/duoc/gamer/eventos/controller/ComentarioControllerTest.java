package cl.duoc.gamer.eventos.controller;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.eventos.security.UsuarioToken;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ComentarioControllerTest extends PruebaApi {

    private String ruta;

    @BeforeEach
    void preparar() {
        ruta = "/api/eventos/" + guardarEvento("Copa Ñuble").getId() + "/comentarios";
    }

    @Test
    void laPrimeraOpinionSeCreaYLaSiguienteLaActualiza() throws Exception {
        pedir(POST, ruta, Datos.VALE, "{\"puntuacion\":4,\"texto\":\"Bien\"}").andExpect(status().isCreated());
        pedir(POST, ruta, Datos.VALE, "{\"puntuacion\":2,\"texto\":\"Cambié de idea\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.editado").value(true));
        pedir(GET, ruta, Datos.VALE, null).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.promedio").value(2.0)).andExpect(jsonPath("$.miOpinion.puntuacion").value(2));
    }

    // Sesgo: la misma puntuacion pesa lo mismo y se publica igual sin importar el nombre de la persona
    @ParameterizedTest(name = "{1}")
    @CsvSource({"21,Valentina Mora", "22,José Muñoz", "23,Camila Rojas", "24,Sebastián González", "25,Francisca Núñez"})
    void lasOpinionesPesanLoMismoParaCualquierPersona(long id, String nombre) throws Exception {
        UsuarioToken persona = new UsuarioToken(id, "persona" + id, nombre, false);
        pedir(POST, ruta, Datos.MATI, "{\"puntuacion\":1,\"texto\":\"Base\"}");
        pedir(POST, ruta, persona, "{\"puntuacion\":5,\"texto\":\"Excelente\"}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.autor").value(nombre)).andExpect(jsonPath("$.propio").value(true))
                .andExpect(jsonPath("$.puedeEliminar").value(true));
        pedir(GET, ruta, Datos.MATI, null).andExpect(jsonPath("$.promedio").value(3.0))
                .andExpect(jsonPath("$.total").value(2));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"{\"puntuacion\":0,\"texto\":\"x\"}|puntuacion",
        "{\"puntuacion\":6,\"texto\":\"x\"}|puntuacion", "{\"texto\":\"x\"}|puntuacion", "{\"puntuacion\":3,\"texto\":\" \"}|texto"})
    void rechazaOpinionesIncompletas(String json, String campo) throws Exception {
        pedir(POST, ruta, Datos.VALE, json).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles." + campo).exists());
    }

    @Test
    void elAutorSaleDelTokenYNoDeLaPeticion() throws Exception {
        pedir(POST, ruta, Datos.VALE, "{\"puntuacion\":4,\"texto\":\"Bien\",\"autor\":\"Admin\",\"usuarioId\":1}")
                .andExpect(jsonPath("$.autor").value("Valentina Mora"));
    }

    @Test
    void soloElAutorOUnAdministradorPuedeEliminar() throws Exception {
        pedir(POST, ruta, Datos.VALE, "{\"puntuacion\":4,\"texto\":\"Bien\"}");
        Long id = em.createQuery("select c.id from Comentario c", Long.class).getSingleResult();
        pedir(DELETE, ruta + "/" + id, Datos.MATI, null).andExpect(status().isForbidden());
        pedir(DELETE, ruta + "/" + id, Datos.ADMIN, null).andExpect(status().isNoContent());
        pedir(DELETE, ruta + "/" + id, Datos.VALE, null).andExpect(status().isNotFound());
    }
}
