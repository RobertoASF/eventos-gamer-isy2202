package cl.duoc.gamer.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cl.duoc.gamer.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.gamer.usuarios.repository.UsuarioRepository;
import cl.duoc.gamer.usuarios.soporte.Datos;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UsuarioServiceTest {

    private final UsuarioRepository repositorio = mock(UsuarioRepository.class);
    private final UsuarioService servicio = new UsuarioService(repositorio);

    @Test
    void entregaElPerfil() {
        when(repositorio.findById(3L))
                .thenReturn(Optional.of(Datos.usuario("mati", "Matías Fuentes", "hash", Datos.rol(2, "USUARIO"))));
        assertThat(servicio.perfil(3L).nombre()).isEqualTo("Matías Fuentes");
    }

    @Test
    void avisaSiElUsuarioFueEliminado() {
        when(repositorio.findById(3L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.perfil(3L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
