package cl.duoc.gamer.eventos.dto;

import cl.duoc.gamer.eventos.model.Seccion;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record PublicidadRequest(
        @NotNull(message = "Elige una marca")
        Long marcaId,

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 80, message = "El título no puede superar los 80 caracteres")
        String titulo,

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 200, message = "El mensaje no puede superar los 200 caracteres")
        String mensaje,

        @Min(value = 1, message = "Elige un diseño de la lista")
        @Max(value = 4, message = "Elige un diseño de la lista")
        int diseno,

        @NotEmpty(message = "Elige al menos una sección")
        Set<@NotNull Seccion> secciones,

        boolean activo) {
}
