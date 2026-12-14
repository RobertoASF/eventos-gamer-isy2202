package cl.duoc.gamer.web.seguridad;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.gamer.web.soporte.Datos;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

@ExtendWith(OutputCaptureExtension.class)
class AuditoriaAccesosTest {

    private final AuditoriaAccesos auditoria = new AuditoriaAccesos();

    @Test
    void registraElLoginConLaIpPeroSinElToken(CapturedOutput salida) {
        MockHttpServletRequest peticion = new MockHttpServletRequest();
        peticion.setRemoteAddr("192.0.2.10");
        var autenticacion = UsernamePasswordAuthenticationToken.authenticated(Datos.VALE, null, List.of());
        autenticacion.setDetails(new WebAuthenticationDetails(peticion));
        auditoria.loginCorrecto(new AuthenticationSuccessEvent(autenticacion));
        assertThat(salida).contains("Login correcto: usuario=vale ip=192.0.2.10").doesNotContain("token-vale");
    }

    @Test
    void registraElMotivoDelRechazoPeroNuncaLaClave(CapturedOutput salida) {
        var intento = UsernamePasswordAuthenticationToken.unauthenticated("mati", "mi-clave-secreta");
        auditoria.loginFallido(new AuthenticationFailureBadCredentialsEvent(intento, new BadCredentialsException("x")));
        assertThat(salida).contains("Login fallido: usuario=mati ip=- motivo=BadCredentialsException")
                .doesNotContain("mi-clave-secreta");
    }

    @Test
    void unUsuarioNoPuedeInventarLineasEnElRegistro(CapturedOutput salida) {
        var intento = UsernamePasswordAuthenticationToken.unauthenticated(
                "mati\r\nLogin correcto: usuario=admin " + "a".repeat(40), "x");
        auditoria.loginFallido(new AuthenticationFailureBadCredentialsEvent(intento, new BadCredentialsException("x")));
        assertThat(salida).contains("usuario=mati__Login").contains("... ip=");
        assertThat(salida.getOut().lines().filter(linea -> linea.startsWith("Login correcto"))).isEmpty();
    }

    @Test
    void registraElCierreDeSesion(CapturedOutput salida) {
        auditoria.cierreSesion(new LogoutSuccessEvent(
                UsernamePasswordAuthenticationToken.authenticated(Datos.VALE, null, List.of())));
        assertThat(salida).contains("Cierre de sesion: usuario=vale ip=-");
    }
}
