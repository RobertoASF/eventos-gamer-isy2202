package cl.duoc.gamer.usuarios.service;

import cl.duoc.gamer.usuarios.dto.PerfilRequest;
import cl.duoc.gamer.usuarios.dto.PerfilResponse;
import cl.duoc.gamer.usuarios.exception.DatoEnUsoException;
import cl.duoc.gamer.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.gamer.usuarios.model.Usuario;
import cl.duoc.gamer.usuarios.repository.UsuarioRepository;
import java.util.HashSet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public PerfilResponse perfil(Long id) {
        return PerfilResponse.desde(buscar(id));
    }

    @Transactional
    public PerfilResponse actualizar(Long id, PerfilRequest datos) {
        Usuario usuario = buscar(id);
        if (usuarioRepository.existsByNombreUsuarioAndIdNot(datos.nombreUsuario(), id)) {
            throw new DatoEnUsoException("El nombre de usuario ya está en uso");
        }
        usuario.setNombreUsuario(datos.nombreUsuario());
        usuario.setNombre(datos.nombre().trim());
        usuario.setAvatar(datos.avatar());
        usuario.setJuegos(new HashSet<>(datos.juegos()));
        usuario.setNotificarEventos(datos.notificarEventos());
        usuario.setNotificarComunidad(datos.notificarComunidad());
        return PerfilResponse.desde(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario ya no existe"));
    }
}
