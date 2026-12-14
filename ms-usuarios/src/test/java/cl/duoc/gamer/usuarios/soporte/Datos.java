package cl.duoc.gamer.usuarios.soporte;

import cl.duoc.gamer.usuarios.model.Rol;
import cl.duoc.gamer.usuarios.model.Usuario;
import java.time.LocalDateTime;

// Datos de ejemplo que comparten las pruebas
public final class Datos {

    private Datos() {
    }

    public static Rol rol(int id, String nombre) {
        Rol rol = new Rol();
        rol.setId(id);
        rol.setNombre(nombre);
        rol.setDescripcion("Rol " + nombre);
        return rol;
    }

    public static Usuario usuario(String nombreUsuario, String nombre, String hash, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setNombre(nombre);
        usuario.setEmail(nombreUsuario + "@eventosgamer.cl");
        usuario.setPasswordHash(hash);
        usuario.setRol(rol);
        usuario.setFechaCreacion(LocalDateTime.of(2026, 11, 1, 10, 0));
        return usuario;
    }
}
