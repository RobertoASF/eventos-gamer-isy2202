package cl.duoc.gamer.web.cliente.dto;

import java.util.List;

public record Publicidad(Long id, Long marcaId, String marca, String titulo, String mensaje, String imagen,
        List<String> secciones, boolean activo) {
}
