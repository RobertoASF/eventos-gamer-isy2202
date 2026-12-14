package cl.duoc.gamer.usuarios.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.usuarios.soporte.Datos;
import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;

class RolTest extends PruebaApi {

    @Test
    void seGuardaConSuDescripcion() {
        em.persist(Datos.rol(50, "MODERADOR"));
        em.flush();
        em.clear();
        assertThat(em.find(Rol.class, 50).getDescripcion()).isEqualTo("Rol MODERADOR");
    }

    @Test
    void noPuedeHaberDosRolesConElMismoNombre() {
        em.persist(Datos.rol(51, "USUARIO"));
        assertThatThrownBy(em::flush).isInstanceOf(PersistenceException.class);
    }
}
