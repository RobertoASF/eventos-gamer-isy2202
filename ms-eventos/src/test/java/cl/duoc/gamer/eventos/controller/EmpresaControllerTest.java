package cl.duoc.gamer.eventos.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.security.UsuarioToken;
import cl.duoc.gamer.eventos.soporte.Datos;
import cl.duoc.gamer.eventos.soporte.PruebaApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;

class EmpresaControllerTest extends PruebaApi {

    private static final String MARCAS = "/api/empresa/marcas";
    private static final String PUBLICIDAD = "/api/empresa/publicidad";

    @ParameterizedTest
    @ValueSource(strings = {MARCAS, PUBLICIDAD})
    void soloLasEmpresasEntranAlPanel(String ruta) throws Exception {
        mvc.perform(get(ruta)).andExpect(status().isUnauthorized());
        pedir(HttpMethod.GET, ruta, Datos.VALE, null).andExpect(status().isForbidden());
        pedir(HttpMethod.GET, ruta, Datos.ADMIN, null).andExpect(status().isForbidden());
        pedir(HttpMethod.GET, ruta, Datos.MARCA, null).andExpect(status().isOk());
    }

    @Test
    void laMarcaApareceEnLosEventosElegidos() throws Exception {
        Evento evento = guardarEvento("Copa");
        crear(MARCAS, Datos.MARCA, marca("HyperByte", evento.getId().toString()));
        pedir(HttpMethod.GET, MARCAS, Datos.MARCA, null).andExpect(jsonPath("$[0].nombre").value("HyperByte"))
                .andExpect(jsonPath("$[0].eventos[0].nombre").value("Copa"));
        pedir(HttpMethod.GET, "/api/eventos/" + evento.getId(), Datos.VALE, null)
                .andExpect(jsonPath("$.marcas[0]").value("HyperByte"));
    }

    @Test
    void elAvisoSeMuestraSoloEnLasSeccionesElegidas() throws Exception {
        Long marca = crear(MARCAS, Datos.MARCA, marca("HyperByte", ""));
        Long aviso = crear(PUBLICIDAD, Datos.MARCA, aviso(marca, "\"BUSQUEDA\",\"DETALLE\"", true));
        mvc.perform(get("/api/banners")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/banners").param("seccion", "BUSQUEDA")).andExpect(jsonPath("$[0].marca").value("HyperByte"))
                .andExpect(jsonPath("$[0].imagen").value("img/banners/diseno-2.svg"));
        mvc.perform(get("/api/banners").param("seccion", "OTRA")).andExpect(status().isBadRequest());

        pedir(HttpMethod.PUT, PUBLICIDAD + "/" + aviso, Datos.MARCA, aviso(marca, "\"BUSQUEDA\"", false))
                .andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false));
        refrescar();
        mvc.perform(get("/api/banners").param("seccion", "BUSQUEDA")).andExpect(jsonPath("$.length()").value(0));
        pedir(HttpMethod.GET, PUBLICIDAD, Datos.MARCA, null).andExpect(jsonPath("$[0].secciones.length()").value(1));
    }

    @Test
    void cambiarElNombreDeLaMarcaActualizaSusAvisos() throws Exception {
        Long marca = crear(MARCAS, Datos.MARCA, marca("HyperByte", ""));
        crear(PUBLICIDAD, Datos.MARCA, aviso(marca, "\"INICIO\"", true));
        pedir(HttpMethod.PUT, MARCAS + "/" + marca, Datos.MARCA, marca("HyperByte Pro", "")).andExpect(status().isOk());
        refrescar();
        mvc.perform(get("/api/banners")).andExpect(jsonPath("$[0].marca").value("HyperByte Pro"));
        pedir(HttpMethod.DELETE, MARCAS + "/" + marca, Datos.MARCA, null).andExpect(status().isNoContent());
        refrescar();
        mvc.perform(get("/api/banners")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void unaEmpresaNoPuedeTocarLoDeOtra() throws Exception {
        Long marca = crear(MARCAS, Datos.MARCA, marca("HyperByte", ""));
        Long aviso = crear(PUBLICIDAD, Datos.MARCA, aviso(marca, "\"INICIO\"", true));
        UsuarioToken otra = Datos.OTRA_MARCA;
        pedir(HttpMethod.PUT, MARCAS + "/" + marca, otra, marca("Robada", "")).andExpect(status().isNotFound());
        pedir(HttpMethod.DELETE, MARCAS + "/" + marca, otra, null).andExpect(status().isNotFound());
        pedir(HttpMethod.POST, PUBLICIDAD, otra, aviso(marca, "\"INICIO\"", true)).andExpect(status().isNotFound());
        pedir(HttpMethod.PUT, PUBLICIDAD + "/" + aviso, otra, aviso(marca, "\"INICIO\"", true))
                .andExpect(status().isNotFound());
        pedir(HttpMethod.DELETE, PUBLICIDAD + "/" + aviso, otra, null).andExpect(status().isNotFound());
        pedir(HttpMethod.DELETE, PUBLICIDAD + "/" + aviso, Datos.MARCA, null).andExpect(status().isNoContent());
    }

    @Test
    void validaMarcasYAvisos() throws Exception {
        Long marca = crear(MARCAS, Datos.MARCA, marca("HyperByte", ""));
        pedir(HttpMethod.POST, MARCAS, Datos.MARCA, marca("hyperbyte", "")).andExpect(status().isBadRequest());
        pedir(HttpMethod.POST, MARCAS, Datos.MARCA, marca("Nueva", "999999")).andExpect(status().isBadRequest());
        pedir(HttpMethod.POST, MARCAS, Datos.MARCA, marca("", "")).andExpect(jsonPath("$.detalles.nombre").exists());
        pedir(HttpMethod.POST, PUBLICIDAD, Datos.MARCA, aviso(marca, "", true))
                .andExpect(jsonPath("$.detalles.secciones").exists());
    }

    @Test
    void limitaLaCantidadDeMarcasYAvisos() throws Exception {
        Long marca = null;
        for (int i = 0; i < 10; i++) {
            marca = crear(MARCAS, Datos.MARCA, marca("Marca " + i, ""));
        }
        pedir(HttpMethod.POST, MARCAS, Datos.MARCA, marca("Otra", "")).andExpect(status().isBadRequest());
        for (int i = 0; i < 20; i++) {
            crear(PUBLICIDAD, Datos.MARCA, aviso(marca, "\"INICIO\"", true));
        }
        pedir(HttpMethod.POST, PUBLICIDAD, Datos.MARCA, aviso(marca, "\"INICIO\"", true))
                .andExpect(status().isBadRequest());
    }

    private Long crear(String ruta, UsuarioToken empresa, String json) throws Exception {
        String respuesta = pedir(HttpMethod.POST, ruta, empresa, json).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        refrescar();
        return Long.valueOf(respuesta.replaceAll("^\\{\"id\":(\\d+).*", "$1"));
    }

    private void refrescar() {
        em.flush();
        em.clear();
    }

    private static String marca(String nombre, String eventos) {
        return "{\"nombre\":\"%s\",\"descripcion\":\"Periféricos\",\"eventos\":[%s]}".formatted(nombre, eventos);
    }

    private static String aviso(Long marca, String secciones, boolean activo) {
        return """
                {"marcaId":%d,"titulo":"Teclados con descuento","mensaje":"Solo esta semana","diseno":2,
                 "secciones":[%s],"activo":%b}
                """.formatted(marca, secciones, activo);
    }
}
