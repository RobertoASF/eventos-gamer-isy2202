package cl.duoc.gamer.usuarios.dto;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.usuarios.model.Usuario;
import cl.duoc.gamer.usuarios.soporte.Datos;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class UsuarioResponseTest {

    @Test
    void copiaLosDatosPublicosDelUsuario() {
        Usuario usuario = Datos.usuario("ayelen", "Ayelén Ñancupil", "hash", Datos.rol(1, "ADMIN"));
        usuario.setId(9L);
        assertThat(UsuarioResponse.desde(usuario))
                .isEqualTo(new UsuarioResponse(9L, "ayelen", "Ayelén Ñancupil", "ayelen@eventosgamer.cl", "ADMIN"));
    }

    @Test
    void noTieneNingunCampoParaLaClave() {
        assertThat(Arrays.stream(UsuarioResponse.class.getRecordComponents()).map(c -> c.getName().toLowerCase()))
                .noneMatch(campo -> campo.contains("password") || campo.contains("clave") || campo.contains("hash"));
    }
}
