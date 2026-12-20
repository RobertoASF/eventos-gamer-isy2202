package cl.duoc.gamer.web.cliente.dto;

import java.util.List;

public record Marca(Long id, String nombre, String descripcion, List<Opcion> eventos) {
}
