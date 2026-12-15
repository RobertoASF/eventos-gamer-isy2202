package cl.duoc.gamer.usuarios.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.usuarios.soporte.Datos;
import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;

class UsuarioTest extends PruebaApi {

    @Test
    void unaCuentaNuevaQuedaActivaYConservaLasTildes() {
        Long id = guardar("francisca", "Francisca Núñez").getId();
        em.clear();
        Usuario leido = em.find(Usuario.class, id);
        assertThat(leido.isActivo()).isTrue();
        assertThat(leido.getNombre()).isEqualTo("Francisca Núñez");
        assertThat(leido.getFechaCreacion()).isNotNull();
    }

    @Test
    void elNombreDeUsuarioEsUnico() {
        guardar("vale", "Valentina Mora");
        Usuario repetido = Datos.usuario("vale", "Otra Persona", HASH, rolUsuario);
        repetido.setEmail("otro@eventosgamer.cl");
        assertThatThrownBy(() -> {
            em.persist(repetido);
            em.flush();
        }).isInstanceOf(PersistenceException.class);
    }
}
