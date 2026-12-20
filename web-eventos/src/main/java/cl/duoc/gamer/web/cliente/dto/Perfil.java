package cl.duoc.gamer.web.cliente.dto;

import java.util.List;

public record Perfil(Long id, String nombreUsuario, String nombre, String email, String rol, String avatar,
        List<Long> juegos, boolean notificarEventos, boolean notificarComunidad) {
}
