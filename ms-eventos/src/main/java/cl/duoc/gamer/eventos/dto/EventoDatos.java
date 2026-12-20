package cl.duoc.gamer.eventos.dto;

import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.Modalidad;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

// Datos que escribe quien publica un evento. Tambien se entregan para llenar el formulario de edicion
public record EventoDatos(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
        String nombre,

        @NotBlank(message = "El resumen es obligatorio")
        @Size(max = 250, message = "El resumen no puede superar los 250 caracteres")
        String resumen,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres")
        String descripcion,

        @NotNull(message = "Elige un videojuego")
        Long videojuegoId,

        @NotNull(message = "Elige una categoría")
        Long categoriaId,

        @NotNull(message = "Elige la modalidad")
        Modalidad modalidad,

        @NotBlank(message = "El país es obligatorio")
        @Size(max = 60, message = "El país no puede superar los 60 caracteres")
        String pais,

        @NotBlank(message = "La ciudad es obligatoria")
        @Size(max = 60, message = "La ciudad no puede superar los 60 caracteres")
        String ciudad,

        @Size(max = 150, message = "El lugar no puede superar los 150 caracteres")
        String lugar,

        @Size(max = 255, message = "El enlace no puede superar los 255 caracteres")
        @Pattern(regexp = "|https://[^\\s\"'<>]+", message = "El enlace debe empezar con https://")
        String enlaceAcceso,

        @NotNull(message = "La fecha y hora son obligatorias")
        @Future(message = "La fecha debe ser posterior a hoy")
        LocalDateTime fechaInicio,

        @NotBlank(message = "El organizador es obligatorio")
        @Size(max = 120, message = "El organizador no puede superar los 120 caracteres")
        String organizador,

        @NotBlank(message = "El texto de requisitos es obligatorio")
        @Size(max = 1000, message = "El texto de requisitos no puede superar los 1000 caracteres")
        String requisitos,

        @NotBlank(message = "El texto de inscripción es obligatorio")
        @Size(max = 1000, message = "El texto de inscripción no puede superar los 1000 caracteres")
        String inscripcion,

        @Min(value = 0, message = "El valor no puede ser negativo")
        @Max(value = 10_000_000, message = "El valor es demasiado alto")
        int valorEntrada,

        @Min(value = 1, message = "Debe haber al menos un cupo")
        @Max(value = 1_000_000, message = "La cantidad de cupos es demasiado alta")
        int cupos,

        boolean estacionamiento,
        boolean locomocion,
        boolean comida,
        boolean alojamiento,

        @NotNull(message = "Indica los expositores")
        @Size(max = 10, message = "Puedes agregar hasta 10 expositores")
        List<@Valid @NotNull ExpositorDatos> expositores) {

    public static EventoDatos desde(Evento evento) {
        return new EventoDatos(evento.getNombre(), evento.getResumen(), evento.getDescripcion(),
                evento.getVideojuego().getId(), evento.getCategoria().getId(), evento.getModalidad(),
                evento.getPais(), evento.getCiudad(), evento.getLugar(), evento.getEnlaceAcceso(),
                evento.getFechaInicio(), evento.getOrganizador(), evento.getRequisitos(), evento.getInscripcion(),
                evento.getValorEntrada(), evento.getCupos(), evento.isEstacionamiento(), evento.isLocomocion(),
                evento.isComida(), evento.isAlojamiento(),
                evento.getExpositores().stream().map(ExpositorDatos::desde).toList());
    }
}
