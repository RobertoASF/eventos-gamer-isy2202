package cl.duoc.gamer.usuarios.repository;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class UsuarioRepositoryTest extends PruebaApi {

    @Autowired
    private UsuarioRepository repositorio;

    @Test
    void buscaPorNombreDeUsuarioYTraeSuRol() {
        guardar("vale", "Valentina Mora");
        em.clear();
        assertThat(repositorio.findByNombreUsuario("vale")).get().satisfies(usuario -> {
            assertThat(Hibernate.isInitialized(usuario.getRol())).isTrue();
            assertThat(usuario.getRol().getNombre()).isEqualTo("USUARIO");
        });
    }

    @Test
    void unTextoConSqlSeTrataComoUnNombreMas() {
        guardar("vale", "Valentina Mora");
        assertThat(repositorio.findByNombreUsuario("' or '1'='1")).isEmpty();
    }
}
