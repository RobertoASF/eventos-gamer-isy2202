package cl.duoc.gamer.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.gamer.usuarios.dto.RenovacionRequest;
import cl.duoc.gamer.usuarios.exception.RenovacionInvalidaException;
import cl.duoc.gamer.usuarios.model.TokenRenovacion;
import cl.duoc.gamer.usuarios.model.Usuario;
import cl.duoc.gamer.usuarios.repository.TokenRenovacionRepository;
import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class TokenRenovacionServiceTest extends PruebaApi {

    @Autowired
    private TokenRenovacionService servicio;
    @Autowired
    private TokenRenovacionRepository repository;

    @Test
    void laBaseGuardaSoloElHashDelToken() {
        String token = servicio.emitir(guardar("hash", "Valentina Mora"));
        TokenRenovacion guardado = repository.findAll().get(0);
        assertThat(guardado.getHash()).hasSize(64).isNotEqualTo(token).isEqualTo(TokenRenovacionService.hash(token));
    }

    @Test
    void renovarNoExtiendeElVencimientoDeLaSesion() {
        String token = servicio.emitir(guardar("plazo", "Valentina Mora"));
        LocalDateTime original = buscar(token).getExpira();
        assertThat(buscar(servicio.renovar(token).token()).getExpira()).isEqualTo(original);
    }

    @Test
    void unTokenVencidoNoRenueva() {
        String token = servicio.emitir(guardar("vencido", "Valentina Mora"));
        buscar(token).setExpira(LocalDateTime.now().minusMinutes(1));
        em.flush();
        assertThatThrownBy(() -> servicio.renovar(token)).isInstanceOf(RenovacionInvalidaException.class);
    }

    @Test
    void unaCuentaDesactivadaNoRenueva() {
        Usuario usuario = guardar("inactivo", "Valentina Mora");
        String token = servicio.emitir(usuario);
        usuario.setActivo(false);
        em.flush();
        assertThatThrownBy(() -> servicio.renovar(token)).isInstanceOf(RenovacionInvalidaException.class);
    }

    @Test
    void elTokenNoApareceAlImprimirLaPeticion() {
        assertThat(new RenovacionRequest("privado").toString()).doesNotContain("privado");
    }

    private TokenRenovacion buscar(String token) {
        return repository.findByHash(TokenRenovacionService.hash(token)).orElseThrow();
    }
}
