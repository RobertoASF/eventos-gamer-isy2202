package cl.duoc.gamer.usuarios.validation;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.usuarios.dto.RegistroEmpresaRequest;
import cl.duoc.gamer.usuarios.dto.RegistroRequest;
import cl.duoc.gamer.usuarios.security.Permiso;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ValidadoresTest {

    @ParameterizedTest
    @CsvSource({"76123456-0,true", "76.123.451-k,true", "76123457-9,true", "76123456-1,false", "123-4,false",
        "abcdefgh-1,false", ",false"})
    void compruebaElDigitoVerificadorDelRut(String rut, boolean valido) {
        assertThat(new ValidadorRut().isValid(rut, null)).isEqualTo(valido);
    }

    @ParameterizedTest
    @CsvSource({"Clave-segura-1,true", "Corta1a,false", "sinmayuscula1,false", "SINMINUSCULA1,false",
        "SinNumeroAlguno,false", ",false"})
    void exigeUnaClaveSegura(String clave, boolean valida) {
        assertThat(new ValidadorClave().isValid(clave, null)).isEqualTo(valida);
    }

    // BCrypt ignora lo que pasa de 72 bytes y una letra con tilde ocupa dos
    @Test
    void elLargoMaximoDeLaClaveSeMideEnBytes() {
        assertThat(new ValidadorClave().isValid("Aa1" + "x".repeat(69), null)).isTrue();
        assertThat(new ValidadorClave().isValid("Aa1" + "á".repeat(40), null)).isFalse();
    }

    @Test
    void cadaRolTieneSoloSusPermisos() {
        assertThat(Permiso.deRol("USUARIO")).containsExactly("EVENTO_PUBLICAR");
        assertThat(Permiso.deRol("EMPRESA")).containsExactly("EVENTO_PUBLICAR", "PUBLICIDAD_GESTIONAR");
        assertThat(Permiso.deRol("ADMIN")).containsExactly("EVENTO_PUBLICAR", "CONTENIDO_MODERAR");
        assertThat(Permiso.deRol("OTRO")).isEmpty();
    }

    @Test
    void laClaveNoApareceAlImprimirElRegistro() {
        assertThat(new RegistroRequest("vale", "Vale", "v@c.cl", "secreta").toString()).doesNotContain("secreta");
        assertThat(new RegistroEmpresaRequest("vale", "Vale", "v@c.cl", "secreta", "Marca", "1-9").toString())
                .doesNotContain("secreta");
    }
}
