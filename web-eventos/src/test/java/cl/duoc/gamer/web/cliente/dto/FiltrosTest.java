package cl.duoc.gamer.web.cliente.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FiltrosTest {

    @Test
    void mantieneElOrdenDeLasOpciones() {
        Filtros filtros = Json.leer("{\"videojuegos\":[{\"id\":2,\"nombre\":\"Dota 2\"},{\"id\":1,\"nombre\":\"Valorant\"}],"
                + "\"categorias\":[],\"paises\":[\"Chile\"],\"ciudades\":[\"Viña del Mar\"],\"modalidades\":[\"ONLINE\"]}",
                Filtros.class);
        assertThat(filtros.videojuegos()).extracting(Opcion::id).containsExactly(2L, 1L);
        assertThat(filtros.ciudades()).containsExactly("Viña del Mar");
    }
}
