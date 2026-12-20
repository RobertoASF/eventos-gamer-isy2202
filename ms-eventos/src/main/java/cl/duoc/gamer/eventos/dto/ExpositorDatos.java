package cl.duoc.gamer.eventos.dto;

import cl.duoc.gamer.eventos.model.Expositor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExpositorDatos(
        @NotBlank(message = "El nombre del expositor es obligatorio")
        @Size(max = 80, message = "El nombre del expositor no puede superar los 80 caracteres")
        String nombre,

        @NotBlank(message = "El tema del expositor es obligatorio")
        @Size(max = 150, message = "El tema del expositor no puede superar los 150 caracteres")
        String tema) {

    public static ExpositorDatos desde(Expositor expositor) {
        return new ExpositorDatos(expositor.getNombre(), expositor.getTema());
    }
}
