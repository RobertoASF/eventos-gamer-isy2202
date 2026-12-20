package cl.duoc.gamer.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenovacionRequest(
        @NotBlank(message = "El token de renovación es obligatorio")
        @Size(max = 64, message = "El token de renovación no es válido")
        String tokenRenovacion) {

    // Evita que el token aparezca si el objeto llega a imprimirse
    @Override
    public String toString() {
        return "RenovacionRequest[]";
    }
}
