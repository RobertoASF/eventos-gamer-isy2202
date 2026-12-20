package cl.duoc.gamer.web.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import cl.duoc.gamer.web.cliente.dto.Banner;
import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class InicioControllerTest extends PruebaWeb {

    @ParameterizedTest
    @ValueSource(strings = {"/", "/inicio"})
    void laPortadaMuestraBannersRecientesYPopulares(String ruta) throws Exception {
        when(clienteEventos.banners("INICIO")).thenReturn(List.of(new Banner(1L, "Logi", "Oferta de mouse", "Hasta el viernes",
                "/img/banners/banner-1.svg")));
        when(clienteEventos.destacados()).thenReturn(List.of(Datos.resumen(3L, "Gran Final")));
        when(clienteEventos.recientes()).thenReturn(List.of(Datos.resumen(1L, "Copa Ñuble")));
        when(clienteEventos.populares()).thenReturn(List.of(Datos.resumen(2L, "Festival Retro")));
        mvc.perform(get(ruta)).andExpect(status().isOk()).andExpect(view().name("inicio"))
                .andExpect(content().string(containsString("Oferta de mouse")))
                .andExpect(content().string(containsString("Copa Ñuble")))
                .andExpect(content().string(containsString("Gran Final")))
                .andExpect(content().string(containsString("Festival Retro")));
    }
}
