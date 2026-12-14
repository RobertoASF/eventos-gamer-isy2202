package cl.duoc.gamer.eventos.soporte;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import cl.duoc.gamer.eventos.model.Categoria;
import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.Videojuego;
import cl.duoc.gamer.eventos.security.UsuarioToken;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

// Base de las pruebas que recorren la API completa: seguridad, controlador, servicio y base de datos (H2 en memoria).
// Cada prueba se deshace al terminar, asi ninguna depende de los datos de otra
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prueba")
@Transactional
public abstract class PruebaApi {

    @Autowired
    protected MockMvc mvc;
    @PersistenceContext
    protected EntityManager em;
    @Value("${jwt.secreto}")
    protected String secreto;
    protected Videojuego valorant;
    protected Categoria torneo;

    @BeforeEach
    void crearCatalogo() {
        valorant = Datos.videojuego(1L, "Valorant");
        torneo = Datos.categoria(1L, "Torneo");
        em.persist(valorant);
        em.persist(torneo);
    }

    protected <T> T guardar(T entidad) {
        em.persist(entidad);
        em.flush();
        return entidad;
    }

    protected Evento guardarEvento(String nombre) {
        return guardar(Datos.evento(nombre, valorant, torneo));
    }

    protected ResultActions pedir(HttpMethod metodo, String ruta, UsuarioToken usuario, String json) throws Exception {
        MockHttpServletRequestBuilder peticion = request(metodo, ruta).header("Authorization", "Bearer " + token(usuario));
        if (json != null) {
            peticion.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(peticion);
    }

    protected String token(UsuarioToken usuario) {
        return token(usuario, secreto, "ms-usuarios", 60);
    }

    // Firma un token igual al que entrega ms-usuarios, o uno alterado para probar el rechazo
    protected static String token(UsuarioToken usuario, String clave, String emisor, long segundos) {
        Instant ahora = Instant.now();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), new JWTClaimsSet.Builder()
                .subject(usuario.nombreUsuario()).issuer(emisor).issueTime(Date.from(ahora.minusSeconds(7200)))
                .expirationTime(Date.from(ahora.plusSeconds(segundos))).claim("uid", usuario.id())
                .claim("nombre", usuario.nombre()).claim("rol", usuario.admin() ? "ADMIN" : "USUARIO").build());
        try {
            jwt.sign(new MACSigner(clave.getBytes(StandardCharsets.UTF_8)));
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
        return jwt.serialize();
    }
}
