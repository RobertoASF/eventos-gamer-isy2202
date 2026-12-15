package cl.duoc.gamer.web.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import cl.duoc.gamer.web.cliente.dto.Comentario;
import cl.duoc.gamer.web.cliente.dto.Opiniones;
import cl.duoc.gamer.web.cliente.dto.ResumenCompartidos;
import cl.duoc.gamer.web.modelo.CompartirForm;
import cl.duoc.gamer.web.modelo.OpinionForm;
import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DetalleControllerTest extends PruebaWeb {

    @BeforeEach
    void preparar() {
        when(clienteEventos.detalle(1L, "token-vale")).thenReturn(Datos.detalle("Copa Ñuble", "PRESENCIAL", null));
        when(clienteInteracciones.multimedia(1L, "token-vale"))
                .thenReturn(List.of(Datos.multimedia(5L, "FOTO"), Datos.multimedia(6L, "VIDEO")));
        when(clienteInteracciones.compartidos(1L, "token-vale"))
                .thenReturn(new ResumenCompartidos(3, Map.of("X", 3L), false));
        opiniones(Datos.comentario("Matías Fuentes", "Muy bueno", false), null);
    }

    @Test
    void muestraElEventoConSusInteracciones() throws Exception {
        mvc.perform(get("/detalle/1").with(sesion(Datos.VALE))).andExpect(status().isOk()).andExpect(view().name("detalle"))
                .andExpect(content().string(containsString("Copa Ñuble")))
                .andExpect(content().string(containsString("Muy bueno")))
                .andExpect(content().string(containsString("/detalle/1/multimedia/5")))
                .andExpect(model().attribute("opinionForm", hasProperty("texto", nullValue())));
    }

    @Test
    void quienYaOpinoVeSuOpinionParaEditarla() throws Exception {
        Comentario mia = Datos.comentario("Valentina Mora", "Mi opinión", true);
        opiniones(mia, mia);
        mvc.perform(get("/detalle/1").with(sesion(Datos.VALE))).andExpect(status().isOk())
                .andExpect(model().attribute("opinionForm", hasProperty("texto", is("Mi opinión"))));
    }

    @Test
    void conservaLoEscritoCuandoElFormularioVuelveConErrores() throws Exception {
        CompartirForm compartir = new CompartirForm();
        compartir.setMensaje("mensaje pendiente");
        mvc.perform(get("/detalle/1").with(sesion(Datos.VALE))
                .flashAttr("opinionForm", new OpinionForm(2, "texto pendiente")).flashAttr("compartirForm", compartir))
                .andExpect(model().attribute("opinionForm", hasProperty("texto", is("texto pendiente"))))
                .andExpect(content().string(containsString("mensaje pendiente")));
    }

    @Test
    void unComentarioConCodigoSeMuestraComoTexto() throws Exception {
        opiniones(Datos.comentario("Cata", "<script>alert(1)</script>", false), null);
        mvc.perform(get("/detalle/1").with(sesion(Datos.VALE)))
                .andExpect(content().string(not(containsString("<script>alert(1)"))))
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)")));
    }

    // Sesgo: el nombre del autor no cambia la forma en que se publica su opinion
    @ParameterizedTest
    @ValueSource(strings = {"Valentina Mora", "José Muñoz", "Camila Rojas", "Sebastián González", "Francisca Núñez"})
    void lasOpinionesSeMuestranIgualParaCualquierNombre(String autor) throws Exception {
        opiniones(Datos.comentario(autor, "Buen evento", false), null);
        mvc.perform(get("/detalle/1").with(sesion(Datos.VALE))).andExpect(status().isOk())
                .andExpect(content().string(containsString(autor)))
                .andExpect(content().string(containsString("Buen evento")));
    }

    private void opiniones(Comentario publicada, Comentario mia) {
        when(clienteInteracciones.opiniones(1L, "token-vale"))
                .thenReturn(new Opiniones(4.0, 1, List.of(publicada), mia));
    }
}
