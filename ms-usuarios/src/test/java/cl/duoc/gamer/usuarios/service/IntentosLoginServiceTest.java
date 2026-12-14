package cl.duoc.gamer.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntentosLoginServiceTest {

    private RelojAjustable reloj;
    private IntentosLoginService intentos;

    @BeforeEach
    void preparar() {
        reloj = new RelojAjustable(Instant.parse("2026-11-09T12:00:00Z"));
        intentos = new IntentosLoginService(reloj);
    }

    @Test
    void noBloqueaAntesDelMaximoDeIntentos() {
        for (int i = 1; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido("mati");
        }
        assertThat(intentos.estaBloqueado("mati")).isFalse();
    }

    @Test
    void bloqueaAlLlegarAlMaximoDeIntentos() {
        for (int i = 0; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido("mati");
        }
        assertThat(intentos.estaBloqueado("mati")).isTrue();
        assertThat(intentos.estaBloqueado("vale")).isFalse();
    }

    @Test
    void elBloqueoNoDistingueMayusculas() {
        for (int i = 0; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido(i % 2 == 0 ? "MATI" : " mati ");
        }
        assertThat(intentos.estaBloqueado("Mati")).isTrue();
    }

    @Test
    void elBloqueoTerminaDespuesDelTiempoDefinido() {
        for (int i = 0; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido("mati");
        }
        reloj.avanzar(IntentosLoginService.BLOQUEO.plusSeconds(1));
        assertThat(intentos.estaBloqueado("mati")).isFalse();
    }

    @Test
    void unLoginCorrectoReiniciaElContador() {
        for (int i = 1; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido("mati");
        }
        intentos.registrarExitoso("mati");
        intentos.registrarFallido("mati");
        assertThat(intentos.estaBloqueado("mati")).isFalse();
    }

    @Test
    void losFallosAntiguosNoSeAcumulan() {
        for (int i = 1; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido("mati");
        }
        reloj.avanzar(IntentosLoginService.VENTANA.plusMinutes(1));
        intentos.registrarFallido("mati");
        assertThat(intentos.estaBloqueado("mati")).isFalse();
    }

    // Con muchos nombres distintos se borran los registros vencidos, para que la memoria no crezca sin limite
    @Test
    void alLimpiarConservaLosBloqueosVigentes() {
        for (int i = 0; i < 10_000; i++) {
            intentos.registrarFallido("robot" + i);
        }
        reloj.avanzar(IntentosLoginService.VENTANA.plusMinutes(1));
        for (int i = 0; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido("mati");
        }
        assertThat(intentos.estaBloqueado("mati")).isTrue();
        assertThat(intentos).extracting("registros").asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.MAP)
                .containsOnlyKeys("mati");
    }

    // Si el bloqueo empezo tarde, sigue vigente aunque ya haya pasado la ventana del primer intento
    @Test
    void unNuevoFalloNoAcortaUnBloqueoVigente() {
        intentos.registrarFallido("mati");
        reloj.avanzar(IntentosLoginService.VENTANA.minusMinutes(1));
        for (int i = 1; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido("mati");
        }
        reloj.avanzar(Duration.ofMinutes(2));
        intentos.registrarFallido("mati");
        assertThat(intentos.estaBloqueado("mati")).isTrue();
    }

    @Test
    void unBloqueoTerminadoEmpiezaLaCuentaDesdeCero() {
        for (int i = 0; i < IntentosLoginService.MAXIMO_FALLIDOS; i++) {
            intentos.registrarFallido("mati");
        }
        reloj.avanzar(IntentosLoginService.BLOQUEO.plusMinutes(1));
        intentos.registrarFallido("mati");
        assertThat(intentos.estaBloqueado("mati")).isFalse();
    }

    private static final class RelojAjustable extends Clock {

        private Instant ahora;

        RelojAjustable(Instant inicio) {
            this.ahora = inicio;
        }

        void avanzar(Duration tiempo) {
            ahora = ahora.plus(tiempo);
        }

        @Override
        public Instant instant() {
            return ahora;
        }

        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zona) {
            return this;
        }
    }
}
