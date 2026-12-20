package cl.duoc.gamer.usuarios.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.gamer.usuarios.model.Empresa;
import cl.duoc.gamer.usuarios.model.Usuario;
import cl.duoc.gamer.usuarios.repository.EmpresaRepository;
import cl.duoc.gamer.usuarios.repository.UsuarioRepository;
import cl.duoc.gamer.usuarios.soporte.Datos;
import cl.duoc.gamer.usuarios.soporte.PruebaApi;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.ResultActions;

class RegistroControllerTest extends PruebaApi {

    private static final String RUT = "76.123.456-0";

    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private EmpresaRepository empresas;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void crearRoles() {
        em.persist(Datos.rol(1, "ADMIN"));
        em.persist(Datos.rol(3, "EMPRESA"));
    }

    @Test
    void creaLaCuentaConClaveCifradaYRolDeUsuario() throws Exception {
        registrar("usuarios", "nuevo", "Nuevo@Correo.cl", CLAVE).andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andExpect(content().string(not(containsString(CLAVE))));
        Usuario guardado = usuarios.findByNombreUsuario("nuevo").orElseThrow();
        assertThat(guardado.getEmail()).isEqualTo("nuevo@correo.cl");
        assertThat(passwordEncoder.matches(CLAVE, guardado.getPasswordHash())).isTrue();
    }

    @Test
    void creaLaCuentaDeEmpresa() throws Exception {
        registrar("empresas", "marca", "marca@correo.cl", CLAVE).andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("EMPRESA"));
        Empresa empresa = empresas.findAll().get(0);
        assertThat(empresa.getRut()).isEqualTo("76123456-0");
        assertThat(empresa.getRazonSocial()).isEqualTo("Marca SpA");
        registrar("empresas", "marca2", "marca2@correo.cl", CLAVE).andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("La empresa ya está registrada"));
    }

    @ParameterizedTest
    @CsvSource({"vale,otro@correo.cl", "otra,vale@eventosgamer.cl", "otra,VALE@eventosgamer.cl"})
    void noDistingueSiEstaEnUsoElUsuarioOElCorreo(String usuario, String correo) throws Exception {
        guardar("vale", "Valentina Mora");
        registrar("usuarios", usuario, correo, CLAVE).andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El nombre de usuario o el correo ya están en uso"));
    }

    @ParameterizedTest
    @CsvSource({"a,a@correo.cl,Clave-segura-1,nombreUsuario", "<script>,a@correo.cl,Clave-segura-1,nombreUsuario",
        "nuevo,sin-arroba,Clave-segura-1,email", "nuevo,a@correo.cl,corta1A,password",
        "nuevo,a@correo.cl,sinmayusculas1,password"})
    void rechazaDatosInvalidos(String usuario, String correo, String clave, String campo) throws Exception {
        registrar("usuarios", usuario, correo, clave).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles." + campo).exists());
    }

    @Test
    void elRegistroExigeTokenCsrf() throws Exception {
        mvc.perform(post("/api/registro/usuarios").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    // La peticion siempre intenta elegir el rol ADMIN, que se ignora
    private ResultActions registrar(String ruta, String usuario, String correo, String clave) throws Exception {
        Cookie cookie = mvc.perform(get("/api/auth/csrf")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        return mvc.perform(post("/api/registro/" + ruta).cookie(cookie).header("X-XSRF-TOKEN", cookie.getValue())
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombreUsuario":"%s","nombre":"Persona Nueva","email":"%s","password":"%s",
                         "razonSocial":"Marca SpA","rut":"%s","rol":"ADMIN"}
                        """.formatted(usuario, correo, clave, RUT)));
    }
}
