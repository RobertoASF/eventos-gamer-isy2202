package cl.duoc.gamer.eventos.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.eventos.soporte.Datos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.oauth2.jwt.Jwt;

class UsuarioTokenTest {

    @ParameterizedTest
    @CsvSource({"ADMIN,true", "USUARIO,false", "admin,false", ",false"})
    void soloElRolExactoDaPermisosDeAdministrador(String rol, boolean admin) {
        assertThat(UsuarioToken.desde(jwt(7L, "Valentina Mora", rol)).admin()).isEqualTo(admin);
    }

    @ParameterizedTest
    @CsvSource({"José Muñoz,José Muñoz", "'  ',vale", ",vale"})
    void sinNombreVisibleUsaElNombreDeUsuario(String nombre, String esperado) {
        assertThat(UsuarioToken.desde(jwt(7L, nombre, "USUARIO")).nombre()).isEqualTo(esperado);
    }

    @Test
    void unTokenSinIdentificadorNoSirve() {
        Jwt sinId = jwt("siete", "Vale", "USUARIO");
        assertThatThrownBy(() -> UsuarioToken.desde(sinId)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cadaUsuarioEliminaLoSuyoYElAdministradorModera() {
        assertThat(Datos.VALE.puedeEliminar(Datos.VALE.id())).isTrue();
        assertThat(Datos.VALE.puedeEliminar(Datos.MATI.id())).isFalse();
        assertThat(Datos.ADMIN.puedeEliminar(Datos.MATI.id())).isTrue();
    }

    private static Jwt jwt(Object uid, String nombre, String rol) {
        return Jwt.withTokenValue("x").header("alg", "HS256").subject("vale").claims(datos -> {
            datos.put("uid", uid);
            datos.put("nombre", nombre);
            datos.put("rol", rol);
        }).build();
    }
}
