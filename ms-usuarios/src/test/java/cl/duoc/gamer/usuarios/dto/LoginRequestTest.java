package cl.duoc.gamer.usuarios.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LoginRequestTest {

    private static final Validator VALIDADOR = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @CsvSource({"30,72,0", "31,72,1", "30,73,1", "0,0,2"})
    void respetaLosLargosPermitidos(int largoUsuario, int largoClave, int errores) {
        assertThat(VALIDADOR.validate(new LoginRequest("u".repeat(largoUsuario), "c".repeat(largoClave)))).hasSize(errores);
    }

    // Regresion: el texto del record incluia la clave y podia terminar en un registro
    @Test
    void laClaveNoApareceAlImprimirLaSolicitud() {
        assertThat(new LoginRequest("vale", "mi-clave").toString()).contains("vale").doesNotContain("mi-clave");
    }
}
