package cl.duoc.gamer.usuarios.dto;

import cl.duoc.gamer.usuarios.validation.ClaveSegura;
import cl.duoc.gamer.usuarios.validation.Rut;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroEmpresaRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Pattern(regexp = "[A-Za-z0-9_]{3,30}",
                message = "El nombre de usuario debe tener entre 3 y 30 letras, números o guion bajo")
        String nombreUsuario,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 120, message = "El correo no puede superar los 120 caracteres")
        String email,

        @ClaveSegura
        String password,

        @NotBlank(message = "La razón social es obligatoria")
        @Size(max = 120, message = "La razón social no puede superar los 120 caracteres")
        String razonSocial,

        @Rut
        String rut) {

    // Evita que la clave aparezca si el objeto llega a imprimirse
    @Override
    public String toString() {
        return "RegistroEmpresaRequest[nombreUsuario=" + nombreUsuario + "]";
    }
}
