package cl.duoc.gamer.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record PerfilRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Pattern(regexp = "[A-Za-z0-9_]{3,30}",
                message = "El nombre de usuario debe tener entre 3 y 30 letras, números o guion bajo")
        String nombreUsuario,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
        String nombre,

        @NotNull(message = "Elige un avatar")
        @Pattern(regexp = "avatar-[1-8]", message = "Elige un avatar de la lista")
        String avatar,

        @NotNull(message = "Indica los juegos de interés")
        @Size(max = 20, message = "Puedes elegir hasta 20 juegos")
        Set<@NotNull @Positive Long> juegos,

        boolean notificarEventos,
        boolean notificarComunidad) {
}
