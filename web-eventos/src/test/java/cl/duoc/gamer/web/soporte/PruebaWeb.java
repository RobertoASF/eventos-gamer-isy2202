package cl.duoc.gamer.web.soporte;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import cl.duoc.gamer.web.cliente.ClienteEventos;
import cl.duoc.gamer.web.cliente.ClienteInteracciones;
import cl.duoc.gamer.web.cliente.ClientePublicaciones;
import cl.duoc.gamer.web.cliente.ClienteUsuarios;
import cl.duoc.gamer.web.seguridad.UsuarioSesion;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

// Base de las pruebas de paginas: levanta el sitio con su seguridad y sus plantillas reales.
// Solo se reemplazan los clientes que llaman a los microservicios
@SpringBootTest
@AutoConfigureMockMvc
public abstract class PruebaWeb {

    @Autowired
    protected MockMvc mvc;
    @MockitoBean
    protected ClienteEventos clienteEventos;
    @MockitoBean
    protected ClienteInteracciones clienteInteracciones;
    @MockitoBean
    protected ClientePublicaciones clientePublicaciones;
    @MockitoBean
    protected ClienteUsuarios clienteUsuarios;

    protected static RequestPostProcessor sesion(UsuarioSesion usuario) {
        return authentication(UsernamePasswordAuthenticationToken.authenticated(usuario, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.rol()))));
    }
}
