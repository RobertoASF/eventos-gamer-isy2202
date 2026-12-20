package cl.duoc.gamer.usuarios.dto;

import cl.duoc.gamer.usuarios.model.Usuario;
import java.util.Set;
import java.util.TreeSet;

public record PerfilResponse(Long id, String nombreUsuario, String nombre, String email, String rol, String avatar,
        Set<Long> juegos, boolean notificarEventos, boolean notificarComunidad) {

    public static PerfilResponse desde(Usuario usuario) {
        return new PerfilResponse(usuario.getId(), usuario.getNombreUsuario(), usuario.getNombre(),
                usuario.getEmail(), usuario.getRol().getNombre(), usuario.getAvatar(),
                new TreeSet<>(usuario.getJuegos()), usuario.isNotificarEventos(), usuario.isNotificarComunidad());
    }
}
