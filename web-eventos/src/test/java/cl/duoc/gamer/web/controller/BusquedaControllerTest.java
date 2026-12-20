package cl.duoc.gamer.web.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import cl.duoc.gamer.web.cliente.dto.Pagina;
import cl.duoc.gamer.web.soporte.Datos;
import cl.duoc.gamer.web.soporte.PruebaWeb;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BusquedaControllerTest extends PruebaWeb {

    @BeforeEach
    void preparar() {
        when(clienteEventos.filtros()).thenReturn(Datos.filtros());
        when(clienteEventos.buscar(any(), anyInt()))
                .thenReturn(new Pagina<>(List.of(Datos.resumen(1L, "Copa Ñuble")), 1, 9, 20, 3));
    }

    @Test
    void buscaConLosFiltrosDelFormulario() throws Exception {
        mvc.perform(get("/buscar").param("ciudad", "Ñuñoa").param("modalidad", "ONLINE").param("desde", "2027-01-01"))
                .andExpect(status().isOk()).andExpect(view().name("buscar"))
                .andExpect(content().string(containsString("Copa Ñuble")));
        verify(clienteEventos).buscar(argThat(f -> "Ñuñoa".equals(f.getCiudad()) && "ONLINE".equals(f.getModalidad())
                && f.getDesde().getYear() == 2027), eq(0));
    }

    // El navegador envia todos los campos, tambien los que quedan sin elegir
    @Test
    void elFormularioSinFiltrosMuestraTodosLosEventos() throws Exception {
        mvc.perform(get("/buscar").param("nombre", "").param("videojuegoId", "").param("categoriaId", "")
                        .param("pais", "").param("ciudad", "").param("modalidad", "").param("desde", "").param("hasta", ""))
                .andExpect(model().attributeHasNoErrors("filtro"))
                .andExpect(content().string(containsString("Copa Ñuble")));
    }

    @ParameterizedTest
    @CsvSource({"-5,0", "2,2", "999999,500"})
    void laPaginaPedidaSeMantieneDentroDelRango(String pedida, int usada) throws Exception {
        mvc.perform(get("/buscar").param("pagina", pedida)).andExpect(status().isOk());
        verify(clienteEventos).buscar(any(), eq(usada));
    }

    @ParameterizedTest
    @CsvSource({"modalidad,HIBRIDA", "videojuegoId,-1", "desde,ayer"})
    void conUnFiltroInvalidoNoConsultaLaApi(String campo, String valor) throws Exception {
        mvc.perform(get("/buscar").param(campo, valor)).andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("filtro", campo))
                .andExpect(model().attributeDoesNotExist("resultado"));
        verify(clienteEventos, never()).buscar(any(), anyInt());
    }
}
