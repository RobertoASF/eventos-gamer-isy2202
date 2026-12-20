package cl.duoc.gamer.usuarios.service;

import cl.duoc.gamer.usuarios.dto.RegistroEmpresaRequest;
import cl.duoc.gamer.usuarios.dto.RegistroRequest;
import cl.duoc.gamer.usuarios.dto.UsuarioResponse;
import cl.duoc.gamer.usuarios.exception.DatoEnUsoException;
import cl.duoc.gamer.usuarios.model.Empresa;
import cl.duoc.gamer.usuarios.model.Usuario;
import cl.duoc.gamer.usuarios.repository.EmpresaRepository;
import cl.duoc.gamer.usuarios.repository.RolRepository;
import cl.duoc.gamer.usuarios.repository.UsuarioRepository;
import cl.duoc.gamer.usuarios.validation.ValidadorRut;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// El rol lo decide la ruta de registro, nunca un dato de la peticion: nadie puede registrarse como ADMIN
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final EmpresaRepository empresaRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse registrar(RegistroRequest datos) {
        return UsuarioResponse.desde(
                crear(datos.nombreUsuario(), datos.nombre(), datos.email(), datos.password(), "USUARIO"));
    }

    @Transactional
    public UsuarioResponse registrarEmpresa(RegistroEmpresaRequest datos) {
        String rut = ValidadorRut.normalizar(datos.rut());
        if (empresaRepository.existsByRut(rut)) {
            throw new DatoEnUsoException("La empresa ya está registrada");
        }
        Usuario usuario = crear(datos.nombreUsuario(), datos.nombre(), datos.email(), datos.password(), "EMPRESA");
        Empresa empresa = new Empresa();
        empresa.setUsuario(usuario);
        empresa.setRazonSocial(datos.razonSocial().trim());
        empresa.setRut(rut);
        empresaRepository.save(empresa);
        return UsuarioResponse.desde(usuario);
    }

    private Usuario crear(String nombreUsuario, String nombre, String email, String clave, String rol) {
        String correo = email.trim().toLowerCase(Locale.ROOT);
        // Un solo mensaje para ambos casos: no confirma que un correo en particular tenga cuenta
        if (usuarioRepository.existsByNombreUsuarioOrEmail(nombreUsuario, correo)) {
            throw new DatoEnUsoException("El nombre de usuario o el correo ya están en uso");
        }
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setNombre(nombre.trim());
        usuario.setEmail(correo);
        usuario.setPasswordHash(passwordEncoder.encode(clave));
        usuario.setRol(rolRepository.findByNombre(rol).orElseThrow());
        usuario.setFechaCreacion(LocalDateTime.now());
        usuarioRepository.save(usuario);
        log.info("Cuenta creada: usuario {} con rol {}", nombreUsuario, rol);
        return usuario;
    }
}
