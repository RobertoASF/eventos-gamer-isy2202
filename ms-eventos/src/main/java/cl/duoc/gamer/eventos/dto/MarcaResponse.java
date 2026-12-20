package cl.duoc.gamer.eventos.dto;

import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.Marca;
import java.util.Comparator;
import java.util.List;

public record MarcaResponse(Long id, String nombre, String descripcion, List<OpcionResponse> eventos) {

    public static MarcaResponse desde(Marca marca) {
        return new MarcaResponse(marca.getId(), marca.getNombre(), marca.getDescripcion(), marca.getEventos().stream()
                .sorted(Comparator.comparing(Evento::getNombre))
                .map(evento -> new OpcionResponse(evento.getId(), evento.getNombre()))
                .toList());
    }
}
