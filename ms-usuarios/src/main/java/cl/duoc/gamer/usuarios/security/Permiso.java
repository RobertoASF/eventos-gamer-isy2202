package cl.duoc.gamer.usuarios.security;

import java.util.List;

// Acciones que habilita cada rol. Viajan en el token y cada API las exige en sus rutas
public enum Permiso {
    EVENTO_PUBLICAR, PUBLICIDAD_GESTIONAR, CONTENIDO_MODERAR;

    public static List<String> deRol(String rol) {
        List<Permiso> permisos = switch (rol) {
            case "ADMIN" -> List.of(EVENTO_PUBLICAR, CONTENIDO_MODERAR);
            case "EMPRESA" -> List.of(EVENTO_PUBLICAR, PUBLICIDAD_GESTIONAR);
            case "USUARIO" -> List.of(EVENTO_PUBLICAR);
            default -> List.of();
        };
        return permisos.stream().map(Permiso::name).toList();
    }
}
