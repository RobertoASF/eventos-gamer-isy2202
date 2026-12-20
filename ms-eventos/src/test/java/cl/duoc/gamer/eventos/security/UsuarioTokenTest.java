package cl.duoc.gamer.eventos.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.eventos.soporte.Datos;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.oauth2.jwt.Jwt;

class UsuarioTokenTest {

    @ParameterizedTest
    @CsvSource({"CONTENIDO_MODERAR,true", "EVENTO_PUBLICAR,false", "contenido_moderar,false", ",false"})
    void soloElPermisoExactoDejaModerar(String permiso, boolean admin) {
        assertThat(UsuarioToken.desde(jwt(7L, "Valentina Mora", permiso)).admin()).isEqualTo(admin);
    }

    @ParameterizedTest
    @CsvSource({"José Muñoz,José Muñoz", "'  ',vale", ",vale"})
    void sinNombreVisibleUsaElNombreDeUsuario(String nombre, String esperado) {
        assertThat(UsuarioToken.desde(jwt(7L, nombre, "EVENTO_PUBLICAR")).nombre()).isEqualTo(esperado);
    }

    @Test
    void unTokenSinIdentificadorNoSirve() {
        Jwt sinId = jwt("siete", "Vale", "EVENTO_PUBLICAR");
        assertThatThrownBy(() -> UsuarioToken.desde(sinId)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cadaUsuarioEliminaLoSuyoYElAdministradorModera() {
        assertThat(Datos.VALE.puedeEliminar(Datos.VALE.id())).isTrue();
        assertThat(Datos.VALE.puedeEliminar(Datos.MATI.id())).isFalse();
        assertThat(Datos.ADMIN.puedeEliminar(Datos.MATI.id())).isTrue();
    }

    private static Jwt jwt(Object uid, String nombre, String permiso) {
        return Jwt.withTokenValue("x").header("alg", "HS256").subject("vale").claims(datos -> {
            datos.put("uid", uid);
            datos.put("nombre", nombre);
            datos.put("rol", "ADMIN");
            if (permiso != null) {
                datos.put("permisos", List.of(permiso));
            }
        }).build();
    }
}
