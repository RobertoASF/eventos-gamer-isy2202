package cl.duoc.gamer.usuarios.soporte;

import cl.duoc.gamer.usuarios.model.Rol;
import cl.duoc.gamer.usuarios.model.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// Base de las pruebas que recorren la API completa: seguridad, controlador, servicio y base de datos (H2 en memoria).
// Cada prueba se deshace al terminar, asi ninguna depende de los datos de otra
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prueba")
@Transactional
public abstract class PruebaApi {

    protected static final String CLAVE = "Clave-de-prueba-1";
    protected static final String HASH = new BCryptPasswordEncoder(4).encode(CLAVE);

    @Autowired
    protected MockMvc mvc;
    @PersistenceContext
    protected EntityManager em;
    protected Rol rolUsuario;

    @BeforeEach
    void crearRol() {
        rolUsuario = Datos.rol(2, "USUARIO");
        em.persist(rolUsuario);
    }

    protected Usuario guardar(String nombreUsuario, String nombre) {
        Usuario usuario = Datos.usuario(nombreUsuario, nombre, HASH, rolUsuario);
        em.persist(usuario);
        em.flush();
        return usuario;
    }
}
